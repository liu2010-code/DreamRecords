from pathlib import Path
from PIL import Image

root = Path(__file__).resolve().parents[2]
asset_textures = root / "src/main/resources/assets/dreamingofvisitingcoraltrees/textures"
asset_textures.joinpath("block").mkdir(parents=True, exist_ok=True)
asset_textures.joinpath("item").mkdir(parents=True, exist_ok=True)

# Reduce the generated, seamless pixel texture to a crisp Minecraft-sized tile.
planks = Image.open(root / "art/generated/ling_tree_planks_source_v2.png").convert("RGB")
planks.resize((32, 32), Image.Resampling.NEAREST).save(asset_textures / "block/ling_tree_planks.png")
# Door and trapdoor models use dedicated atlas keys; reuse the same gold-lit wood tile.
for alias in ("ling_tree_trapdoor", "ling_tree_door_top", "ling_tree_door_bottom"):
    Image.open(asset_textures / "block/ling_tree_planks.png").save(asset_textures / f"block/{alias}.png")

# Extract the six aligned sprites from the generated transparent contact sheet.
sheet = Image.open(root / "art/generated/ling_tree_tool_sheet.png").convert("RGBA")
names = ["ling_tree_pickaxe", "ling_tree_axe", "ling_tree_shovel", "ling_tree_hoe", "ling_tree_sword", "ling_tree_stick"]
cells = [(0, 0, 341, 512), (341, 0, 682, 512), (682, 0, 1024, 512),
         (0, 512, 341, 1024), (341, 512, 682, 1024), (682, 512, 1024, 1024)]
for name, cell in zip(names, cells):
    image = sheet.crop(cell)
    mask = image.getchannel("A").point(lambda alpha: 255 if alpha >= 128 else 0)
    bounds = mask.getbbox()
    sprite = image.crop(bounds)
    sprite.putalpha(sprite.getchannel("A").point(lambda alpha: 255 if alpha >= 128 else 0))
    scale = min(28 / sprite.width, 28 / sprite.height)
    size = (max(1, round(sprite.width * scale)), max(1, round(sprite.height * scale)))
    sprite = sprite.resize(size, Image.Resampling.NEAREST)
    canvas = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    canvas.alpha_composite(sprite, ((32 - sprite.width) // 2, (32 - sprite.height) // 2))
    canvas.save(asset_textures / f"item/{name}.png")
    print(f"Installed {name}: source bounds={bounds}, output={size}")
