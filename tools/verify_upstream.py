"""Validate the snapshot pinned by upstream-map.json using Python 3.9+."""

import argparse
import hashlib
import json
from pathlib import Path
import stat
import sys


ROOT = Path(__file__).resolve().parents[1]


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "--require-read-only",
        action="store_true",
        help="Check POSIX write bits on the snapshot tree as well as file hashes.",
    )
    options = parser.parse_args()
    pinned = json.loads((ROOT / "upstream-map.json").read_text(encoding="utf-8"))["upstream"]
    metadata_path = ROOT / pinned["metadata"]
    metadata = json.loads(metadata_path.read_text(encoding="utf-8"))
    for field in ("package", "repository", "version", "tag", "commit"):
        if pinned[field] != metadata[field]:
            raise ValueError(f"upstream-map.json disagrees with snapshot metadata: {field}")
    snapshot = ROOT / pinned["snapshot"]
    if snapshot.resolve() != (metadata_path.parent / metadata["snapshot"]).resolve():
        raise ValueError("upstream-map.json disagrees with snapshot metadata: snapshot")
    manifest_path = metadata_path.parent / metadata["fileManifest"]
    expected = json.loads(manifest_path.read_text(encoding="utf-8"))
    if metadata["fileCount"] != len(expected):
        raise ValueError("Snapshot file count disagrees with the checksum manifest.")
    if not snapshot.is_dir():
        raise ValueError(f"Snapshot directory is missing: {snapshot}")

    seen = set()
    issues = []
    for path in [snapshot, *sorted(snapshot.rglob("*"))]:
        relative = path.relative_to(snapshot).as_posix()
        mode = path.lstat().st_mode
        if options.require_read_only and mode & (stat.S_IWUSR | stat.S_IWGRP | stat.S_IWOTH):
            issues.append(f"Writable: {relative}")
        if stat.S_ISDIR(mode):
            continue
        if not stat.S_ISREG(mode):
            issues.append(f"Unexpected entry type: {relative}")
            continue
        seen.add(relative)
        if relative not in expected:
            issues.append(f"Unexpected file: {relative}")
        elif hashlib.sha256(path.read_bytes()).hexdigest() != expected[relative]:
            issues.append(f"Checksum mismatch: {relative}")
    issues.extend(f"Missing file: {relative}" for relative in sorted(expected.keys() - seen))
    if issues:
        print("\n".join(issues), file=sys.stderr)
        return 1
    print(f"Verified {len(seen)} files for {metadata['tag']} ({metadata['commit']}).")
    if options.require_read_only:
        print("Snapshot files and directories have no POSIX write bits.")
    return 0


if __name__ == "__main__":
    try:
        sys.exit(main())
    except (OSError, KeyError, ValueError) as error:
        sys.exit(str(error))
