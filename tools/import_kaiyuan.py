"""Rebuild the 1.21.1 structure tiles from the Kaiyuan model directory.
Usage: python tools/import_kaiyuan.py <Kaiyuan/model> (requires numpy, nbtlib 2).
"""
import gzip
import io
import json
import re
import sys
from pathlib import Path

import numpy as np
from nbtlib import Byte, Compound, Double, File, Float, Int, List, String

model = Path(sys.argv[1])
output = Path(__file__).resolve().parents[1] / 'src/main/resources/data/dreamingofvisitingcoraltrees/structure/kaiyuan'
output.mkdir(parents=True, exist_ok=True)
meta = json.loads((model / 'palette.json').read_text(encoding='utf-8'))
assert meta['size'] == [281, 76, 237]
grid = np.fromfile(model / 'grid.bin', dtype='<u2').reshape(76, 237, 281)
# Keep every building axis intact. Narrow only the lawn and garden strips.
skip = {*range(3), *range(4, 7), *range(84, 90), *range(188, 194), *range(273, 277), *range(278, 281)}
columns = [x for x in range(281) if x not in skip]
assert len(columns) == 256
# The street outside the precinct is replaced at generation time by a graded approach.
assert not grid[1:, 223:, :].any()
for x in skip:
    for idx in np.unique(grid[1:, :, x]):
        assert re.match(r'air|.*leaves|oak_log|white_terracotta|brick_slab', meta['palette'][idx])

grid = grid[:, :223, columns]
palette = List[Compound]()
for state in meta['palette']:
    name, _, props = state.partition('[')
    block = Compound(Name=String('minecraft:' + name))
    if props:
        block['Properties'] = Compound({k: String(v) for k, v in (p.split('=') for p in props[:-1].split(','))})
    palette.append(block)


def face(text):
    lines = [String(json.dumps(line, ensure_ascii=False)) for line in ('', text, '', '')]
    return Compound(messages=List[String](lines), color=String('black'), has_glowing_text=Byte(0))


# Coordinates include eight blocks of landscape on the north/west sides.
tiles = {}
for y, z, x in zip(*np.nonzero(grid)):
    tx, lx = divmod(int(x) + 8, 32)
    tz, lz = divmod(int(z) + 8, 32)
    block = Compound(pos=List[Int]([lx, int(y), lz]), state=Int(grid[y, z, x]))
    text = meta['signs'].get(f'{columns[x]},{y},{z}')
    if text:
        block['nbt'] = Compound(id=String('minecraft:sign'), front_text=face(text), back_text=face(''), is_waxed=Byte(1))
    tiles.setdefault((tx, tz), List[Compound]()).append(block)

# The source world's large inscription is a text display, separate from its block grid.
px, pz = columns.index(140) + 8.5, 134.04
origin = (int(px) // 32, int(pz) // 32)
position = [px % 32, 16., pz % 32]
quat = List[Float]([0, 0, 0, 1])
plaque = Compound(pos=List[Double](position), blockPos=List[Int](map(int, position)), nbt=Compound(
    id=String('minecraft:text_display'), text=String('{"text":"界法蓮桑","color":"black"}'),
    alignment=String('center'), background=Int(0), view_range=Float(3), transformation=Compound(translation=List[Float]([0, 0, 0]),
    scale=List[Float]([7.2, 6, 1]), left_rotation=quat, right_rotation=quat)))
for tile, blocks in tiles.items():
    entities = List[Compound]([plaque] if tile == origin else [])
    data = File(dict(DataVersion=Int(3955), size=List[Int]([32, 76, 32]), palette=palette, blocks=blocks, entities=entities))
    buf = io.BytesIO()
    data.write(buf)
    (output / f'{tile[0]}_{tile[1]}.nbt').write_bytes(gzip.compress(buf.getvalue(), mtime=0))
print(f'{len(tiles)} tiles, {sum(map(len, tiles.values()))} blocks')

