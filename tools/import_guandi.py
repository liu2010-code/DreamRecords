"""Rebuild the 1.21.1 structure tiles from the Guandi CanopyFix model directory.
Usage: python tools/import_guandi.py <CanopyFix/model> (requires numpy, nbtlib 2).
"""
import gzip
import hashlib
import io
import json
import sys
from pathlib import Path

import numpy as np
from nbtlib import Byte, Compound, File, Int, List, String

SIZE, HEIGHT = 272, 74
X0, Z0 = 8, 15  # Crop to 17 chunks, keeping every building and tree trunk.

model = Path(sys.argv[1])
output = Path(__file__).resolve().parents[1] / 'src/main/resources/data/dreamingofvisitingcoraltrees/structure/guandi'
output.mkdir(parents=True, exist_ok=True)
meta = json.loads((model / 'palette.json').read_text(encoding='utf-8'))
w, h, d = meta['size']
assert (w, h, d) == (288, 96, 304)
grid = np.fromfile(model / 'grid.bin', dtype='<u2').reshape(h, d, w)
assert not grid[HEIGHT:].any()
outside = grid[4:].copy()
outside[:, Z0:Z0 + SIZE, X0:X0 + SIZE] = 0
leaves = meta['palette'].index('oak_leaves[persistent=true]')
assert np.all((outside == 0) | (outside == leaves)), 'Crop would cut a building or tree trunk'
trimmed_leaves = int(np.count_nonzero(outside))
grid = grid[:HEIGHT, Z0:Z0 + SIZE, X0:X0 + SIZE].copy()
# Non-grass ground identifies the original paved foundation and tree supports.
ground = (grid[0] != meta['palette'].index('grass_block')).astype('u1')
ground |= np.any((grid[1:] != 0) & (grid[1:] != meta['palette'].index('oak_leaves[persistent=true]')), axis=0).astype('u1')
profile = output.parents[3] / 'com/example/examplemod/worldgen/guandi-ground.bin'
profile.parent.mkdir(parents=True, exist_ok=True)
profile.write_bytes(ground.tobytes())
# Grass is laid by the terrain grading so the outer edge can blend into the landscape.
grid[0][grid[0] == meta['palette'].index('grass_block')] = 0

palette = List[Compound]()
for state in meta['palette']:
    name, _, props = state.partition('[')
    # Neighboring chunks can run ore veins after this chunk's structure pass. Vanilla
    # andesite is an ore-replaceable host; polished andesite preserves the paving.
    if name == 'andesite':
        name = 'polished_andesite'
    block = Compound(Name=String('minecraft:' + name))
    if props:
        block['Properties'] = Compound({k: String(v) for k, v in (p.split('=') for p in props[:-1].split(','))})
    palette.append(block)


def face(text):
    lines = [String(json.dumps(line, ensure_ascii=False)) for line in ('', text, '', '')]
    return Compound(messages=List[String](lines), color=String('black'), has_glowing_text=Byte(0))


total = 0
for tz in range(0, SIZE, 32):
    for tx in range(0, SIZE, 32):
        tile = grid[:, tz:tz + 32, tx:tx + 32]
        blocks = List[Compound]()
        for y, lz, lx in zip(*np.nonzero(tile)):
            block = Compound(pos=List[Int]([int(lx), int(y), int(lz)]), state=Int(tile[y, lz, lx]))
            text = meta['signs'].get(f'{X0 + tx + lx},{y},{Z0 + tz + lz}')
            if text:
                block['nbt'] = Compound(id=String('minecraft:sign'), front_text=face(text), back_text=face(''), is_waxed=Byte(1))
            blocks.append(block)
        total += len(blocks)
        data = File(dict(DataVersion=Int(3955), size=List[Int]([tile.shape[2], HEIGHT, tile.shape[1]]),
                         palette=palette, blocks=blocks, entities=List[Compound]()))
        buf = io.BytesIO()
        data.write(buf)
        (output / f'{tx // 32}_{tz // 32}.nbt').write_bytes(gzip.compress(buf.getvalue(), mtime=0))
print(f'{total} blocks, signs kept: {sum(1 for k in meta["signs"] if X0 <= int(k.split(",")[0]) < X0 + SIZE and Z0 <= int(k.split(",")[2]) < Z0 + SIZE)}')
manifest = {
    'source': model.name, 'source_grid_sha256': hashlib.sha256((model / 'grid.bin').read_bytes()).hexdigest(),
    'source_palette_sha256': hashlib.sha256((model / 'palette.json').read_bytes()).hexdigest(),
    'source_size': [w, h, d], 'crop_origin': [X0, 0, Z0], 'size': [SIZE, HEIGHT, SIZE],
    'tiles': 81, 'blocks': total, 'trimmed_peripheral_leaves': trimmed_leaves,
    'data_version': 3955, 'signs': len(meta['signs'])
}
manifest['material_compatibility'] = {'minecraft:andesite': 'minecraft:polished_andesite'}
(output / 'import-manifest.json').write_text(json.dumps(manifest, indent=2) + '\n', encoding='utf-8')
