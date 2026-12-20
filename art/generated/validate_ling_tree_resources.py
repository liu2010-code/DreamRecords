import json
from pathlib import Path

root = Path(__file__).resolve().parents[2]
resources = root / "src/main/resources"
assets = resources / "assets/dreamingofvisitingcoraltrees"
json_files = list(resources.rglob("*.json"))
for path in json_files:
    json.loads(path.read_text(encoding="utf-8"))

missing = []
for path in (assets / "models").rglob("*.json"):
    model = json.loads(path.read_text(encoding="utf-8"))
    parent = model.get("parent", "")
    if parent.startswith("dreamingofvisitingcoraltrees:block/"):
        name = parent.split("/", 1)[1]
        if not (assets / f"models/block/{name}.json").exists():
            missing.append((path.relative_to(root), parent))
    for ref in model.get("textures", {}).values():
        if ref.startswith("dreamingofvisitingcoraltrees:"):
            name = ref.split(":", 1)[1]
            if not (assets / f"textures/{name}.png").exists():
                missing.append((path.relative_to(root), ref))

for path in (assets / "blockstates").rglob("*.json"):
    state = json.loads(path.read_text(encoding="utf-8"))
    def find_models(value):
        if isinstance(value, dict):
            if "model" in value and isinstance(value["model"], str):
                yield value["model"]
            for child in value.values():
                yield from find_models(child)
        elif isinstance(value, list):
            for child in value:
                yield from find_models(child)
    for model_name in find_models(state):
        if model_name.startswith("dreamingofvisitingcoraltrees:block/"):
            name = model_name.split("/", 1)[1]
            if not (assets / f"models/block/{name}.json").exists():
                missing.append((path.relative_to(root), model_name))

print(f"Parsed {len(json_files)} JSON files; missing model/texture references: {len(missing)}")
for entry in missing:
    print("MISSING", *entry)
if missing:
    raise SystemExit(1)
