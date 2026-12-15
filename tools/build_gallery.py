"""Build a Gallery APK, validate launch metadata and signature, and save evidence."""

import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import shutil
import subprocess
import sys
import tempfile


ROOT = Path(__file__).resolve().parents[1]
PACKAGE = "io.github.animalisland.compose.gallery"
MAIN = f"{PACKAGE}.MainActivity"


def find_build_tools():
    sdk = os.environ.get("ANDROID_HOME") or os.environ.get("ANDROID_SDK_ROOT")
    if not sdk:
        raise ValueError("Set ANDROID_HOME to the Android SDK that Gradle uses.")
    for path in sorted((Path(sdk) / "build-tools").glob("*"), reverse=True):
        aapt = path / ("aapt.exe" if os.name == "nt" else "aapt")
        signer = path / ("apksigner.bat" if os.name == "nt" else "apksigner")
        if aapt.is_file() and signer.is_file():
            return aapt, signer
    raise ValueError("Android Build Tools with aapt and apksigner were not found.")


def archivable(file):
    with file.open("rb") as content:
        return hashlib.file_digest(content, "sha256").hexdigest()


def execute(command, destination):
    display = " ".join(map(str, command))
    print(display, flush=True)
    with destination.open("w", encoding="utf-8") as log:
        log.write(display + "\n")
        log.flush()
        with subprocess.Popen(command, cwd=ROOT, text=True, stdout=subprocess.PIPE, stderr=subprocess.STDOUT) as process:
            for line in process.stdout:
                log.write(line)
                if line.startswith(("BUILD ", "e: ", "FAILURE:", "w: ")):
                    print(line.rstrip(), flush=True)
            if process.wait():
                raise ValueError(f"Gradle failed. Build log: {destination}")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--revision", required=True, help="Unique build revision, for example r1.")
    parser.add_argument("--offline", action="store_true")
    parser.add_argument("--test", action="store_true", help="Also run motion and ui-kit JVM tests.")
    parser.add_argument("--beta", action="store_true", help="Assemble one non-debuggable Gallery from published local AARs.")
    options = parser.parse_args()
    if not re.fullmatch(r"[A-Za-z0-9][A-Za-z0-9.-]*", options.revision):
        raise ValueError("Invalid revision.")
    plan = json.loads((ROOT / "contracts/component-tasks.json").read_text(encoding="utf-8"))
    gallery = plan["galleryBuild"]
    archive = Path(gallery["archive"].replace("<revision>", options.revision))
    destination = ROOT / archive.parent
    if destination.exists():
        raise ValueError(f"Choose a new revision; evidence already exists: {destination}")
    destination.parent.mkdir(parents=True, exist_ok=True)
    work = Path(tempfile.mkdtemp(prefix=f".{options.revision}-", dir=destination.parent))
    aapt, signer = find_build_tools()
    arguments = [gallery["gradleTask"], "--console=plain"]
    if options.beta:
        gallery["apk"] = "app/build/outputs/apk/beta/app-beta.apk"
        arguments = [":app:assembleBeta", "-PislandRepository=build/island-maven", "--console=plain"]
    if options.offline:
        arguments.append("--offline")
    if options.test:
        arguments += [":motion:testDebugUnitTest", ":ui-kit:testDebugUnitTest"]
    wrapper = ["cmd", "/d", "/c", "gradlew.bat"] if os.name == "nt" else ["./gradlew"]
    execute(wrapper + arguments, work / "build.log")
    registry = ROOT / "app/build/generated/galleryRegistry/GalleryRegistry.kt"
    routes = re.findall(r'GalleryDemo\("[^"]+", "([^"]+)"', registry.read_text(encoding="utf-8"))
    expected_routes = [task["demo"]["route"] for task in plan["tasks"]]
    if routes != expected_routes:
        raise ValueError("Gallery registry does not match the expected set of routes.")
    apk = ROOT / gallery["apk"]
    badging = subprocess.check_output([str(aapt), "dump", "badging", str(apk)], text=True)
    expected = gallery["applicationId"]
    if re.search(r"(?m)^package: name='([^']+)'", badging).group(1) != expected:
        raise ValueError(f"APK application ID differs from {expected}")
    if options.beta:
        props = dict(line.split("=", 1) for line in (ROOT / "gradle.properties").read_text().splitlines()
                     if "=" in line and not line.startswith("#"))
        for key, prop in [("versionCode", "islandBuild"), ("versionName", "islandVersion")]:
            if f"{key}='{props[prop]}'" not in badging.splitlines()[0]:
                raise ValueError(f"Beta {key} differs from {prop}.")
        if "application-debuggable" in badging:
            raise ValueError("Beta APK must be non-debuggable.")
    if f"launchable-activity: name='{MAIN}'" not in badging:
        raise ValueError("APK does not declare the Gallery launcher.")
    signature = subprocess.run([str(signer), "verify", "--verbose", "--print-certs", str(apk)], capture_output=True, text=True, check=True)
    target = work / archive.name
    shutil.copyfile(apk, target)
    manifest = {
        "task": "gallery",
        "revision": options.revision,
        "upstream": plan["upstream"],
        "gradle": " ".join(wrapper + arguments),
        "applicationId": expected,
        "activity": MAIN,
        "registeredRoutes": routes,
        "apk": target.name,
        "sha256": archivable(target),
        "status": "built",
    }
    (work / "result.json").write_text(json.dumps(manifest, indent=2) + "\n", encoding="utf-8")
    (work / "apk-badging.txt").write_text(badging, encoding="utf-8")
    (work / "apk-signature.txt").write_text(signature.stdout, encoding="utf-8")
    if destination.exists():
        raise ValueError(f"Concurrent build already saved evidence: {destination}")
    work.rename(destination)
    print(destination / target.name)


if __name__ == "__main__":
    try:
        main()
    except (OSError, ValueError, subprocess.CalledProcessError) as error:
        sys.exit(str(error))
