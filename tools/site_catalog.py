"""Generate the public component list from the same route and label data as the app."""
import argparse
import json
import re
from pathlib import Path

root = Path(__file__).resolve().parents[1]
parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument("--check", action="store_true")
options = parser.parse_args()
labels = (root / "app/src/main/kotlin/io/github/animalisland/compose/gallery/GalleryLabels.kt").read_text(encoding="utf-8")
names = dict(re.findall(r'"([^"]+)" to "([^"]+)"', labels.split("internal fun galleryComponentTitle")[0]))
tasks = json.loads((root / "contracts/component-tasks.json").read_text(encoding="utf-8"))["tasks"]
categories = dict(primitives="基础", form="表单", feedback="反馈", navigation="导航", data="数据展示", composite="复合")
rows = []
lines = ["# 组件索引", "", "[首页](README.md) · [快速接入](README.md#接入组件库) · [组件依赖图](contracts/component-dependencies.md)", "",
         "在 Android 画廊中搜索中英文名称。点击下方链接，查看 Compose 实现、调用示例和适配约定。"]
last = None
for task in tasks:
    name = task["publicEntry"]
    category = categories[task["category"]]
    if category != last:
        lines.extend(["", "## " + category, "", "| 组件 | 画廊路由 | 源码 |", "| --- | --- | --- |"])
        last = category
    impl, demo, route, contract = task["compose"]["file"], task["demo"]["file"], task["demo"]["route"], task["contract"]
    for path in [impl, demo, contract]:
        if not (root / path).is_file():
            raise SystemExit("Missing link " + path)
    rows.append(dict(name=name, zh=names[name], group=category, impl=impl, demo=demo, route=route, contract=contract))
    lines.append(f"| {name} {names[name]} | `{route}` | [实现]({impl}) · [示例]({demo}) · [契约]({contract}) |")
outputs = {"COMPONENTS.md": "\n".join(lines)+"\n", "docs/catalog.js": "const catalog = "+json.dumps(rows, ensure_ascii=False, indent=2)+";\n"}
for file, content in outputs.items():
    if options.check:
        if (root / file).read_text(encoding="utf-8") != content:
            raise SystemExit("Out of date: " + file)
    else:
        (root / file).write_text(content, encoding="utf-8")
print(f"{len(rows)} public routes, {3*len(rows)} links checked")
