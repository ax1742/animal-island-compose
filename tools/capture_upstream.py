"""Fetch a published tag as a new verified, read-only snapshot."""

import argparse
import hashlib
import io
import json
from pathlib import Path, PurePosixPath
import re
import subprocess
import sys
import tarfile
import tempfile
from datetime import datetime, timezone
from urllib.request import urlopen


ROOT = Path(__file__).resolve().parents[1]
PIN = json.loads((ROOT / "upstream-map.json").read_text(encoding="utf-8"))["upstream"]


def capture(version):
    if not re.fullmatch(r"\d+\.\d+\.\d+(?:-[0-9A-Za-z][0-9A-Za-z.-]*)?", version):
        raise ValueError("Provide an npm release version, for example 4.0.2.")
    tag = f"v{version}"
    name = f"{PIN['package']}-{version}"
    upstream = ROOT / "upstream"
    target = upstream / name
    metadata_path = upstream / f"{name}.metadata.json"
    hashes_path = upstream / f"{name}.sha256.json"
    if any(path.exists() or path.is_symlink() for path in (target, metadata_path, hashes_path)):
        raise ValueError(f"This version already exists: {target}")
    package_url = f"https://registry.npmjs.org/{PIN['package']}/{version}"
    with urlopen(package_url, timeout=30) as response:
        release = json.load(response)
    integrity = release.get("dist", {}).get("integrity")
    if not isinstance(integrity, str) or not integrity:
        raise ValueError("The npm publication has no distribution integrity metadata.")
    with tempfile.TemporaryDirectory(prefix=".upstream-", dir=upstream) as temp:
        work = Path(temp)
        git = ["git", "-C", str(work)]
        subprocess.run([*git, "init", "-q"], check=True)
        subprocess.run([*git, "fetch", "--depth=1", PIN["repository"], f"refs/tags/{tag}:refs/tags/{tag}"], check=True)
        commit = subprocess.check_output([*git, "rev-parse", f"{tag}^{{commit}}"], text=True).strip()
        if commit != release.get("gitHead") or release.get("version") != version:
            raise ValueError(f"Git tag and npm publication disagree: {tag}")
        archive = subprocess.check_output([*git, "archive", "--format=tar", tag])
        snapshot = work / name
        snapshot.mkdir()
        hashes = {}
        with tarfile.open(fileobj=io.BytesIO(archive), mode="r:") as tar:
            for entry in tar:
                relative = PurePosixPath(entry.name)
                if not relative.parts or relative.is_absolute() or ".." in relative.parts:
                    raise ValueError(f"Invalid source path: {entry.name}")
                path = snapshot.joinpath(*relative.parts)
                if entry.isdir():
                    path.mkdir(parents=True, exist_ok=True)
                elif entry.isfile():
                    data = tar.extractfile(entry).read()
                    path.parent.mkdir(parents=True, exist_ok=True)
                    path.write_bytes(data)
                    path.chmod(entry.mode & ~0o222)
                    hashes[relative.as_posix()] = hashlib.sha256(data).hexdigest()
                else:
                    raise ValueError(f"Unexpected archive member: {entry.name}")
        package = json.loads((snapshot / "package.json").read_text(encoding="utf-8"))
        license_ = package.get("license")
        if package["name"] != PIN["package"] or package["version"] != version or license_ != release.get("license"):
            raise ValueError("The snapshot package metadata does not match npm.")
        if "LICENSE" not in hashes:
            raise ValueError("The candidate does not contain LICENSE; check its distribution terms.")
        metadata = {
            "schemaVersion": 1,
            "repository": PIN["repository"],
            "package": PIN["package"],
            "version": version,
            "tag": tag,
            "commit": commit,
            "tagObject": subprocess.check_output([*git, "rev-parse", tag], text=True).strip(),
            "tree": subprocess.check_output([*git, "rev-parse", f"{commit}^{{tree}}"], text=True).strip(),
            "snapshotDate": datetime.now(timezone.utc).date().isoformat(),
            "snapshotTimezone": "UTC",
            "snapshot": name,
            "license": {"spdx": license_, "file": "LICENSE"},
            "npm": {"metadataUrl": package_url, "gitHead": commit, "integrity": integrity},
            "sourceArchive": {"format": "git archive --format=tar", "sha256": hashlib.sha256(archive).hexdigest()},
            "fileCount": len(hashes),
            "fileManifest": hashes_path.name,
        }
        try:
            hashes_path.open("x", encoding="utf-8").write(json.dumps(hashes, indent=2, sort_keys=True) + "\n")
            try:
                metadata_path.open("x", encoding="utf-8").write(json.dumps(metadata, indent=2) + "\n")
                try:
                    for directory in [snapshot, *snapshot.rglob("*")]:
                        if directory.is_dir():
                            directory.chmod(directory.stat().st_mode & ~0o222)
                    snapshot.rename(target)
                except OSError:
                    metadata_path.unlink()
                    raise
            except OSError:
                hashes_path.unlink()
                raise
        finally:
            if snapshot.exists():
                for directory in [snapshot, *snapshot.rglob("*")]:
                    if directory.is_dir():
                        directory.chmod(directory.stat().st_mode | 0o200)
    print(target)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("version")
    try:
        capture(parser.parse_args().version)
    except (OSError, ValueError, subprocess.CalledProcessError) as error:
        sys.exit(str(error))
