"""Index the pinned style and animation evidence without evaluating Less."""

import argparse
import json
from pathlib import Path
import re


ROOT = Path(__file__).resolve().parents[1]
STYLE_PROPERTIES = (
    r"(?:min-|max-)?(?:width|height)|padding(?:-[\w-]+)?|margin(?:-[\w-]+)?|gap"
    r"|(?:font|background|border|shadow|box-shadow|line-height|letter-spacing|z-index|grid|overflow|align|justify)"
    r"(?:-[\w-]+)?|position|display|visibility|clip-path|transform(?:-origin)?|opacity"
)
MOTION_PROPERTIES = r"(?:-webkit-)?(?:animation|transition)(?:-[\w-]+)?|--[\w-]*(?:duration|delay|eas(?:e|ing))[\w-]*"
DECLARATION = re.compile(
    rf"^[ \t]*(?P<name>{STYLE_PROPERTIES}|{MOTION_PROPERTIES})[ \t]*:\s*(?P<value>[^;{{}}]+);",
    re.MULTILINE,
)
JS_MOTION = re.compile(
    r"\b(setTimeout|clearTimeout|setInterval|clearInterval|requestAnimationFrame|cancelAnimationFrame|"
    r"animation(?:Duration|Delay|PlayState)|transition(?:Duration|Delay)|animationend|transitionend)\b"
    r"|\b(?:[A-Z]+_)+(?:DURATION|DELAY|STEP|INTERVAL|MS)\b"
)


def evidence(path, root):
    text = path.read_text(encoding="utf-8")
    source = path.relative_to(root).as_posix()
    styles, motion = [], []
    if path.suffix in {".less", ".css"}:
        for match in DECLARATION.finditer(text):
            name, value = match.group("name", "value")
            entry = {
                "line": text.count("\n", 0, match.start()) + 1,
                "property": name,
                "value": " ".join(value.split()),
            }
            (motion if re.fullmatch(MOTION_PROPERTIES, name) else styles).append(entry)
        for number, line in enumerate(text.splitlines(), 1):
            if re.match(r"\s*@(?:keyframes|media|container)\b", line):
                item = {"line": number, "rule": line.strip()}
                (motion if "keyframes" in line or "reduced-motion" in line else styles).append(item)
    else:
        motion = [
            {"line": number, "expression": line.strip()}
            for number, line in enumerate(text.splitlines(), 1)
            if not line.lstrip().startswith(("//", "*")) and JS_MOTION.search(line)
        ]
    result = {}
    if styles:
        result["styles"] = sorted(styles, key=lambda item: item["line"])
    if motion:
        result["motion"] = sorted(motion, key=lambda item: item["line"])
    return {source: result} if result else {}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.parse_args()
    upstream = json.loads((ROOT / "upstream-map.json").read_text(encoding="utf-8"))["upstream"]
    source = ROOT / upstream["snapshot"]
    files = {}
    for directory in ("components", "internal", "styles"):
        for path in sorted((source / "src" / directory).rglob("*")):
            if path.is_file() and path.suffix in {".less", ".css", ".ts", ".tsx"} and ".test." not in path.name:
                files.update(evidence(path, source))
    print(json.dumps({"version": upstream["version"], "commit": upstream["commit"], "files": files},
                     ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
