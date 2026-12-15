"""Check that the spec, indexes, Android token targets, and pinned source agree."""

import json
from pathlib import Path
import re
import subprocess
import sys


ROOT = Path(__file__).resolve().parents[1]
STATES = ("default", "hover", "pressed", "focus", "disabled", "loading", "error", "selected")


def require(condition, message):
    if not condition:
        raise ValueError(message)


def read_json(path):
    return json.loads(path.read_text(encoding="utf-8"))


def verify_token_mappings(mappings, upstream):
    css = (upstream / "src/styles/themes/default.less").read_text(encoding="utf-8")
    less = (upstream / "src/styles/variables.less").read_text(encoding="utf-8")
    aliases = dict(re.findall(r"^\s*(--animal-[\w-]+):\s*@([\w-]+);", css, re.MULTILINE))
    values = dict(re.findall(r"^@([\w-]+):\s*([^;]+);", less, re.MULTILINE))
    public = set()
    for mapping in mappings["designTokens"] + mappings["animationTokens"]:
        if mapping["scope"] == "android-extension":
            require(mapping["upstream"] is None, mapping)
            continue
        source = upstream / mapping["upstream"]
        require(mapping["symbol"] in source.read_text(encoding="utf-8"), mapping)
        if mapping["scope"] != "runtime":
            continue
        symbol = mapping["symbol"]
        require(symbol in aliases and symbol not in public, mapping)
        public.add(symbol)
        require(mapping["origin"]["symbol"] == "@" + aliases[symbol], mapping)
        require(mapping["value"] == " ".join(values[aliases[symbol]].split()), mapping)
    require(public == aliases.keys(), "Missing or extra runtime CSS token")
    return public


def verify_effects(path):
    actual = subprocess.check_output([sys.executable, str(ROOT / "tools/extract_effects.py")])
    require(json.loads(actual) == read_json(path), "The effect index differs from the pinned source.")
    return read_json(path)


def verify_links(documents):
    for document in documents:
        text = document.read_text(encoding="utf-8")
        for _, target in re.findall(r"\[([^\]]*)\]\(([^)]+)\)", text):
            if target.startswith(("https://", "http://", "#")):
                continue
            if target.startswith("..") or "/" in target or "." in target:
                resolved = document.parent / target.split("#", 1)[0]
                require(resolved.exists(), f"{document.name} links to {target}.")


def verify_components(mappings, catalogs, upstream, public):
    api = read_json(ROOT / catalogs["api"])
    effects = verify_effects(ROOT / catalogs["effects"])
    names = set(re.findall(r"from './components/([^']+)'", (upstream / "src/index.ts").read_text(encoding="utf-8")))
    require(api["components"].keys() == names, "API index does not cover the exported component families.")
    require(
        {entry["name"] for entry in mappings["components"]} == names == {entry["id"] for entry in mappings["stylePresets"]},
        "Component and style mappings must cover the full public list.",
    )

    semantic = (ROOT / catalogs["motion"]).read_text(encoding="utf-8")
    cards = {item["id"]: item for item in mappings["motionPresets"]}
    require(len(cards) == len(mappings["motionPresets"]), "Motion IDs are duplicated.")
    require(cards.keys() == set(re.findall(r"^## ([a-z][\w-]*)$", semantic, re.MULTILINE)), "Motion card index differs.")
    source_code = "\n".join(
        p.read_text(encoding="utf-8")
        for module in ("tokens", "motion")
        for p in (ROOT / module / "src/main/kotlin").rglob("*.kt")
    )
    for card in cards.values():
        require(card["compose"], card)
        require(all((upstream / path).is_file() for path in card["sources"]), card)
        require(all(target.rsplit(".", 1)[-1] in source_code for target in card["compose"]), card)
    for style in mappings["stylePresets"]:
        require(set(style["runtimeTokens"]) <= public, style)
        require(all((upstream / ref).is_file() for ref in style["sources"]), style)
        if style["compose"]:
            require(all(re.search(rf"\b{target.rsplit('.', 1)[-1]}\b", source_code) for target in style["compose"]), style)

    matrix = (ROOT / catalogs["states"]).read_text(encoding="utf-8")
    layouts = (ROOT / catalogs["layout"]).read_text(encoding="utf-8")
    docs = [ROOT / value for value in catalogs.values() if value.endswith(".md")]
    mapped_names = set()
    for item in mappings["components"]:
        name = item["name"]
        require(name not in mapped_names, item)
        mapped_names.add(name)
        require((upstream / item["source"]).is_dir(), item)
        path = ROOT / item["contract"]
        doc = path.read_text(encoding="utf-8")
        require(f"[{name}](components/{path.name})" in matrix and f"[{name}](components/{path.name})" in layouts, item)
        require(all(doc.count(f"| {state} |") == 1 for state in STATES), item)
        require(item["motionPresets"] and set(item["motionPresets"]) <= cards.keys(), item)
        require(all(f"motion-semantics.md#{slug})" in doc for slug in item["motionPresets"]), item)
        require(set(item["runtimeTokens"]) <= public, item)
        require(item["composeDirectory"].startswith("ui-kit/src/main/"), item)
        docs.append(path)
    verify_links([*docs, ROOT / "contracts/phase-2.md", ROOT / "tokens/README.md", ROOT / "motion/README.md"])
    return api, effects, len(names), len(cards)


def main():
    subprocess.run([sys.executable, str(ROOT / "tools/verify_upstream.py")], check=True)
    mapping = read_json(ROOT / "upstream-map.json")
    upstream = ROOT / mapping["upstream"]["snapshot"]
    mappings = mapping["mappings"]
    public = verify_token_mappings(mappings, upstream)
    api, effects, family_count, motion_count = verify_components(mappings, mapping["catalogs"], upstream, public)
    require(api["upstream"]["commit"] == effects["commit"] == mapping["upstream"]["commit"], "Upstream commit mismatch.")
    rules = sum(len(file.get("motion", [])) for file in effects["files"].values())
    print(f"Verified {len(public)} runtime token mappings.")
    print(f"Verified {family_count} component contracts × {len(STATES)} states, with layout and API references.")
    print(f"Verified {motion_count} motion cards and {rules} indexed motion declarations or timing references.")


if __name__ == "__main__":
    try:
        main()
    except (KeyError, OSError, ValueError, subprocess.CalledProcessError) as error:
        sys.exit(str(error))
