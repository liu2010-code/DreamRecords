"""Check FULL chunk snapshots and read the affected Anvil sections back from disk (requires nbtlib)."""
import argparse, csv, io, zlib
from pathlib import Path
from collections import Counter, defaultdict
import nbtlib

MOD = 'dreamingofvisitingcoraltrees'
ROOT = Path(__file__).resolve().parents[2]
RADIUS = {'common':16, 'medium':28, 'large':44, 'supreme':64}
LIMIT = {'common':8, 'medium':21, 'large':44, 'supreme':60}
ALLOWED = {'cloud':{'neutral'},'grove':{'wood'},'snow':{'cold','lightning'},'ruins':{'fire','neutral'},
           'sky':{'stellar','lightning'},'abyss':{'chaos'}}


def verify_disk(folder,chunks,baseline=False):
    for (cx,cz),sample in chunks.items():
        region=folder/f'world/dimensions/{MOD}/citong_dream/region/r.{cx//32}.{cz//32}.mca'
        with region.open('rb') as f:
            f.seek(4*((cx&31)+32*(cz&31)))
            f.seek((int.from_bytes(f.read(4),'big')>>8)*4096)
            size=int.from_bytes(f.read(4),'big')
            assert f.read(1)==b'\x02'
            chunk=nbtlib.File.parse(io.BytesIO(zlib.decompress(f.read(size-1))))
        assert chunk['Status']=='minecraft:full'
        sections={int(s['Y']):s['block_states'] for s in chunk['sections'] if 'block_states' in s}
        for (x,y,z),r in sample.items():
            sec=sections[y//16]; palette=sec['palette']; index=(y&15)*256+(z&15)*16+(x&15)
            bits=max(4,(len(palette)-1).bit_length()); per=64//bits
            state=palette[0 if len(palette)==1 else (int(sec['data'][index//per])>>((index%per)*bits)) & ((1<<bits)-1)]
            if baseline:
                assert state['Name']==r['rock'], (x,y,z,state)
                continue
            assert state['Name']==MOD+':spirit_vein_'+r['kind']
            assert state['Properties']['element']==r['element'] and state['Properties'].get('grade','')==r['grade']


def scan(folder,baseline=None):
    assert 'BUILD SUCCESSFUL' in (folder/'survey.log').read_text(errors='replace')
    seed = int((folder/'complete.txt').read_text())
    with (folder/'blocks.csv').open() as src:
        rows = list(csv.DictReader(src))
    cells, chunks = defaultdict(dict), defaultdict(dict)
    for r in rows:
        x,y,z = p = tuple(int(r[k]) for k in ('x','y','z'))
        assert r['area'] != 'main' and r['rock'] in {MOD+':ling_stone','minecraft:deepslate','minecraft:calcite'}
        assert p not in cells[x//128,z//128]
        cells[x//128,z//128][p] = r
        chunks[x//16,z//16][p] = r
    verify_disk(folder,chunks)
    if baseline is not None:
        verify_disk(baseline,chunks,True)
        print('Verified original rock in disabled world:', len(rows))
    nodes=[]
    for cell,blocks in sorted(cells.items()):
        cores=[p for p,r in blocks.items() if r['kind']=='core']
        assert len(cores)==1,(seed,cell,cores)
        center=cores[0]; r=blocks[center]; grade=r['grade']; element=r['element']; radius=int(r['radius'])
        assert radius==RADIUS[grade] and element in ALLOWED[r['area']]
        assert element!='fire' or center[1]<=-12
        assert 0<len(blocks)-1<=LIMIT[grade]
        reached=set(); pending=[center]
        while pending:
            p=pending.pop()
            if p in reached or p not in blocks: continue
            reached.add(p)
            assert blocks[p]['element']==element and sum((a-b)**2 for a,b in zip(p,center))<=radius**2
            for i in range(3):
                for d in [-1,1]: pending.append(p[:i]+(p[i]+d,)+p[i+1:])
        assert len(reached)==len(blocks),(seed,cell,'disconnected',set(blocks)-reached)
        touched={(x//16,z//16) for x,y,z in blocks}
        nodes.append(dict(seed=seed,area=r['area'],grade=grade,element=element,x=center[0],y=center[1],z=center[2],
                          radius=radius,traces=len(blocks)-1,chunks=len(touched),biome=r['biome'],host=r['rock']))
    print(folder.name,len(nodes),Counter(r['grade'] for r in nodes),Counter(r['element'] for r in nodes),
          'blocks',len(rows),'crossing',sum(r['chunks']>1 for r in nodes))
    return nodes


def compare(batch,seed,evidence):
    base=batch/seed; reverse=batch/(seed+'-reverse'); off=batch/(seed+'-off')
    assert not scan(off)
    assert sorted((base/'blocks.csv').read_text().splitlines())==sorted((reverse/'blocks.csv').read_text().splitlines())
    assert scan(reverse)==scan(base,off)
    with (base/'blocks.csv').open() as f: sites={tuple(r[1:4]) for r in list(csv.reader(f))[1:]}
    for main in [True,False]:
        def ores(folder):
            with (folder/'ores.csv').open() as f:
                return {tuple(r[1:4]):r[4] for r in list(csv.reader(f))[1:] if (r[0]=='main')==main}
        on,control=ores(base),ores(off)
        print('main' if main else 'dream','on',len(on),'off',len(control),'lost',len(control.keys()-on.keys()),
              'added',len(on.keys()-control.keys()),'state changes',sum(on[p]!=control[p] for p in on.keys()&control.keys()))
        if main:
            # Keep the full-window delta above. Also report the interior separately from the generation frontier.
            def interior(rows):
                return {p:v for p,v in rows.items() if 49<=int(p[0])//16<=54 and -31<=int(p[2])//16<=-26}
            print('main interior identical:',interior(on)==interior(control),len(interior(on)))
            if on!=control:
                print('WARNING: main ore snapshots differ, check against the previous packaged JAR')
                assert interior(on)==interior(control)
            if evidence:
                for name in ['stage3','stage4','stage3-repeat']:
                    assert (evidence/name/'survey-complete.txt').read_text()=='seed='+seed
                samples=[(evidence/name/'ores.csv').read_bytes() for name in ['stage3','stage4','stage3-repeat']]
                assert len(set(samples))==1
                with (evidence/'stage3/ores.csv').open() as f:
                    baseline={tuple(r[1:4]):'Block{'+r[4]+'}' for r in list(csv.reader(f))[1:]}
                assert baseline=={pos:state.split('[')[0] for pos,state in on.items()}
                print('Packaged stage 3, stage 4, stage 3 repeat and enabled snapshot match:',len(on))
        else:
            assert not sites.intersection(control)
            assert {p:v for p,v in on.items() if MOD in v}=={p:v for p,v in control.items() if MOD in v}
            print('regional ore states identical:', sum(MOD in v for v in on.values()))


if __name__=='__main__':
    parser=argparse.ArgumentParser()
    parser.add_argument('batch')
    parser.add_argument('--baseline',type=Path,help='Independent packaged ore CSVs (stage3, stage4, stage3-repeat)')
    args=parser.parse_args()
    batch=ROOT/'build/spirit-veins'/args.batch
    rows=[]
    for folder in sorted(batch.iterdir()):
        if folder.is_dir() and folder.name.lstrip('-').isdigit(): rows.extend(scan(folder))
    with (batch/'nodes.csv').open('w',newline='') as out:
        writer=csv.DictWriter(out,fieldnames=rows[0].keys());writer.writeheader();writer.writerows(rows)
    for f in batch.glob('*-off'):
        compare(batch,f.name[:-4],args.baseline)
