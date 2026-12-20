"""Read-only comparisons of stage 7 runs. A nonzero exit means a failed invariant."""
import json, re, struct, sys
from pathlib import Path

QA = Path(__file__).resolve().parents[2] / 'build/unverified-qa'

def read_columns(directory, mode, seed):
    root = directory / f'geo-{mode}-{seed}'
    palette = (root/'palette.txt').read_text().splitlines()
    data = (root/'columns.bin').read_bytes()
    assert len(data) == 4096 * 387 * 4
    return struct.iter_unpack('>387i', data), palette

def compare(left, right):
    rows, p = left
    others, q = right
    result = dict(height=0, state=0, block=0, ore_state=0, ore_position=0)
    ore_samples = []
    for a,b in zip(rows,others,strict=True):
        assert a[:2] == b[:2]
        result['height'] += a[2] != b[2]
        for y,(i,j) in enumerate(zip(a[3:],b[3:]),-64):
            u,v = p[i],q[j]
            if u==v: continue
            result['state'] += 1
            result['block'] += u.split('}')[0] != v.split('}')[0]
            ore1,ore2 = [s.startswith('Block{minecraft:') and '_ore}' in s for s in (u,v)]
            if ore1 or ore2:
                result['ore_state'] += 1
                result['ore_position'] += ore1 != ore2
                ore_samples.append((a[0],y,a[1],u,v))
    return dict(**result, ore_examples=ore_samples[:10])

def terrain(first, second):
    for seed in (61027,9001):
        for a,b,c,d in [(first,'off',first,'on'),(second,'off',second,'on'),
                        (first,'off',second,'off'),(first,'on',second,'on')]:
            print(json.dumps(dict(seed=seed,left=f'{a}/{b}',right=f'{c}/{d}',
                                  **compare(read_columns(QA/a,b,seed),read_columns(QA/c,d,seed)))))

def rings(folder):
    base = QA/folder
    failures = []
    vault = 'world/data/dreamingofvisitingcoraltrees_storage_rings.dat'
    init = (base/'ring-A'/'ring-init.log').read_text(encoding='utf8',errors='replace')
    [baseline] = re.findall(r'STAGE7 HOLDER VerifyA uuid=([0-9a-f-]+) bound=true opened=true', init)
    for case,owner,bag in [('AA','A',0),('BB','B',7),('AB','A',0),('BA','B',7),('recover','A',7),('restore','A',0)]:
        path = base/f'ring-{case}'
        log = (path/'ring-read.log').read_text(encoding='utf8',errors='replace')
        [(holder,key,opened)] = re.findall(r'STAGE7 HOLDER Verify([AB]) uuid=([0-9a-f-]+) bound=true opened=(true|false)',log)
        [(a,b,v,total)] = re.findall(r'STAGE7 BALANCE ring-read holders=1 bagA=(\d+) bagB=(\d+) stored=(-?\d+) total=(-?\d+)',log)
        ok = holder==owner and key==baseline and int(b)==0 and int(a)==bag
        if case in ('AB','BA'):
            ok &= opened=='false' and v==total=='-1' and 'Storage ring checkpoint mismatch' in log
            ok &= (path/vault).read_bytes()==(base/('ring-'+case[1])/vault).read_bytes()
        else:
            ok &= opened=='true' and int(a)+int(b)+int(v)==int(total)==23
            if case=='recover': ok &= 'Recovered ring checkpoint' in log
        print(case,holder,key,a,b,v,total,'opened='+opened,'PASS' if ok else 'FAIL')
        if not ok: failures.append(case)
    if failures: sys.exit('RING-06 FAIL '+','.join(failures))

if __name__=='__main__':
    if sys.argv[1]=='geo': terrain(*sys.argv[2:])
    elif sys.argv[1]=='ring': rings(sys.argv[2])
    else: sys.exit('check.py geo <first> <repeat> | ring <folder>')
