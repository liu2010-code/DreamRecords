"""Rebuild compact worldgen tiles from the shipped, save-compatible originals.
Run after any import_*.py update. Requires numpy and nbtlib 2.
"""
import gzip
import io
from pathlib import Path

import numpy as np
from nbtlib import Compound, Double, File, Float, Int, List, load

RES = Path(__file__).resolve().parents[1] / 'src/main/resources'
TILES = RES / 'data/dreamingofvisitingcoraltrees/structure'
PROFILES = RES / 'com/example/examplemod/worldgen'
# Template width, height, depth, and total site width (including Caoan's skirt).
SITES = {'kaiyuan': (272, 76, 256, 272), 'qingjing': (256, 52, 160, 256),
         'guandi': (272, 74, 272, 272), 'caoan': (156, 74, 132, 228)}


def rebuild(name, w, h, d, site):
    ratio = 160 / site
    def scaled(n):
        return np.floor(n * ratio + 0.5).astype(int)

    # Anchor the floor at Y=0. Map occupied cells in global model space before
    # retiling so one-block roofs, walls and cross-tile beams keep continuity.
    nw, nh, nd = scaled(w), scaled(h-1)+1, scaled(d)
    shape = (nh, nd, nw)
    states = np.zeros(shape, dtype=np.uint16)
    nearest = np.full(shape, np.inf)
    signs, entities = {}, {}
    palette = None
    for path in sorted((TILES / name).glob('*.nbt')):
        tx, tz = map(int, path.stem.split('_'))
        tile = load(path)
        if palette is None:
            palette = tile['palette']
            assert palette[0]['Name'] == 'minecraft:air'
        assert palette == tile['palette']
        blocks = tile['blocks']
        if blocks:
            xyz = np.asarray([b['pos'] for b in blocks], dtype=int) + [32*tx, 0, 32*tz]
            exact = (xyz + [.5, 0, .5]) * ratio - [.5, 0, .5]
            pos = np.clip(np.floor(exact+.5).astype(int), 0, [nw-1, nh-1, nd-1])
            dist = np.sum((pos-exact)**2, axis=1)
            # Closest occupied source wins, with deterministic tie handling.
            indices = np.ravel_multi_index((pos[:,1], pos[:,2], pos[:,0]), shape)
            order = np.lexsort((dist, indices))
            first = order[np.r_[True, np.diff(indices[order]) != 0]]
            keep = first[dist[first] < nearest.flat[indices[first]]]
            nearest.flat[indices[keep]] = dist[keep]
            ids = np.asarray([b['state'] for b in blocks], dtype=np.uint16)
            states.flat[indices[keep]] = ids[keep]
            for i, b in enumerate(blocks):
                if 'nbt' in b:
                    key = tuple(pos[i]); assert key not in signs, 'Overlapping inscriptions'
                    signs[key] = (ids[i], b['nbt'])
        for entity in tile['entities']:
            p = (np.asarray(entity['pos']) + [tx*32, 0, tz*32]) * ratio
            ex, ez = int(p[0])//32, int(p[2])//32
            p -= [ex*32, 0, ez*32]
            entity['pos'], entity['blockPos'] = List[Double](p), List[Int](np.floor(p).astype(int))
            transform = entity['nbt']['transformation']
            transform['scale'] = List[Float](np.asarray(transform['scale'])*ratio)
            entities.setdefault((ex, ez), []).append(entity)

    for (x,y,z), (state, _) in signs.items():
        states[y,z,x] = state
    if name == 'caoan':
        filled = states != 0
        assert filled[0].all()
        base = np.where(filled.all(axis=0), nh, (~filled).argmax(axis=0))-1
        soil = {f'minecraft:{s}' for s in ('stone','andesite','tuff','moss_block','grass_block')}
        earth = np.isin(states, [i for i,b in enumerate(palette) if b['Name'] in soil])
        edge = np.where(earth,np.arange(nh)[:,None,None],0).max(axis=0)
        (PROFILES/'caoan-compact-ground.bin').write_bytes(np.asarray([base,edge],dtype='u1').tobytes())
    if name == 'guandi':
        leaf = [i for i,b in enumerate(palette) if b['Name'] == 'minecraft:oak_leaves']
        paved = (states[0] != 0) | (~np.isin(states[1:], [0]+leaf)).any(axis=0)
        (PROFILES/'guandi-compact-ground.bin').write_bytes(paved.astype('u1').tobytes())
    out = TILES/'compact'/name
    out.mkdir(parents=True, exist_ok=True)
    for z in range(0,nd,32):
        for x in range(0,nw,32):
            part = states[:,z:z+32,x:x+32]
            blocks = List[Compound]()
            for y,lz,lx in zip(*np.nonzero(part)):
                b = Compound(pos=List[Int]([lx,y,lz]), state=Int(part[y,lz,lx]))
                sign = signs.get((x+lx,y,z+lz))
                if sign: b['nbt'] = sign[1]
                blocks.append(b)
            tile_key = (x//32,z//32)
            data = File(dict(DataVersion=tile['DataVersion'],size=List[Int]([part.shape[2],nh,part.shape[1]]),
                             palette=palette,blocks=blocks,entities=List[Compound](entities.get(tile_key,[]))))
            buf = io.BytesIO(); data.write(buf)
            (out/f'{x//32}_{z//32}.nbt').write_bytes(gzip.compress(buf.getvalue(),mtime=0))
    print(name, (nw,nh,nd), np.count_nonzero(states), 'blocks,', len(signs), 'signs', flush=True)


if __name__ == '__main__':
    for name, dimensions in SITES.items():
        rebuild(name, *dimensions)
