"""Render Stage 3 inventory and task cards from the reviewed task plan."""

import argparse
from collections import Counter
import json
from pathlib import Path
import sys


ROOT = Path(__file__).resolve().parents[1]


def read_json(path):
    return json.loads(path.read_text(encoding="utf-8"))


def source_link(prefix, evidence):
    path = evidence["path"]
    line = evidence.get("line")
    fragment = f"#L{line}" if line is not None else ""
    return f"[{Path(path).name}{':' + str(line) if line else ''}]({prefix}/{path}{fragment})"


def render_card(task, by_id, groups, snapshot):
    target = task["compose"]
    demo = task["demo"]
    sources = task["sources"]
    tokens = task["tokens"]
    source_dir = f"../../{snapshot}"
    status = {"planned": "待移植", "implemented": "已实现", "built": "已纳入画廊构建", "accepted": "人工已验收", "frozen": "已冻结"}
    lines = [
        f"# {task['publicEntry']} 移植任务", "",
        f"顺序 {task['order']:02d} · {groups[task['category']]} · {status[task['status']]}",
        "",
    ]
    if task["sample"]:
        lines.extend([f"**样板组件**。{task['sample']}。", ""])
    lines.extend([
        "## 上游来源和契约", "",
        f"- 入口 {source_link(source_dir, sources['entry'])} · [状态、Props、事件、插槽与布局](../{Path(task['contract']).parent.name}/{Path(task['contract']).name})。",
    ])
    for key, label in (("support", "相关源码"), ("styles", "样式"), ("tests", "上游测试")):
        if sources[key]:
            refs = " · ".join(source_link(source_dir, {"path": path}) for path in sources[key])
            lines.append(f"- {label} {refs}。")
    if task["aliases"]:
        lines.append("- 同一任务覆盖伴生入口 " + "、".join(f"`{alias}`" for alias in task["aliases"]) + "。")
    lines.extend(["", "## 实现前置", ""])
    for key, label in (("runtime", "运行时令牌"), ("less", "Less 编译期令牌"), ("localCss", "局部 CSS 属性"), ("styles", "已有 Kotlin 样式预设")):
        if tokens[key]:
            lines.append(f"- {label} " + "、".join(f"`{token}`" for token in tokens[key]) + "。")
    if not any(tokens.values()):
        lines.append("- 使用阶段 2 的基础主题约定，局部值以该组件源码和契约为准。")
    for dependency in task["prerequisites"]:
        parent = by_id[dependency["task"]]
        evidence = source_link(source_dir, dependency["source"])
        note = dependency.get("note", "上游直接使用此组件。")
        lines.append(f"- 前置 [{parent['publicEntry']}]({parent['id']}.md)。{note} {evidence}")
    for shared in task["sharedPrerequisites"]:
        evidence = source_link(source_dir, shared["source"])
        if shared["owner"] == task["id"]:
            lines.append(f"- 本次建立共享能力「{shared['description']}」。{evidence}")
        else:
            owner = by_id[shared["owner"]]
            lines.append(f"- 复用「{shared['description']}」，由 [{owner['publicEntry']}]({shared['owner']}.md) 先行验收。{evidence}")
    for work in task["infrastructure"]:
        lines.append(f"- {work}")
    lines.extend([
        "", "## Compose 入口与演示", "",
        "| 项目 | 规划值 |", "| --- | --- |",
        f"| 组件文件 | `{target['file']}` |",
        f"| 组件入口 | `{target['symbol']}` |",
        f"| Android Studio 预览 | `@Preview {target['previewSymbol']}` |",
        f"| Demo 文件 | `{demo['file']}` |",
        f"| Gallery 路由 | `{demo['route']}` |",
        "", task["demoAcceptance"],
        "", "## 动效清单与验收", "",
        *[f"- [{slug}](../motion-semantics.md#{slug})" for slug in task["motionPresets"]],
        "", task["visualAcceptance"],
        "", "演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。",
        "", "## 画廊构建", "",
        "从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。",
        "",
    ])
    return "\n".join(lines)


def render_inventory(plan, by_id):
    total = len(plan["tasks"])
    families = len({task["family"] for task in plan["tasks"]})
    counts = Counter(task["category"] for task in plan["tasks"])
    lines = [
        "# Animal Island UI 4.0.2 组件清单与移植顺序", "",
        f"共 {families} 个组件族，{total} 个画廊演示入口。任务顺序按类别排列后检查组件依赖和共享能力的首个实现任务。"
        "样板用于建立可复用的实现与核验方式，各入口共同纳入画廊构建。", "",
        "[依赖图](component-dependencies.md) · [验收约定](component-acceptance.md) · [机器可读任务表](component-tasks.json)",
        "", "## 五个样板", "",
        "| 任务 | 作为样板的职责 |", "| --- | --- |",
    ]
    for task in plan["tasks"]:
        if task["sample"]:
            lines.append(f"| [{task['publicEntry']}](tasks/{task['id']}.md) | {task['sample']} |")
    for category, label in plan["categories"].items():
        lines.extend(["", f"## {label} · {counts[category]} 项", ""])
        if not counts[category]:
            lines.append("4.0.2 库入口未公开页面模板。演示站的首页、导航、图标展示、Skill 与组件页面属于参考素材。")
            continue
        lines.extend(["| 顺序 | 任务 | 画廊路由 | 组件前置 |", "| --- | --- | --- | --- |"])
        for task in (item for item in plan["tasks"] if item["category"] == category):
            dependencies = [
                f"[{by_id[item['task']]['publicEntry']}](tasks/{item['task']}.md)"
                for item in task["prerequisites"]
            ]
            lines.append(
                f"| {task['order']:02d} | [{task['publicEntry']}](tasks/{task['id']}.md) "
                f"| `{task['demo']['route']}` | {'、'.join(dependencies) or '—'} |"
            )
    return "\n".join(lines) + "\n"


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--check", action="store_true", help="Compare the generated content with files on disk.")
    args = parser.parse_args()
    plan = read_json(ROOT / "contracts/component-tasks.json")
    upstream = read_json(ROOT / "upstream-map.json")["upstream"]
    by_id = {task["id"]: task for task in plan["tasks"]}
    outputs = {ROOT / "contracts/component-inventory.md": render_inventory(plan, by_id)}
    for item in plan["tasks"]:
        outputs[ROOT / item["task"]] = render_card(item, by_id, plan["categories"], upstream["snapshot"])
    for path, contents in outputs.items():
        if args.check:
            if path.read_text(encoding="utf-8") != contents:
                sys.exit(f"Regenerate {path.relative_to(ROOT).as_posix()}.")
        else:
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_text(contents, encoding="utf-8")
    print(f"{'Verified' if args.check else 'Rendered'} {len(plan['tasks'])} task cards and the inventory.")


if __name__ == "__main__":
    main()
