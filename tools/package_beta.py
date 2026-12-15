"""Validate and bundle one beta distribution from the local Maven repo and verified Gallery."""
import argparse
from datetime import datetime
import json
from pathlib import Path
import re
import shutil
import subprocess
import sys
import tempfile
from xml.etree import ElementTree as ET
from zipfile import ZIP_DEFLATED, ZipFile

from build_gallery import ROOT, archivable


def check(value, message):
    if not value:
        raise ValueError(message)


def pack(target, entries):
    with ZipFile(target, "x", ZIP_DEFLATED) as archive:
        for file, name in sorted(entries):
            check(not file.is_symlink(), f"Unexpected symbolic link: {file}")
            archive.write(file, name)
    with ZipFile(target) as archive:
        check(archive.testzip() is None, f"ZIP integrity failed: {target}")


def source_files():
    for top in ("app", "ui-kit", "tokens", "motion", "gradle", "tools", "upstream", "contracts", "docs", ".github"):
        for file in (ROOT / top).rglob("*"):
            path = file.relative_to(ROOT)
            if any(part in {"build", ".gradle", ".kotlin", "__pycache__", ".git", "node_modules"} for part in path.parts):
                continue
            # ZIP extractors need explicit directory entries to restore snapshot permissions.
            if top == "upstream" and file.is_dir():
                yield file
            if file.is_file() and file.name not in {"local.properties", "keystore.properties", ".env"} and file.suffix.lower() not in {".apk", ".jks", ".p12", ".keystore", ".key", ".pyc"}:
                yield file
    for name in ("gradlew", "gradlew.bat", "gradle.properties", "build.gradle.kts", "settings.gradle.kts",
                 "upstream-map.json", "README.md", "CHANGELOG.md", "THIRD_PARTY_NOTICES.md", "AGENTS.md", "LICENSE", ".gitignore", ".gitattributes", "BUILDING.md", "COMPONENTS.md", "CONTRIBUTING.md"):
        yield ROOT / name
    yield from (ROOT / "verification").glob("upstream-*-to-*.*")
    yield ROOT / "verification/gallery-regression.md"


def package(runtime):
    props = dict(line.split("=", 1) for line in (ROOT / "gradle.properties").read_text().splitlines()
                 if "=" in line and not line.startswith("#"))
    version, build, group = (props[k] for k in ("islandVersion", "islandBuild", "islandGroup"))
    check(re.fullmatch(r"\d+\.\d+\.\d+", version), "Invalid library version")
    check(re.fullmatch(r"\d{8}", build) and build[-2:] != "00", "Expected yyMMdd01..yyMMdd99")
    datetime.strptime(build[:6], "%y%m%d")
    revision = f"beta-{build}"
    evidence = ROOT / "verification/gallery" / revision
    result = json.loads((evidence / "result.json").read_text())
    check(":app:assembleBeta" in result["gradle"] and "-PislandRepository=build/island-maven" in result["gradle"], "Run build_gallery.py --beta first")
    header = (evidence / "apk-badging.txt").read_text()
    check(f"versionCode='{build}'" in header and f"versionName='{version}'" in header and "application-debuggable" not in header, "Unexpected beta variant")
    name = f"animal-island-compose-{version}-{build}"
    output = ROOT / "dist" / name
    bundle = output.parent / (name + ".zip")
    check(not output.exists() and not bundle.exists(), f"Distribution already exists: {output}")
    output.parent.mkdir(exist_ok=True)
    with tempfile.TemporaryDirectory(dir=output.parent) as temp:
        stage = Path(temp) / name
        checks = stage / "checks"
        checks.mkdir(parents=True)
        for script, args, log in [
            ("verify_gallery.py", ["--revision", revision], "gallery.md"),
            ("verify_phase3.py", [], "structure.log"),
            ("site_catalog.py", ["--check"], "site.log"),
            ("verify_upstream.py", [], "upstream.log"),
            (None, ["-m", "unittest", "discover", "-s", "tools", "-p", "test_*.py", "-v"], "sync-tests.log"),
        ]:
            cmd = [sys.executable] + ([str(ROOT / "tools" / script)] if script else []) + args
            run = subprocess.run(cmd, cwd=ROOT, stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
            check(run.returncode == 0, run.stdout.decode(errors="replace"))
            (checks / log).write_bytes(run.stdout)
        tests = 0
        for module in ("motion", "ui-kit"):
            reports = list((ROOT / module / "build/test-results/testDebugUnitTest").glob("TEST-*.xml"))
            check(reports, f"Missing tests for {module}")
            for file in reports:
                suite = ET.parse(file).getroot()
                check(not any(int(suite.get(k, 0)) for k in ("skipped", "failures", "errors")), file.name)
                tests += int(suite.get("tests"))
                shutil.copyfile(file, checks / file.name)
        check(tests > 0, "Missing JVM tests")
        for file in ("README.md", "CHANGELOG.md", "LICENSE", "THIRD_PARTY_NOTICES.md"):
            shutil.copyfile(ROOT / file, stage / file)
        for file in ("apk-badging.txt", "apk-signature.txt", "build.log"):
            shutil.copyfile(evidence / file, checks / file)
        shutil.copyfile(runtime, checks / "runtime.txt")
        dependencies = runtime.read_text(encoding="utf-8-sig")
        check("FAILED" not in dependencies, "Unresolved runtime dependencies")
        apk = stage / f"animal-island-demo-{version}-{build}.apk"
        shutil.copyfile(evidence / result["apk"], apk)
        (stage / "licenses").mkdir()
        repo = ROOT / "build/island-maven"
        artifacts = []
        shutil.copyfile(ROOT / "gradle/Apache-2.0.txt", stage / "licenses/Apache-2.0.txt")
        with ZipFile(apk) as app:
            check(app.testzip() is None, "Invalid APK")
            if "okhttp3/internal/publicsuffix/NOTICE" in app.namelist():
                (stage / "licenses/okhttp-publicsuffix-NOTICE.txt").write_bytes(app.read("okhttp3/internal/publicsuffix/NOTICE"))
            for module in ("tokens", "motion", "ui-kit"):
                coordinate = f"{group}:{module}:{version}"
                check(coordinate in dependencies, f"Missing {coordinate}")
                folder = repo / group.replace(".", "/") / module / version
                base = f"{module}-{version}"
                for ext in (".pom", ".module", ".aar", "-sources.jar"):
                    file = folder / (base + ext)
                    check(archivable(file) == Path(str(file) + ".sha256").read_text().strip(), f"Corrupt {file}")
                with ZipFile(folder / (base + ".aar")) as aar, ZipFile(folder / (base + "-sources.jar")) as sources:
                    check("classes.jar" in aar.namelist() and "META-INF/LICENSE" in sources.namelist(), coordinate)
                    for notice in (ROOT / module / "src/main/assets/licenses").glob("*.txt"):
                        path = "assets/licenses/" + notice.name
                        check(notice.read_bytes() == aar.read(path) == app.read(path), path)
                        shutil.copyfile(notice, stage / "licenses" / notice.name)
                artifacts.extend((f, f.relative_to(repo.parent)) for f in folder.iterdir() if f.is_file())
        pack(stage / f"animal-island-maven-{version}.zip", artifacts)
        pack(stage / f"animal-island-source-{version}.zip", ((f, Path("animal-island-compose") / f.relative_to(ROOT)) for f in source_files()))
        info = dict(version=version, versionCode=int(build), channel="beta", upstream=result["upstream"],
                    applicationId=result["applicationId"], apk=apk.name, apkSha256=archivable(apk),
                    galleryRoutes=len(result["registeredRoutes"]), jvmTests=tests, deviceTested=False,
                    dependency=f"{group}:ui-kit:{version}", license="MIT")
        (stage / "release.json").write_text(json.dumps(info, indent=2) + "\n", encoding="utf-8")
        files = sorted(p for p in stage.rglob("*") if p.is_file())
        (stage / "SHA256SUMS").write_text("".join(f"{archivable(f)}  {f.relative_to(stage).as_posix()}\n" for f in files), encoding="utf-8")
        pack(Path(temp) / (name + ".zip"), ((f, f.relative_to(stage)) for f in stage.rglob("*") if f.is_file()))
        stage.rename(output)
        (Path(temp) / (name + ".zip")).replace(bundle)
        print(output)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--runtime", type=Path, required=True, help="Gradle betaRuntimeClasspath dependencies report")
    package(parser.parse_args().runtime)
