"""Bake the seven two-panel references into item reliefs, icons and spell sprites."""
from pathlib import Path
import json
import math

import numpy as np
from PIL import Image

SOURCE = Path(__file__).resolve().parent
NS = "dreamingofvisitingcoraltrees"
ASSETS = SOURCE.parents[2] / "src/main/resources/assets" / NS
# Center depth, measured in model units, follows the shape of each reference.
DEPTH = {"tide_needle": 1.5, "tortoise_mirror": 2.5, "lotus_lamp": 6,
         "tide_bell": 7, "storm_fan": 1.5, "sun_dial": 5, "crane_crown": 3}


def cut(panel, size):
    rgb = np.array(panel.convert("RGB")).astype(int)
    r, g, b = rgb.transpose(2, 0, 1)
    keyed = (r > 140) & (b > 130) & (np.minimum(r, b) - g > 75)
    panel = panel.convert("RGBA")
    panel.putalpha(Image.fromarray((~keyed * 255).astype("uint8")))
    panel = panel.crop(panel.getbbox())
    panel.thumbnail((size - 2, size - 2), Image.Resampling.BOX)
    alpha = panel.getchannel("A").point(lambda a: 255 if a >= 118 else 0)
    panel.putalpha(alpha)
    canvas = Image.new("RGBA", (size, size))
    canvas.paste(panel, ((size - panel.width) // 2, (size - panel.height) // 2))
    return canvas


def bake_model(icon, depth, key):
    # Trace each scanline and round it toward the edges. Merge equal-depth
    # rectangles vertically so the mesh keeps the stepped outline of the sprite.
    mask = np.array(icon.getchannel("A")) > 0
    rectangles = []
    previous = {}
    for y, row in enumerate(mask):
        current = {}
        if row.any():
            lo, hi = np.where(row)[0][[0, -1]]
            widths = []
            for x, filled in enumerate(row):
                radial = (2 * x - lo - hi) / max(1, hi - lo + 1)
                widths.append(round(depth * math.sqrt(max(0, 1 - radial**2))) / 2 + .25 if filled else 0)
            x = 0
            while x < len(row):
                z = widths[x]
                start = x
                while x < len(row) and widths[x] == z:
                    x += 1
                if z:
                    span = (start, x, z)
                    rect = previous.get(span)
                    if rect is None:
                        rect = [start, x, y, y + 1, z]
                        rectangles.append(rect)
                    rect[3] = y + 1
                    current[span] = rect
        previous = current
    elements = []
    for a, b, c, d, z in rectangles:
        u, v, s, t = a / 2, c / 2, b / 2, d / 2
        faces = {"south": [u, v, s, t], "north": [s, v, u, t],
                 "west": [u, v, u + .5, t], "east": [s - .5, v, s, t],
                 "up": [u, v, s, v + .5], "down": [u, t - .5, s, t]}
        elements.append({"from": [u, 16 - t, 8 - z], "to": [s, 16 - v, 8 + z],
                         "faces": {k: {"uv": uv, "texture": "#body"} for k, uv in faces.items()}})
    return {"parent": "minecraft:block/block", "gui_light": "front",
            "textures": {"body": NS + ":item/relic/" + key, "particle": "#body"},
            "display": {"gui": {"rotation": [0, 0, 0], "translation": [0, 0, 0], "scale": [1, 1, 1]},
                        "firstperson_righthand": {"rotation": [0, -15, 0], "translation": [1, 3, 1], "scale": [.74]*3},
                        "thirdperson_righthand": {"rotation": [0, 12, 0], "translation": [0, 3, 1], "scale": [.68]*3}},
            "elements": elements}


for key, depth in DEPTH.items():
    sheet = Image.open(SOURCE / (key + ".png"))
    w, h = sheet.size
    icon = cut(sheet.crop((0, 0, w // 2, h)), 32)
    spark = cut(sheet.crop((w // 2, 0, w, h)), 32)
    for folder, img in [("textures/item/relic", icon), ("textures/particle/relic", spark)]:
        dest = ASSETS / folder
        dest.mkdir(exist_ok=True, parents=True)
        img.save(dest / (key + ".png"))
    dest = ASSETS / "models/item/relic"
    dest.mkdir(exist_ok=True, parents=True)
    (dest / (key + ".json")).write_text(json.dumps(bake_model(icon, depth, key), separators=(",", ":")), encoding="utf8")
