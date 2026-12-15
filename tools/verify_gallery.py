"""Verify the shared Demo APK and show which component routes it contains."""

import argparse
import json
from pathlib import Path
import re
import sys

from build_gallery import ROOT, archivable


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--revision", required=True, help="The revision passed to build_gallery.py.")
    options = parser.parse_args()
    if not re.fullmatch(r"[A-Za-z0-9][A-Za-z0-9.-]*", options.revision):
        raise ValueError("Invalid revision.")
    plan = json.loads((ROOT / "contracts/component-tasks.json").read_text(encoding="utf-8"))
    archive = Path(plan["galleryBuild"]["archive"].replace("<revision>", options.revision))
    directory = ROOT / archive.parent
    result = json.loads((directory / "result.json").read_text(encoding="utf-8"))
    tasks = plan["tasks"]
    routes = [task["demo"]["route"] for task in tasks]
    if (result["task"] != "gallery" or result["revision"] != options.revision
            or result["applicationId"] != plan["galleryBuild"]["applicationId"]
            or result["upstream"] != plan["upstream"] or result["registeredRoutes"] != routes
            or result["apk"] != archive.name):
        raise ValueError("Gallery evidence does not match the task catalog.")
    if archivable(ROOT / archive) != result["sha256"]:
        raise ValueError(f"APK hash differs from its record: {archive}.")
    signature = (directory / "apk-signature.txt").read_text(encoding="utf-8")
    build = (directory / "build.log").read_text(encoding="utf-8")
    if not signature.startswith("Verifies") or "BUILD SUCCESSFUL" not in build:
        raise ValueError("The gallery APK signature or Gradle build did not pass.")
    print("# 统一 Demo APK 构建记录\n")
    print(f"- APK `{archive.as_posix()}`")
    print(f"- 命令 `{result['gradle']}`")
    print(f"- SHA-256 `{result['sha256']}`")
    print(f"- 已注册 {len(routes)} 个中英双语演示入口。\n")
    print("| 组件 | 画廊路由 |\n| --- | --- |")
    for task, route in zip(tasks, routes, strict=True):
        print(f"| {task['publicEntry']} | `{route}` |")


if __name__ == "__main__":
    try:
        main()
    except (KeyError, OSError, ValueError) as error:
        sys.exit(str(error))
