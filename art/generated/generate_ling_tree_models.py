"""Build matching blockstates/models from the Minecraft 1.21.1 vanilla oak assets."""
import json
import zipfile
from pathlib import Path

root = Path(__file__).resolve().parents[2]
resources = root / "src/main/resources"
assets = resources / "assets/dreamingofvisitingcoraltrees"
jar = root / "build/moddev/artifacts/neoforge-21.1.267-client-extra-aka-minecraft-resources.jar"
model_names = [
    "oak_planks", "oak_slab", "oak_slab_top", "oak_stairs", "oak_stairs_inner", "oak_stairs_outer",
    "oak_fence_post", "oak_fence_side", "oak_fence_inventory", "oak_fence_gate", "oak_fence_gate_wall",
    "oak_fence_gate_open", "oak_fence_gate_wall_open", "oak_trapdoor_bottom", "oak_trapdoor_top", "oak_trapdoor_open",
    "oak_door_bottom_left", "oak_door_bottom_left_open", "oak_door_bottom_right", "oak_door_bottom_right_open",
    "oak_door_top_left", "oak_door_top_left_open", "oak_door_top_right", "oak_door_top_right_open",
]
block_names = ["oak_planks", "oak_slab", "oak_stairs", "oak_fence", "oak_fence_gate", "oak_trapdoor", "oak_door"]
texture_names = {
    "oak_planks": "ling_tree_planks",
    "oak_slab": "ling_tree_planks",
    "oak_stairs": "ling_tree_planks",
    "oak_fence": "ling_tree_planks",
    "oak_fence_gate": "ling_tree_planks",
    "oak_trapdoor": "ling_tree_planks",
    "oak_door": "ling_tree_planks",
}

def custom_model_name(name: str) -> str:
    for source, target in (("oak_fence_gate", "ling_tree_fence_gate"), ("oak_fence", "ling_tree_fence"),
                           ("oak_trapdoor", "ling_tree_trapdoor"), ("oak_door", "ling_tree_door"),
                           ("oak_stairs", "ling_tree_stairs"), ("oak_slab", "ling_tree_slab"),
                           ("oak_planks", "ling_tree_planks")):
        if name.startswith(source):
            return target + name[len(source):]
    raise ValueError(name)

def convert(obj):
    if isinstance(obj, dict):
        return {key: convert(value) for key, value in obj.items()}
    if isinstance(obj, list):
        return [convert(value) for value in obj]
    if isinstance(obj, str):
        for source, target in (("oak_fence_gate", "ling_tree_fence_gate"), ("oak_fence", "ling_tree_fence"),
                               ("oak_trapdoor", "ling_tree_trapdoor"), ("oak_door", "ling_tree_door"),
                               ("oak_stairs", "ling_tree_stairs"), ("oak_slab", "ling_tree_slab"),
                               ("oak_planks", "ling_tree_planks")):
            obj = obj.replace(source, target)
        return obj.replace("minecraft:block/", "dreamingofvisitingcoraltrees:block/") if "ling_tree_" in obj else obj
    return obj

with zipfile.ZipFile(jar) as archive:
    for name in model_names:
        source = json.loads(archive.read(f"assets/minecraft/models/block/{name}.json"))
        model = convert(source)
        (assets / "models/block").mkdir(parents=True, exist_ok=True)
        (assets / f"models/block/{custom_model_name(name)}.json").write_text(json.dumps(model, indent=2) + "\n", encoding="utf-8")

    for name in block_names:
        state = json.loads(archive.read(f"assets/minecraft/blockstates/{name}.json"))
        state = convert(state)
        (assets / "blockstates").mkdir(parents=True, exist_ok=True)
        (assets / f"blockstates/{custom_model_name(name)}.json").write_text(json.dumps(state, indent=2) , encoding="utf-8")

for block, parent in {
    "ling_tree_planks": "minecraft:block/cube_all",
    "ling_tree_slab": "dreamingofvisitingcoraltrees:block/ling_tree_slab",
    "ling_tree_stairs": "dreamingofvisitingcoraltrees:block/ling_tree_stairs",
    "ling_tree_fence": "dreamingofvisitingcoraltrees:block/ling_tree_fence_inventory",
    "ling_tree_fence_gate": "dreamingofvisitingcoraltrees:block/ling_tree_fence_gate",
    "ling_tree_trapdoor": "dreamingofvisitingcoraltrees:block/ling_tree_trapdoor_bottom",
    "ling_tree_door": "dreamingofvisitingcoraltrees:block/ling_tree_door_bottom_left",
}.items():
    if block == "ling_tree_planks":
        model = {"parent": parent, "textures": {"all": "dreamingofvisitingcoraltrees:block/ling_tree_planks"}}
    else:
        model = {"parent": parent}
    (assets / "models/item").mkdir(parents=True, exist_ok=True)
    (assets / f"models/item/{block}.json").write_text(json.dumps(model, indent=2) , encoding="utf-8")

print(f"Generated {len(model_names)} block models and {len(block_names)} blockstates using vanilla 1.21.1 templates.")
