"""Bake the fixed dream courtyards and humanoid UVs from art/generated/sects. Python 3 + Pillow + nbtlib."""
import argparse
import json
from pathlib import Path

import nbtlib as nbt
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
MOD = "dreamingofvisitingcoraltrees"
DATA = ROOT / "src/main/resources/data" / MOD
ASSETS = ROOT / "src/main/resources/assets" / MOD
# wall, beams, roof, paving, outline
STYLES = {
    "taixu": ("calcite", "stripped_spruce_log", "deepslate_tiles", "smooth_stone", "polished_andesite"),
    "danxia": ("terracotta", "stripped_mangrove_log", "mud_bricks", "bricks", "cut_red_sandstone"),
    "xuanwu": ("stone_bricks", "polished_tuff", "dark_prismarine", "andesite", "tuff_bricks"),
    "tianyan": ("smooth_sandstone", "cut_copper", "oxidized_cut_copper", "smooth_quartz", "dark_prismarine"),
    "youxu": ("cracked_deepslate_bricks", "polished_basalt", "deepslate_tiles", "tuff", "mossy_stone_bricks"),
}
# Pixel centers of the three front elevations, normalized to a 300x300 proof.
FIGURES = {
    "taixu": [(67, 177), (149, 177), (235, 185)],
    "danxia": [(61, 176), (150, 175), (240, 176)],
    "xuanwu": [(66, 177), (153, 176), (236, 179)],
    "tianyan": [(69, 175), (149, 178), (234, 175)],
    "youxu": [(70, 178), (150, 179), (234, 184)],
}
OFFICES = ["master", "elder", "keeper", "alchemist", "disciple"]


class Court:
    def __init__(self, school):
        self.id = school
        self.wall, self.beam, self.roof, self.pave, self.trim = STYLES[school]
        self.blocks = {}
        self.signs = {}

    def put(self, x, y, z, block, **states):
        assert -24 <= x <= 24 and -20 <= z <= 32 and 0 <= y <= 24, (x, y, z)
        self.blocks[(x, y, z)] = (block, tuple(sorted(states.items())))

    def fill(self, x1, y1, z1, x2, y2, z2, block, **states):
        for x in range(x1, x2 + 1):
            for y in range(y1, y2 + 1):
                for z in range(z1, z2 + 1):
                    self.put(x, y, z, block, **states)

    def sign(self, x, z, office):
        self.put(x, 1, z, "spruce_sign", rotation="0")
        messages = [json.dumps(line) for line in ["", {"translate": "sect.hall." + office}, "", ""]]
        self.signs[x, 1, z] = nbt.Compound(id=nbt.String("minecraft:sign"), front_text=nbt.Compound(
            messages=nbt.List[nbt.String](messages), color=nbt.String("black"), has_glowing_text=nbt.Byte(0)))

    def pitched(self, cx, cz, w, d, eave):
        for z in range(-d - 1, d + 2):
            rise = d + 1 - abs(z)
            stairs = {"deepslate_tiles": "deepslate_tile_stairs", "mud_bricks": "mud_brick_stairs",
                      "dark_prismarine": "dark_prismarine_stairs", "oxidized_cut_copper": "oxidized_cut_copper_stairs"}
            if z:
                self.fill(cx-w-1, eave+rise, cz+z, cx+w+1, eave+rise, cz+z, stairs[self.roof],
                          facing="north" if z > 0 else "south")
            else:
                self.fill(cx-w-1, eave+rise, cz+z, cx+w+1, eave+rise, cz+z, self.roof)
            if rise > 0:
                for gable in (-w, w):
                    self.fill(cx+gable, eave, cz+z, cx+gable, eave+rise-1, cz+z, self.wall)
                    self.put(cx+gable, eave+rise-1, cz+z, self.beam)
            if abs(z) == d + 1:
                for end in [-w - 1, w + 1]:
                    self.put(cx + end, eave + 1, cz + z, self.roof)
        self.fill(cx - w - 1, eave + d + 2, cz, cx + w + 1, eave + d + 2, cz, self.trim)

    def hall(self, cx, cz, w, d, office):
        self.fill(cx - w, 0, cz - d, cx + w, 0, cz + d, "spruce_planks")
        height = 5 if office == "master" else 4
        for x in range(-w, w + 1):
            for z in range(-d, d + 1):
                if abs(x) != w and abs(z) != d:
                    continue
                if z == d and abs(x) <= 1:
                    continue
                column = abs(x) == w and abs(z) == d or abs(x) == 2 and abs(z) == d
                for y in range(1, height + 1):
                    material = self.beam if column or y == height else self.wall
                    if not column and 2 <= y < height and (x + z) % 4 != 0:
                        material = "spruce_fence" if self.id not in ("xuanwu", "youxu") else "iron_bars"
                    self.put(cx + x, y, cz + z, material)
        self.fill(cx - w, height, cz + d, cx + w, height, cz + d, self.beam)
        self.put(cx - 2, 1, cz + d + 1, "soul_lantern" if self.id == "youxu" else "lantern")
        self.sign(cx + 2, cz + d + 1, office)
        if self.id == "xuanwu" and office != "master":
            self.fill(cx-w-1, height+1, cz-d-1, cx+w+1, height+1, cz+d+1, self.roof)
            for x in range(cx-w, cx+w+1, 2):
                for z in (cz-d-1, cz+d+1):
                    self.put(x, height+2, z, self.trim)
        elif self.id == "youxu" and office != "master":
            for z in range(-d, d+1):
                for x in range(-w, w+1):
                    if x + z < w - 2:
                        self.put(cx+x, height+1, cz+z, self.roof)
            self.put(cx-w, height+2, cz-d, self.trim)
        else:
            self.pitched(cx, cz, w, d, height + 1)
        for offset in (-w + 1, w - 1):
            self.put(cx + offset, 1, cz - d + 1, "lantern")
        if office == "elder":
            self.fill(cx - w + 1, 1, cz - d + 1, cx + w - 1, 2, cz - d + 1, "bookshelf")
            self.put(cx - 2, 1, cz, "lectern", facing="south")
        if office == "keeper":
            for offset in (-3, 3):
                self.put(cx + offset, 1, cz - 2, "barrel", facing="south")
            self.put(cx, 1, cz - 2, "ender_chest", facing="south")
        if office == "alchemist":
            self.put(cx - 3, 1, cz, "water_cauldron", level="3")
            self.put(cx + 2, 1, cz - 2, "bricks")
            self.put(cx + 2, 2, cz - 2, "brewing_stand")
            self.put(cx - 1, 1, cz - 2, "smoker", facing="south")
        if office == "master":
            self.fill(cx - 3, 1, cz - 2, cx + 3, 1, cz - 2, self.trim)
            self.put(cx, 2, cz - 2, "chiseled_stone_bricks")
            self.put(cx, 3, cz - 2, "lantern")

    def yard(self):
        self.fill(7, 0, 3, 20, 0, 14, self.trim)
        self.fill(8, 0, 4, 19, 0, 13, "sandstone")
        for x in (9, 13, 17):
            self.put(x, 1, 4, self.beam)
            self.put(x, 2, 4, "target")
        self.sign(18, 15, "disciple")
        for x in (7, 20):
            self.put(x, 1, 13, self.beam)
            self.put(x, 2, 13, "lantern")

    def bridge(self):
        self.fill(-2, 0, 15, 2, 0, 32, "spruce_planks")
        for x in (-3, 3):
            for z in (16, 30):
                self.fill(x, 0, z, x, 5, z, self.trim)
                self.put(x, 6, z, "lantern")
            for z in range(17, 30):
                h = 2 + abs(z - 23) // 3
                self.put(x, h, z, "chain", axis="z")
                self.put(x, 1, z, "spruce_fence", north="true", south="true")
                if z % 3 == 0:
                    self.fill(x, 2, z, x, h, z, "chain")

    def landmark(self):
        if self.id == "taixu":
            self.bridge()
        elif self.id == "danxia":
            for x in (-19, -12):
                self.fill(x, 1, 4, x+2, 5, 6, "bricks")
                self.fill(x, 6, 4, x+1, 8, 5, "bricks")
                self.put(x, 9, 4, "campfire")
            for x in (-8, 6):
                for z in range(18, 24):
                    self.put(x, 0, z, "moss_block")
                    self.put(x, 1, z, "poppy" if z % 2 else "cornflower")
            self.fill(-5, 4, 16, 5, 4, 18, "mud_bricks")
            for x in (-4, 4):
                self.fill(x, 1, 17, x, 3, 17, self.beam)
        elif self.id == "xuanwu":
            # Buttressed dam and walkable stepped approach on its west wing.
            self.fill(-22, 1, 17, -4, 4, 20, "stone_bricks")
            self.fill(4, 1, 17, 22, 4, 20, "stone_bricks")
            for x in (-21, -15, -9, 8, 14, 20):
                for tier in range(3):
                    self.fill(x, 1, 21+tier, x+1, 3-tier, 21+tier, self.trim)
            for step in range(4):
                self.fill(-7, step+1, 24-step, -5, step+1, 24-step, "stone_brick_stairs", facing="north")
            self.fill(-22, 5, 17, -4, 5, 17, "stone_brick_wall")
            self.fill(4, 5, 17, 22, 5, 17, "stone_brick_wall")
        elif self.id == "tianyan":
            # The survey deck overlooks the entrance. Its ladder opens through the deck.
            for x in (6, 12):
                for z in (20, 26):
                    self.fill(x, 1, z, x, 13, z, self.beam)
            self.fill(5, 9, 19, 13, 9, 27, self.trim)
            self.put(6, 9, 21, "air")
            for y in range(1, 11):
                self.put(6, y, 21, "ladder", facing="south")
            self.pitched(9, 23, 4, 3, 14)
            self.fill(9, 19, 23, 9, 21, 23, "lightning_rod")
            for x in range(7, 12):
                self.put(x, 10, 26, "cut_copper_slab")
        elif self.id == "youxu":
            for x, z, height in [(-9, 19, 6), (9, 22, 8), (-16, 26, 4)]:
                for side in (-3, 3):
                    self.fill(x+side, 0, z, x+side, height-2, z+1, self.trim)
                    inner = -1 if side < 0 else 1
                    self.fill(x+min(inner, side), height-1, z, x+max(inner, side), height-1, z+1, self.trim)
                self.fill(x-2, height, z, x+2, height, z+1, self.trim)
                self.put(x, height-1, z, "chain")
                self.put(x, height-2, z, "soul_lantern", hanging="true")

    def build(self):
        # Explicit air keeps the courtyards and their entrances clear of the previous decoration stage.
        self.fill(-23, 1, -19, 23, 17, 17, "air")
        self.fill(-4, 1, 18, 4, 7, 32, "air")
        self.fill(-23, 0, -19, 23, 0, 17, self.pave)
        self.fill(-2, 0, -8, 2, 0, 32, self.trim)
        for x in (-7, 7):
            for z in (-5, 1, 12):
                self.put(x, 1, z, self.trim)
                self.put(x, 2, z, "soul_lantern" if self.id == "youxu" else "lantern")
        for z in (-2, 14):
            self.fill(-19, 0, z, 19, 0, z + 1, self.trim)
        for x in (-23, 23):
            self.fill(x, 1, -18, x, 1, 17, self.trim)
        self.hall(0, -13, 6, 4, "master")
        self.hall(-15, -8, 5, 4, "elder")
        self.hall(15, -8, 5, 4, "keeper")
        self.hall(-15, 9, 5, 3, "alchemist")
        self.yard()
        self.landmark()

    def save(self):
        self.build()
        palette = {}
        entries = []
        for (x, y, z), state in self.blocks.items():
            index = palette.setdefault(state, len(palette))
            entry = nbt.Compound(pos=nbt.List[nbt.Int]([x + 24, y, z + 20]), state=nbt.Int(index))
            if (x, y, z) in self.signs:
                entry["nbt"] = self.signs[x, y, z]
            entries.append(entry)
        states = []
        for block, props in palette:
            state = nbt.Compound(Name=nbt.String("minecraft:" + block))
            if props:
                state["Properties"] = nbt.Compound({key: nbt.String(value) for key, value in props})
            states.append(state)
        path = DATA / "structure/sects" / (self.id + ".nbt")
        path.parent.mkdir(parents=True, exist_ok=True)
        nbt.File(dict(DataVersion=nbt.Int(3955), size=nbt.List[nbt.Int]([49, 25, 53]),
                      palette=nbt.List[nbt.Compound](states), blocks=nbt.List[nbt.Compound](entries),
                      entities=nbt.List[nbt.Compound]()), gzipped=True).save(path)


def skin(school, office):
    source = Image.open(ROOT / "art/generated/sects" / (school + ".png")).convert("RGB")
    figure = FIGURES[school][0 if office == "master" else 1 if office == "elder" else 2]
    cx, cy = figure
    def crop(x1, y1, x2, y2, w, h):
        scale = source.width / 300
        box = [round(v * scale) for v in (cx+x1, cy+y1, cx+x2, cy+y2)]
        return source.crop(box).resize((w, h), Image.Resampling.BOX)
    cloth = crop(-9, 24, -4, 31, 1, 1).getpixel((0, 0))
    hair = crop(-5, -12, 4, -8, 1, 1).getpixel((0, 0))
    img = Image.new("RGB", (64, 64), cloth)
    draw = ImageDraw.Draw(img)
    draw.rectangle((0, 0, 31, 15), fill=hair)
    img.paste(crop(-10, -10, 10, 12, 8, 8), (8, 8))
    # Preserve eyes and mouth at the eight-pixel face resolution.
    eye = (56, 47, 43)
    for x in (9, 13):
        draw.point((x, 13), fill=(207, 192, 166))
        draw.point((x+1, 13), fill=eye)
    draw.point((12, 14), fill=(172, 130, 104))
    draw.point((11, 15), fill=(136, 100, 83))
    img.paste(crop(-10, 13, 10, 54, 8, 12), (20, 20))
    img.paste(crop(-17, 15, -11, 45, 4, 12), (44, 20))
    img.paste(crop(-9, 57, -3, 94, 4, 12), (4, 20))
    img.paste(crop(-10, 48, 10, 78, 28, 16), (0, 34))
    draw.rectangle((32, 34, 47, 42), fill=hair)
    draw.rectangle((48, 36, 59, 44), fill=hair)
    leather = (96, 64, 38) if office != "alchemist" else (128, 98, 62)
    draw.rectangle((32, 48, 63, 63), fill=leather)
    draw.line((32, 52, 63, 52), fill=(185, 153, 97))
    if office in ("keeper", "alchemist"):
        draw.rectangle((20, 27, 27, 30), fill=leather)
    # The vanilla hat is a second, larger head cube; leave its UV faces transparent.
    img = img.convert("RGBA")
    img.paste((0, 0, 0, 0), (32, 0, 64, 16))
    sleeve = crop(-17, 15, -11, 45, 4, 12)
    for offset in (40, 48, 52):
        img.paste(sleeve, (offset, 20))
    for offset in (16, 28):
        img.paste(crop(-9, 15, -3, 53, 4, 12), (offset, 20))
    img.paste(crop(-10, 16, -2, 54, 8, 12), (32, 20))
    for offset in (0, 8, 12):
        img.paste(crop(-9, 57, -3, 94, 4, 12), (offset, 20))
    for offset in (0, 16, 24):
        img.paste(crop(-8, -11, 7, -4, 8, 8), (offset, 8))
    path = ASSETS / "textures/entity/sects" / school / (office + ".png")
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path)


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("schools", nargs="*")
    for school in parser.parse_args().schools or STYLES:
        Court(school).save()
        for office in OFFICES:
            skin(school, office)
