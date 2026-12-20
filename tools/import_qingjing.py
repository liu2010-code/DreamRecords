"""Rebuild the 1.21.1 structure tiles from the Qingjing R2 model directory.
Usage: python tools/import_qingjing.py <Qingjing R2/model> (requires numpy, nbtlib 2).
"""
import gzip
import io
import json
import sys
from pathlib import Path

import numpy as np
from nbtlib import Byte, Compound, File, Int, List, String

model = Path(sys.argv[1])
output = Path(__file__).resolve().parents[1] / 'src/main/resources/data/dreamingofvisitingcoraltrees/structure/qingjing'
output.mkdir(parents=True, exist_ok=True)
meta = json.loads((model / 'palette.json').read_text(encoding='utf-8'))
assert meta['size'] == [224, 52, 152]
grid = np.fromfile(model / 'grid.bin', dtype='<u2').reshape(52, 152, 224)
# Keep the sign and portal, replacing the exhibition street with a rural approach.
assert not grid[1:, 121:, :].any()
grid = grid[:, :121, :]
for z in (119, 120):
    grid[0, z, :] = meta['palette'].index('grass_block')
    grid[0, z, 82:95] = meta['palette'].index('polished_andesite')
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


# Coordinates include sixteen blocks of landscape on the north/west sides.
tiles = {}
for y, z, x in zip(*np.nonzero(grid)):
    tx, lx = divmod(int(x) + 16, 32)
    tz, lz = divmod(int(z) + 16, 32)
    block = Compound(pos=List[Int]([lx, int(y), lz]), state=Int(grid[y, z, x]))
    text = meta['signs'].get(f'{x},{y},{z}')
    if text:
        block['nbt'] = Compound(id=String('minecraft:sign'), front_text=face(text), back_text=face(''), is_waxed=Byte(1))
    tiles.setdefault((tx, tz), List[Compound]()).append(block)

for tile, blocks in tiles.items():
    entities = List[Compound]()
    data = File(dict(DataVersion=Int(3955), size=List[Int]([32, 52, 32]), palette=palette, blocks=blocks, entities=entities))
    buf = io.BytesIO()
    data.write(buf)
    (output / f'{tile[0]}_{tile[1]}.nbt').write_bytes(gzip.compress(buf.getvalue(), mtime=0))
print(f'{len(tiles)} tiles, {sum(map(len, tiles.values()))} blocks')

