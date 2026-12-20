"""Bake six expedition templates and sprites from the GPT environment and item sheets (Python 3, nbtlib, Pillow)."""
import gzip
import io
from pathlib import Path

import nbtlib as nbt
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
MOD = "dreamingofvisitingcoraltrees"
DATA = ROOT / "src/main/resources/data" / MOD
ASSETS = ROOT / "src/main/resources/assets" / MOD
# Regional floor, cornice, column, lamp, medicinal plant.
PALETTES = {
    "cloud": ("stone_bricks", "spruce_planks", "stripped_spruce_log", "lantern", "mist_bell"),
    "grove": ("mossy_stone_bricks", "bamboo_mosaic", "stripped_bamboo_block", "lantern", "seven_leaf"),
    "snow": ("polished_andesite", "packed_ice", "blue_ice", "soul_lantern", "frost_lichen"),
    "ruins": ("cracked_stone_bricks", "stone_bricks", "mossy_stone_bricks", "soul_lantern", "pale_shelf"),
    "sky": ("quartz_bricks", "cut_copper", "quartz_pillar", "lantern", "star_sedge"),
    "abyss": ("polished_blackstone_bricks", "chiseled_polished_blackstone", "crying_obsidian", "soul_lantern", "tide_bloom"),
}


def template(site, palette):
    paving, trim, post, lamp, herb = palette
    blocks = {}
    entities = {}

    def put(x, y, z, block, **states):
        assert -12 <= x <= 12 and -4 <= y <= 15 and -12 <= z <= 12
        blocks[x, y, z] = (block if ":" in block else "minecraft:" + block, tuple(sorted(states.items())))

    def fill(x1, y1, z1, x2, y2, z2, block, **states):
        for y in range(y1, y2 + 1):
            for z in range(z1, z2 + 1):
                for x in range(x1, x2 + 1):
                    put(x, y, z, block, **states)

    # A level gate approach from the south and a walkable ring around the encounter.
    fill(-11, 1, -11, 11, 12, 11, "air")
    for x in range(-11, 12):
        for z in range(-11, 12):
            radius = max(abs(x), abs(z))
            if radius < 10 or abs(x) <= 2 and z > 0:
                edge = trim if radius == 9 else paving
                if site == "snow" and radius in (6, 7) and abs(x) > 2:
                    edge = "packed_ice"
                if site == "ruins" and (x*x + 7*z) % 8 < 2:
                    edge = "mossy_stone_bricks"
                if site == "abyss" and 23 <= x*x + z*z <= 30:
                    edge = "polished_basalt"
                put(x, 0, z, edge)
            if radius == 9 and (abs(x) == 9 and abs(z) % 4 == 0 or abs(z) == 9 and abs(x) in (4, 8)):
                put(x, 1, z, paving)
                put(x, 2, z, lamp)
    # A dry 5x5 side room reached by a trapdoor behind the eastern planting bed.
    fill(4, -4, -8, 8, -1, -4, paving)
    fill(5, -3, -7, 7, -1, -5, "air")
    put(7, 0, -5, "spruce_trapdoor", facing="east", half="top")
    for y in range(-3, 0):
        put(7, y, -5, "ladder", facing="west")
    put(6, -1, -7, lamp, hanging="true")
    put(6, -3, -6, paving)
    put(6, -2, -6, "barrel", facing="up")
    entities[6, -2, -6] = nbt.Compound(id=nbt.String("minecraft:barrel"),
                                         LootTable=nbt.String(f"{MOD}:chests/expeditions/{site}"))
    for x, z in [(-8, 6), (-6, 7), (7, 6), (5, -7), (-8, -4)]:
        put(x, 0, z, "moss_block" if site in ("grove", "cloud") else paving)
        put(x, 1, z, f"{MOD}:{herb}", ripe="true")
    put(0, 1, 0, "lodestone")
    if site in ("cloud", "grove"):
        # Raised rear hall; the open central court keeps the combat sightlines clear.
        fill(-5, 1, -10, 5, 1, -5, trim)
        fill(-2, 1, -4, 2, 1, -4, "spruce_stairs", facing="north")
        for x in (-4, 4):
            for z in (-9, -5):
                fill(x, 2, z, x, 5, z, post)
            fill(x, 5, -10, x, 5, -4, trim)
        for z in (-9, -5):
            fill(-4, 5, z, 4, 5, z, post)
        roof = "dark_oak" if site == "cloud" else "bamboo_mosaic"
        for z in range(-11, -2):
            height = 6 + 4 - abs(z + 7)
            if z == -7:
                fill(-6, height, z, 6, height, z, roof + "_slab")
            else:
                fill(-6, height, z, 6, height, z, roof + "_stairs", facing="north" if z > -7 else "south")
            for end in (-6, 6):
                if z in (-11, -3):
                    put(end, height + 1, z, roof + "_slab")
        for x in (-3, 3):
            put(x, 4, -5, lamp, hanging="true")
        put(0, 2, -9, "lectern" if site == "cloud" else "brewing_stand")
        for x in (-3, 3):
            put(x, 2, -8, "spruce_stairs", facing="west" if x > 0 else "east")
        if site == "grove":
            fill(-4, 2, -9, 4, 3, -9, "bamboo_planks")
            for x in (-2, 0, 2):
                put(x, 3, -9, "bamboo_fence")
            put(0, 2, -8, "brewing_stand")
        if site == "grove":
            for x in range(-8, -4):
                for z in range(-1, 4):
                    put(x, 0, z, "water")
                    put(x, -1, z, "clay")
            fill(-9, 1, 1, -4, 1, 2, "bamboo_slab")
    elif site == "snow":
        for z in (-7, 6):
            for side in (-1, 1):
                for offset, (low, high) in enumerate([(1, 6), (4, 8), (7, 9), (8, 10), (9, 10), (9, 11)]):
                    x = side * (5 - offset)
                    fill(x, low, z, x, high, z + 1, post if offset % 2 else trim)
                put(side * 3, 6, z, "packed_ice")
                put(side * 5, 7, z, "snow_block")
                for x, height in [(7, 4), (6, 2)]:
                    fill(side*x, 1, z, side*x, height, z, "packed_ice")
                    put(side*x, height+1, z, "blue_ice")
    elif site == "ruins":
        for z in (-9, -5):
            for x, height in [(-6, 6), (-3, 4), (3, 4), (6, 5)]:
                fill(x, 1, z, x, height, z, post)
            fill(-6, 5, z, -3, 5, z, trim)
            fill(-3, 6, z, 3 if z == -9 else 0, 6, z, "cracked_stone_bricks")
            fill(3, 5, z, 6, 5, z, trim)
        for x in (-6, 6):
            fill(x, 1, -9, x, 3, -5, post)
        put(0, 1, -9, "chiseled_deepslate")
        for x, z, height in [(-8, -2, 4), (8, 1, 3), (-5, 5, 2)]:
            fill(x, 1, z, x, height, z, "mossy_stone_bricks")
            put(x, height+1, z, "stone_brick_slab")
            put(x+1, 1, z, "cracked_stone_bricks")
    elif site == "sky":
        for x in (-7, 7):
            for z in (-6, 4):
                fill(x, 1, z, x, 6, z, post)
                put(x, 7, z, trim)
                put(x, 8, z, "end_rod")
        fill(-1, 1, -7, 1, 2, -5, "smooth_quartz")
        fill(0, 3, -6, 0, 6, -6, trim)
        for x in range(-5, 6):
            for y in range(-5, 6):
                if 19 <= x*x + y*y <= 29:
                    put(x, 8 + y, -6, "waxed_cut_copper")
                if 19 <= x*x + 4*y*y <= 29:
                    put(x, 8, -6 + y, "gold_block" if x == 0 else "waxed_cut_copper")
        put(0, 8, -6, "ochre_froglight")
    else:
        for x, z in [(-6, -5), (6, -5), (-8, 0), (8, 0), (-6, 5), (6, 5)]:
            fill(x-1, 1, z-1, x+1, 1, z+1, trim)
            fill(x, 2, z, x, 3, z, post)
            put(x, 4, z, "amethyst_cluster")
        fill(-3, 1, -9, 3, 2, -7, trim)
        for x in (-3, 3):
            fill(x, 3, -9, x, 6, -9, post)
            put(x, 7, -9, lamp)
        fill(-2, 3, -9, 2, 3, -9, "polished_blackstone_stairs", facing="north")

    # Leave the marked spawn point and its headroom clear in every design.
    fill(-1, 1, -4, 1, 3, -2, "air")
    palette_ids = {}
    entries = []
    for pos, material in sorted(blocks.items()):
        index = palette_ids.setdefault(material, len(palette_ids))
        x, y, z = pos
        entry = nbt.Compound(pos=nbt.List[nbt.Int]([x+12, y+4, z+12]), state=nbt.Int(index))
        if pos in entities:
            entry["nbt"] = entities[pos]
        entries.append(entry)
    states = []
    for name, props in palette_ids:
        state = nbt.Compound(Name=nbt.String(name))
        if props:
            state["Properties"] = nbt.Compound({k: nbt.String(v) for k, v in props})
        states.append(state)
    doc = nbt.File({"DataVersion": nbt.Int(3955), "size": nbt.List[nbt.Int]([25, 20, 25]),
                    "palette": nbt.List[nbt.Compound](states), "blocks": nbt.List[nbt.Compound](entries),
                    "entities": nbt.List[nbt.Compound]()})
    target = DATA / f"structure/expeditions/{site}.nbt"
    target.parent.mkdir(parents=True, exist_ok=True)
    buffer = io.BytesIO()
    doc.write(buffer)
    target.write_bytes(gzip.compress(buffer.getvalue(), mtime=0))


def sprites():
    sheet = Image.open(ROOT / "art/generated/six_exploration_items.png").convert("RGBA")
    names = [p[-1] for p in PALETTES.values()] + ["six_seal_ring", "armillary_sphere"]
    folder = ASSETS / "textures/item/expeditions"
    folder.mkdir(parents=True, exist_ok=True)
    for i, name in enumerate(names):
        x, y = i % 4, i // 4
        cell = sheet.crop((x*sheet.width//4, y*sheet.height//2, (x+1)*sheet.width//4, (y+1)*sheet.height//2))
        # The sheet uses a flat magenta key, including the hole through the storage ring.
        cell.putdata([(r, g, b, 0 if r > 165 and b > 160 and g < 95 and abs(r-b) < 80 else 255)
                      for r, g, b, _ in cell.getdata()])
        cell = cell.crop(cell.getbbox())
        cell.thumbnail((30, 30), Image.Resampling.NEAREST)
        icon = Image.new("RGBA", (32, 32))
        icon.alpha_composite(cell, ((32-cell.width)//2, 31-cell.height))
        icon.save(folder / f"{name}.png")
        if i < 6:
            sprout = cell.resize((max(3, cell.width//2), max(3, cell.height//2)), Image.Resampling.NEAREST)
            small = Image.new("RGBA", (32, 32))
            small.alpha_composite(sprout, ((32-sprout.width)//2, 31-sprout.height))
            small.save(folder / f"{name}_young.png")


if __name__ == "__main__":
    for site, palette in PALETTES.items():
        template(site, palette)
    sprites()

