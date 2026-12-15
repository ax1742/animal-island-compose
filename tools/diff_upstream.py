"""Compare verified snapshots and compute the component retest set without modifying either snapshot."""

import argparse
from collections import defaultdict
import hashlib
import json
from pathlib import Path, PurePosixPath
import posixpath
import re
import sys

from extract_effects import evidence


ROOT = Path(__file__).resolve().parents[1]


def read_json(path):
    return json.loads(path.read_text(encoding="utf-8"))


def snapshot(root):
    if not root.is_dir() or root.is_symlink():
        raise ValueError(f"Invalid snapshot directory: {root}")
    metadata = read_json(root.with_name(f"{root.name}.metadata.json"))
    if metadata["snapshot"] != root.name:
        raise ValueError(f"Snapshot metadata differs from directory: {root}")
    files = read_json(root.parent / metadata["fileManifest"])
    actual = {}
    for path in root.rglob("*"):
        if path.is_symlink():
            raise ValueError(f"Symlinks are not valid snapshot files: {path}")
        if path.is_file():
            actual[path.relative_to(root).as_posix()] = hashlib.sha256(path.read_bytes()).hexdigest()
    if files != actual or metadata["fileCount"] != len(files):
        raise ValueError(f"Snapshot integrity check failed: {root}")
    return metadata, files


def motion(path, root):
    file = root / path
    if not file.exists() or file.suffix not in {".less", ".css", ".ts", ".tsx"}:
        return None
    contents = file.read_text(encoding="utf-8")
    parts = evidence(file, root).get(path, {}).get("motion", [])
    frames = []
    for opening in re.finditer(r"@keyframes\s+[\w-]+\s*\{", contents):
        depth = 1
        for closing in re.finditer(r"[{}]", contents[opening.end():]):
            depth += 1 if closing[0] == "{" else -1
            if depth == 0:
                frames.append(contents[opening.start():opening.end() + closing.end()])
                break
    # Inline/minified declarations are valid CSS too; the evidence index is line-oriented.
    inline = re.findall(r"(?:animation|transition)(?:-[\w-]+)?\s*:[^;{}]+|--[\w-]*(?:duration|delay|eas(?:e|ing))[\w-]*\s*:[^;{}]+", contents)
    return ([{"inline": " ".join(value.split())} for value in inline] + [{key: value for key, value in part.items() if key != "line"} for part in parts],
            [" ".join(frame.split()) for frame in frames])


def exports(root):
    entry = root / "src/index.ts"
    result = defaultdict(set)
    if not entry.is_file():
        return result
    pattern = r"export\s+(type\s+)?(?:\{([^}]+)\}|(\*\s*(?:as\s+\w+)?))\s+from\s+['\"]\./components/([^'\"]+)['\"]"
    for declaration in re.finditer(pattern, entry.read_text(encoding="utf-8")):
        prefix, symbols, wildcard, family = declaration.groups()
        symbols = symbols or wildcard
        result[family].update((bool(prefix), " ".join(symbol.split())) for symbol in symbols.split(",") if symbol.strip())
    return result


def import_dependents(root, files):
    """Resolve relative source imports, including barrels, in both versions."""
    reverse = defaultdict(set)
    for source in files:
        if PurePosixPath(source).suffix not in {".ts", ".tsx", ".js", ".jsx", ".less", ".css"}:
            continue
        text = (root / source).read_text(encoding="utf-8")
        for spec in re.findall(r"(?:from\s*|import\s*(?:\(\s*)?|require\(\s*|@import\s*(?:\([^)]*\)\s*)?)[\"'](\.[^\"']+)[\"']", text):
            base = posixpath.normpath(posixpath.join(posixpath.dirname(source), spec))
            candidates = [base] + [base + ext for ext in (".ts", ".tsx", ".js", ".jsx", ".less", ".css")] + [base + "/index" + ext for ext in (".ts", ".tsx", ".js", ".jsx")]
            for dependency in candidates:
                if dependency in files:
                    reverse[dependency].add(source)
    return reverse


def compare(old, candidate):
    source, files = snapshot(old)
    target, new_files = snapshot(candidate)
    if source["package"] != target["package"] or source["repository"] != target["repository"]:
        raise ValueError("Both snapshots must originate from the same upstream.")
    plan = read_json(ROOT / "contracts/component-tasks.json")
    tasks = {task["id"]: task for task in plan["tasks"]}
    by_family = defaultdict(set)
    source_users = defaultdict(set)
    downstream = defaultdict(set)
    for task_id, task in tasks.items():
        by_family[task["family"]].add(task_id)
        for dependency in task["prerequisites"]:
            downstream[dependency["task"]].add(task_id)
        for dependency in task["sharedPrerequisites"]:
            if dependency["owner"] != task_id:
                downstream[dependency["owner"]].add(task_id)
        for key in ("styles", "support"):
            for path in task["sources"][key]:
                source_users[path].add(task_id)

    reverse = import_dependents(old, files)
    for path, users in import_dependents(candidate, new_files).items():
        reverse[path].update(users)
    categories = {name: [] for name in ("tokens", "motion", "styles", "components", "shared", "other")}
    affected, new_families = set(), set()
    changed_sources = set()
    for path in sorted(files.keys() | new_files.keys()):
        if files.get(path) == new_files.get(path):
            continue
        if ".test." not in path and ".spec." not in path:
            changed_sources.add(path)
        status = "modified" if path in files and path in new_files else "added" if path in new_files else "removed"
        entry = {"path": path, "status": status}
        if path.startswith("src/styles/"):
            categories["tokens"].append(entry)
            affected.update(tasks)
        elif path.startswith("src/components/"):
            family = path.split("/")[2]
            if ".test." not in path and ".spec." not in path:
                affected.update(by_family[family])
                if not by_family[family] and status == "added":
                    new_families.add(family)
            categories["styles" if path.endswith((".less", ".css")) else "components"].append(entry)
        elif path.startswith(("src/internal/", "src/assets/")):
            categories["shared"].append(entry)
            affected.update(source_users[path])
            if path.startswith("src/assets/fonts/"):
                affected.update(tasks)
            if path.startswith("src/assets/image/"):
                affected.update(by_family["Background"] | by_family["Progress"])
            if path.startswith("src/internal/"):
                for owner_task in tasks.values():
                    for need in owner_task["sharedPrerequisites"]:
                        if (path.startswith("src/internal/Wave.") or path == "src/internal/wave.module.less") and need["id"] == "wave":
                            affected.add(owner_task["id"])
                        if path.startswith("src/internal/scrollLock.") and need["id"] == "overlay-host":
                            affected.add(owner_task["id"])
        else:
            categories["other"].append(entry)
            if path == "src/index.ts":
                previous, following = exports(old), exports(candidate)
                for family in previous.keys() | following.keys():
                    if previous.get(family) != following.get(family):
                        affected.update(by_family[family])
                new_families.update(following.keys() - previous.keys())
            if path == "package.json":
                previous = read_json(old / path) if path in files else {}
                following = read_json(candidate / path) if path in new_files else {}
                fields = ("dependencies", "peerDependencies", "optionalDependencies", "exports", "sideEffects")
                if any(previous.get(field) != following.get(field) for field in fields):
                    affected.update(tasks)
            if path == "LICENSE":
                affected.update(tasks)
        if path.startswith("src/") and ".test." not in path and ".spec." not in path:
            old_motion, new_motion = motion(path, old), motion(path, candidate)
            if old_motion != new_motion and (any(old_motion or ()) or any(new_motion or ())):
                categories["motion"].append(entry)
    pending_sources = list(changed_sources)
    while pending_sources:
        path = pending_sources.pop()
        affected.update(source_users[path])
        if path.startswith("src/components/") and ".test." not in path and ".spec." not in path:
            affected.update(by_family[path.split("/")[2]])
        for user in reverse[path] - changed_sources:
            if ".test." not in user and ".spec." not in user:
                changed_sources.add(user)
                pending_sources.append(user)
    pending = list(affected)
    while pending:
        for child in downstream[pending.pop()] - affected:
            affected.add(child)
            pending.append(child)
    return {
        "baseline": {"version": source["version"], "commit": source["commit"]},
        "candidate": {"version": target["version"], "commit": target["commit"]},
        "licenseChanged": files.get("LICENSE") != new_files.get("LICENSE"),
        "changes": categories,
        "affectedTasks": [task["id"] for task in plan["tasks"] if task["id"] in affected],
        "candidateComponentDirectories": sorted(new_families),
    }


def markdown(result):
    before, after = result["baseline"], result["candidate"]
    lines = [
        "# 上游版本差异", "",
        f"基线 `{before['version']}` · `{before['commit']}`",
        f"候选 `{after['version']}` · `{after['commit']}`", "",
        f"LICENSE 文件{'有变更' if result['licenseChanged'] else '一致'}。", "",
    ]
    labels = {
        "tokens": "令牌与公共样式", "motion": "动画和时序", "styles": "组件样式",
        "components": "组件源文件与上游测试", "shared": "共享实现和资源", "other": "构建、导出和文档",
    }
    for key, entries in result["changes"].items():
        lines += [f"## {labels[key]}（{len(entries)}）", ""]
        lines.extend([f"- `{item['path']}` · {item['status']}" for item in entries] or ["无变更。"])
        lines.append("")
    lines += ["## 待重验任务", "", "、".join(f"`{x}`" for x in result["affectedTasks"]) or "无。", ""]
    if result["candidateComponentDirectories"]:
        lines += ["## 待核实的新组件目录", "", ", ".join(result["candidateComponentDirectories"]), ""]
    return "\n".join(lines)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("candidate", type=Path)
    parser.add_argument("--baseline", type=Path, default=ROOT / read_json(ROOT / "upstream-map.json")["upstream"]["snapshot"])
    parser.add_argument("--json", action="store_true")
    options = parser.parse_args()
    changes = compare(options.baseline.resolve(), options.candidate.resolve())
    print(json.dumps(changes, ensure_ascii=False, indent=2) if options.json else markdown(changes))


if __name__ == "__main__":
    try:
        main()
    except (OSError, ValueError) as error:
        sys.exit(str(error))
