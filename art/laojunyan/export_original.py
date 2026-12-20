"""Export the original Blockbench carving using the existing saved-world part IDs."""
from collections import defaultdict
from itertools import product
import json
from pathlib import Path
import shutil
from zipfile import ZipFile

art = Path(__file__).resolve().parent
resources = art.parents[1] / 'src/main/resources'
mod = 'dreamingofvisitingcoraltrees'
assets = resources / 'assets' / mod
models = assets / 'models/block/laojunyan'
texture = mod + ':block/laojunyan'
textures = {'stone': texture, 'particle': '#stone'}


def save(path, data):
    path.write_text(json.dumps(data, separators=(',', ':')) + '\n', encoding='utf-8')


layout = json.loads((resources / 'laojunyan/layout.json').read_text())
# Original modelling origin is three blocks behind the foot of the statue.
cells = {(x, y, z + 3): i for i, (x, y, z, mask) in enumerate(layout)}
source = json.loads((art / 'laojunyan.bbmodel').read_text(encoding='utf-8'))
# Face normal, outward sign, then signed texture-right and texture-down axes.
frames = {'south': (2, 1, 1, -2), 'north': (2, -1, -1, -2),
          'east': (0, 1, -3, -2), 'west': (0, -1, 3, -2),
          'up': (1, 1, 1, 3), 'down': (1, -1, 1, -3)}
parts = defaultdict(list)
original_area = exported_area = 0
for cube in source['elements']:
    lo, hi = ([int(v) + s for v, s in zip(cube[key], (8, 0, 8))] for key in ('from', 'to'))
    for name, (axis, sign, u, v) in frames.items():
        if cube['faces'][name]['texture'] is not None:
            original_area += (hi[abs(u)-1]-lo[abs(u)-1]) * (hi[abs(v)-1]-lo[abs(v)-1])
    for cell in product(*(range(a // 16, (b - 1) // 16 + 1) for a, b in zip(lo, hi))):
        start = [max(a, 16*c) for a, c in zip(lo, cell)]
        end = [min(b, 16*c+16) for b, c in zip(hi, cell)]
        faces = {}
        for name, (axis, sign, u, v) in frames.items():
            face = cube['faces'][name]
            if face['texture'] is None or (end[axis] != hi[axis] if sign > 0 else start[axis] != lo[axis]):
                continue
            uv = [0]*4
            for k, direction in enumerate((u, v)):
                j = abs(direction)-1
                offsets = (start[j]-lo[j], end[j]-lo[j]) if direction > 0 else (hi[j]-end[j], hi[j]-start[j])
                uv0, uv1 = face['uv'][k], face['uv'][k+2]
                uv[k], uv[k+2] = [(uv0+(uv1-uv0)*t/(hi[j]-lo[j]))*16/source['resolution'][('width','height')[k]] for t in offsets]
            faces[name] = {'texture': '#stone', 'uv': uv}
            exported_area += (end[abs(u)-1]-start[abs(u)-1]) * (end[abs(v)-1]-start[abs(v)-1])
        if not faces:
            continue
        owner = cell if cell in cells else min(cells, key=lambda p: sum((a-b)**2 for a,b in zip(p,cell)))
        a, b = ([v-16*c for v,c in zip(point,owner)] for point in (start,end))
        assert min(a) >= -16 and max(b) <= 32
        parts[cells[owner]].append({'from': a, 'to': b, 'faces': faces})
assert exported_area == original_area and original_area > 0
variants = {}
for i in range(len(layout)):
    name = f'part_{i}' if i in parts else 'inside'
    if i in parts:
        save(models / (name+'.json'), {'textures': textures, 'elements': parts[i]})
    for facing, angle in [('south',0), ('west',90), ('north',180), ('east',270)]:
        variants[f'facing={facing},part={i}'] = {'model': mod+':block/laojunyan/'+name, 'y': angle}
save(assets/'blockstates/laojunyan.json', {'variants': variants})
with ZipFile(art/'laojunyan-resources.zip') as archive:
    item = json.loads(archive.read('assets/laojun/models/item/statue.json'))
item['textures'] = textures
item['display']['gui'] = {'rotation':[4,0,0], 'translation':[0,-2,0], 'scale':[.35]*3}
save(assets/'models/item/laojunyan.json', item)
shutil.copyfile(art/'granite.png', assets/'textures/block/laojunyan.png')
print(f'Exported {len(parts)} visible parts with all original face area preserved.')
