"""Open registered Demo pages on one connected Android device and check their visible accessibility labels."""
import argparse
import json
from pathlib import Path
import re
import subprocess
from xml.etree import ElementTree

ROOT = Path(__file__).resolve().parents[1]
PLAN = json.loads((ROOT / "contracts/component-tasks.json").read_text(encoding="utf-8"))
PACKAGE = PLAN["galleryBuild"]["applicationId"]
LABELS = dict(re.findall(r'^    "([^"]+)" to "([^"]+)",$', next(
    (ROOT / "app/src/main").rglob("GalleryLabels.kt")).read_text(encoding="utf-8").split('internal fun galleryComponentTitle')[0], re.M))


def check(task, opts):
    route = task['demo']['route']
    title = task['publicEntry']
    expected = f"{title} {LABELS[title]}"
    serial = ["-s", opts.serial] if opts.serial else []
    def shell(*args):
        return subprocess.check_output(["adb", *serial, "shell", "-n", *args], timeout=opts.timeout,
                                       encoding="utf-8", errors="replace")
    start = shell('am', 'start', '-W', '-f', '0x10008000', '-n', PACKAGE + '/.MainActivity',
                  '--es', 'route', route, '--es', 'motion', opts.motion,
                  '--ez', 'dark', str(opts.dark).lower())
    if "Status: ok" not in start:
        raise ValueError(start.strip())
    for _ in range(3):
        # Non-interactive adb shells can have no controlling terminal. Dump
        # into a private temporary file instead of relying on /dev/tty.
        hierarchy = shell(
            't=$(mktemp /data/local/tmp/island.XXXXXX) || exit 1; '
            """trap 'rm -f "$t"' EXIT; """
            'uiautomator dump "$t" >/dev/null && cat "$t"'
        )
        if '<hierarchy' not in hierarchy or '</hierarchy>' not in hierarchy:
            continue
        xml = hierarchy[hierarchy.index('<hierarchy'):hierarchy.index('</hierarchy>')+len('</hierarchy>')]
        tree = ElementTree.fromstring(xml)
        texts = {n.get("text") for n in tree.iter("node") if n.get("package") == PACKAGE}
        if expected in texts and 'All components 全部组件' in texts:
            return
    raise ValueError(f"Missing page heading or navigation control: {expected}")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--serial")
    parser.add_argument("--dark", action="store_true")
    parser.add_argument("--motion", choices=["Off","Normal","Slow"], default="Off")
    parser.add_argument("--timeout", default=120, type=int)
    parser.add_argument("ids", nargs="*")
    opts = parser.parse_args()
    tasks = {task["id"]: task for task in PLAN["tasks"]}
    if set(opts.ids) - tasks.keys():
        parser.error(f"Unknown ID. Choose from {', '.join(tasks)}")
    failures = []
    for key in opts.ids or tasks.keys():
        try:
            check(tasks[key], opts)
            print("PASS", key, flush=True)
        except (ValueError, ElementTree.ParseError, subprocess.SubprocessError) as error:
            print("FAIL", key, error, flush=True)
            failures.append(key)
    if failures:
        raise SystemExit("Failed: " + ", ".join(failures))


if __name__ == "__main__":
    main()
