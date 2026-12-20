"""Import refined/model into 1.21.1 tiles. Requires numpy and nbtlib 2."""
import gzip
import io
import json
import sys
from pathlib import Path

import numpy as np
from nbtlib import Byte, Compound, File, Int, List, String

model = Path(sys.argv[1])
resources = Path(__file__).resolve().parents[1] / 'src/main/resources'
out = resources / 'data/dreamingofvisitingcoraltrees/structure/caoan'
out.mkdir(parents=True, exist_ok=True)
meta = json.loads((model / 'palette.json').read_text(encoding='utf8'))
w, h, d = meta['size']
assert (w, h, d) == (156, 74, 132)
grid = np.fromfile(model / 'grid.bin', '<u2').reshape(h, d, w)
palette = List[Compound]()
for state in meta['palette']:
    name, _, props = state.partition('[')
    entry = Compound(Name=String('minecraft:' + name))
    if props:
        entry['Properties'] = Compound({k: String(v) for k, v in (p.split('=') for p in props[:-1].split(','))})
    palette.append(entry)

# First air defines the contiguous base that placement will completely overwrite.
assert grid[0].all()
base = np.where(grid.all(axis=0), h, (grid == 0).argmax(axis=0)).astype('uint8') - 1
soil = np.isin(grid, [meta['palette'].index(n) for n in ('stone','andesite','tuff','moss_block','grass_block')])
edge = np.where(soil, np.arange(h)[:,None,None], 0).max(axis=0).astype('uint8')
profile = resources / 'com/example/examplemod/worldgen/caoan-ground.bin'
profile.parent.mkdir(parents=True, exist_ok=True)
profile.write_bytes(base.tobytes() + edge.tobytes())

def face(text):
    return Compound(messages=List[String]([json.dumps(s, ensure_ascii=False) for s in ('',text,'','')]),
                    color=String('black'), has_glowing_text=Byte(0))

for z in range(0,d,32):
    for x in range(0,w,32):
        tile = grid[:,z:z+32,x:x+32]
        blocks = List[Compound]()
        for y,lz,lx in zip(*np.nonzero(tile)):
            b = Compound(pos=List[Int]([lx,y,lz]), state=Int(tile[y,lz,lx]))
            text = meta['signs'].get(f'{x+lx},{y},{z+lz}')
            if text:
                b['nbt'] = Compound(id=String('minecraft:sign'), front_text=face(text), back_text=face(''), is_waxed=Byte(1))
            blocks.append(b)
        data = File(dict(DataVersion=Int(3955), size=List[Int]([tile.shape[2],h,tile.shape[1]]),
                         palette=palette, blocks=blocks, entities=List[Compound]()))
        buf = io.BytesIO()
        data.write(buf)
        (out / f'{x//32}_{z//32}.nbt').write_bytes(gzip.compress(buf.getvalue(),mtime=0))
print(f'{np.count_nonzero(grid)} blocks')

