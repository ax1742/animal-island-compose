"""Check the one-component task catalog and its upstream dependency evidence."""

from collections import Counter, defaultdict
from pathlib import Path
import re
import subprocess
import sys

from verify_phase2 import ROOT, read_json, require, verify_links


MAIN = "io/github/animalisland/compose/"
STATES = {"planned", "implemented", "built", "accepted", "frozen"}
OPAQUE_ID = re.compile(r"[a-z][a-z0-9]*(?:-[a-z0-9]+)*")


def text_at(upstream, evidence):
    path = upstream / evidence["path"]
    lines = path.read_text(encoding="utf-8").splitlines()
    require(0 < evidence["line"] <= len(lines), evidence)
    return lines[evidence["line"] - 1]


def verify_task(task, snapshot, motion_ids, maps):
    name = task["id"]
    package = name.replace("-", "_")
    symbol = task["compose"]["symbol"]
    require(OPAQUE_ID.fullmatch(name), task)
    require(task["status"] in STATES, task)
    require(task["task"] == f"contracts/tasks/{name}.md", task)
    require((ROOT / task["contract"]).is_file(), task)
    require(task["compose"]["file"] == f"ui-kit/src/main/kotlin/{MAIN}uikit/{package}/{symbol}.kt", task)
    require(task["compose"]["previewSymbol"] == symbol + "Preview", task)
    require(task["demo"]["route"] == f"components/{name}", task)
    require(task["demo"]["screenSymbol"] == symbol + "Demo", task)
    require(task["demo"]["file"] == f"app/src/main/kotlin/{MAIN}gallery/demos/{package}/{symbol}Demo.kt", task)
    require("applicationId" not in task["demo"] and "build" not in task, task)
    if task["status"] != "planned":
        require((ROOT / task["compose"]["file"]).is_file() and (ROOT / task["demo"]["file"]).is_file(), task)
    require(task["demoAcceptance"].strip() and task["visualAcceptance"].strip(), task)
    require(task["motionPresets"] and set(task["motionPresets"]) <= motion_ids, task)

    sources = task["sources"]
    entry = sources["entry"]
    line = text_at(snapshot, entry)
    require(task["publicEntry"] in line or symbol in line, task)
    for key in ("support", "styles", "tests"):
        require(all((snapshot / file).is_file() for file in sources[key]), task)
    component = maps[task["family"]]
    require(name in component["taskIds"], task)
    require(task["tokens"]["runtime"] == component["runtimeTokens"], task)
    require(task["tokens"]["less"] == component["lessTokens"], task)
    require(task["tokens"]["localCss"] == component["localCustomProperties"], task)


def verify_public_api(snapshot, api, tasks):
    provided = defaultdict(Counter)
    for task in tasks:
        provided[task["family"]].update([task["publicEntry"], *task["aliases"]])
    expected = {
        family: {entry["name"] for entry in item["exports"] if not entry["typeOnly"]}
        for family, item in api["components"].items()
    }
    for family in expected:
        # Static aliases and nested component entries attached to the root export.
        pattern = rf"^{re.escape(family)}\.([A-Za-z]\w*)\s*=\s*[A-Za-z]\w*;"
        for path in (snapshot / "src/components" / family).glob("*.tsx"):
            for name in re.findall(pattern, path.read_text(encoding="utf-8"), re.MULTILINE):
                expected[family].add(f"{family}.{name}")
    require(provided.keys() == expected.keys(), "Component families differ from the public source index.")
    for family, public_symbols in expected.items():
        require(provided[family] == Counter(public_symbols), f"Public exports of {family} are missing or duplicated.")


def verify_dependencies(snapshot, evidence, by_id, tasks):
    direct = {
        (link["from"], link["to"], link["path"], link["line"])
        for link in evidence["links"] if link["scope"] == "component" and link["kind"] == "runtime"
    }
    shared = {
        (link["from"], link["path"], link["line"])
        for link in evidence["links"] if link["scope"] == "shared-source" and link["kind"] == "runtime"
    }
    for link in evidence["links"]:
        line = text_at(snapshot, link)
        require(link["specifier"] in line and ("import " in line or "export " in line), link)

    planned_direct, planned_shared, extra_edges = set(), set(), 0
    owners = {}
    for task in tasks:
        unique_parents = set()
        for dependency in task["prerequisites"]:
            parent = by_id[dependency["task"]]
            require(parent["order"] < task["order"] and parent["id"] not in unique_parents, task)
            unique_parents.add(parent["id"])
            location = dependency["source"]
            text_at(snapshot, location)
            if dependency["kind"] == "upstream-runtime":
                planned_direct.add((task["family"], parent["family"], location["path"], location["line"]))
            else:
                require(dependency["kind"] in {"compose-reuse", "acceptance"} and dependency.get("note"), task)
                extra_edges += 1
        for dependency in task["sharedPrerequisites"]:
            shared_id, owner = dependency["id"], dependency["owner"]
            require(by_id[owner]["order"] <= task["order"], task)
            require(owners.setdefault(shared_id, owner) == owner, task)
            location = dependency["source"]
            text_at(snapshot, location)
            planned_shared.add((task["family"], location["path"], location["line"]))
    for shared_id, owner in owners.items():
        require(any(item["id"] == shared_id for item in by_id[owner]["sharedPrerequisites"]), shared_id)
    require(planned_direct == direct, "The plan must represent every upstream cross-component runtime reference.")
    require(planned_shared == shared, "The plan must represent the upstream shared sources.")
    return len(planned_direct), extra_edges, len(owners)


def main():
    subprocess.run([sys.executable, str(ROOT / "tools/verify_phase2.py")], check=True)
    subprocess.run([sys.executable, str(ROOT / "tools/render_component_tasks.py"), "--check"], check=True)
    mapping = read_json(ROOT / "upstream-map.json")
    plan = read_json(ROOT / mapping["catalogs"]["taskPlan"])
    snapshot = ROOT / mapping["upstream"]["snapshot"]
    require(plan["upstream"] == {key: mapping["upstream"][key] for key in plan["upstream"]}, "Version mismatch.")
    require(plan["schemaVersion"] == 2 and { "version", "tag", "commit" } == plan["upstream"].keys(), "Incorrect plan schema.")
    require(plan["galleryBuild"] == {
        "gradleTask": ":app:assembleDebug",
        "applicationId": "io.github.animalisland.compose.gallery",
        "apk": "app/build/outputs/apk/debug/app-debug.apk",
        "archive": "verification/gallery/<revision>/animal-island-demo.apk",
    }, "Incorrect gallery build metadata.")
    evidence = read_json(ROOT / plan["dependencyEvidence"])
    require(evidence["upstream"]["commit"] == plan["upstream"]["commit"], "Dependency evidence version mismatch.")
    tasks = plan["tasks"]
    by_id = {task["id"]: task for task in tasks}
    require(len(by_id) == len(tasks), "Task IDs must be unique.")
    keys = (
        [task["demo"]["route"] for task in tasks],
        [task["demo"]["file"] for task in tasks],
        [task["compose"]["file"] for task in tasks],
    )
    require(all(len(set(values)) == len(tasks) for values in keys), "Duplicate route or source path.")
    require([task["order"] for task in tasks] == list(range(1, len(tasks) + 1)), "Invalid canonical order.")
    category_order = {name: index for index, name in enumerate(plan["categories"])}
    observed = [category_order[task["category"]] for task in tasks]
    require(observed == sorted(observed), "Order differs from the category sequence.")
    require(sum(bool(task["sample"]) for task in tasks) == 5, "The plan must list five representative components.")

    motion_ids = {entry["id"] for entry in mapping["mappings"]["motionPresets"]}
    families = {entry["name"]: entry for entry in mapping["mappings"]["components"]}
    for task in tasks:
        verify_task(task, snapshot, motion_ids, families)
    for name, entry in families.items():
        require(entry["taskIds"] == [task["id"] for task in tasks if task["family"] == name], entry)
    api = read_json(ROOT / mapping["catalogs"]["api"])
    verify_public_api(snapshot, api, tasks)
    direct, extra, shared = verify_dependencies(snapshot, evidence, by_id, tasks)
    verify_links([ROOT / item["task"] for item in tasks] + [
        ROOT / plan["acceptanceProtocol"], ROOT / mapping["catalogs"]["taskIndex"],
        ROOT / mapping["catalogs"]["dependencyPlan"], ROOT / "contracts/phase-3.md",
        ROOT / "contracts/components/FormProvider.md",
    ])
    print(f"Verified {len(tasks)} unique tasks, gallery routes and source paths.")
    print(f"Verified {len(families)} public families, nested entries and aliases, and five sample tasks.")
    print(f"Verified topological order for {direct} upstream runtime edges, {extra} planned edges and {shared} shared capabilities.")


if __name__ == "__main__":
    try:
        main()
    except (KeyError, OSError, ValueError, subprocess.CalledProcessError) as error:
        sys.exit(str(error))
