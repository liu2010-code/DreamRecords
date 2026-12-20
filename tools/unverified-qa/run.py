"""Dedicated-server QA only. Create fresh isolated directories, never reuse a live save."""
from pathlib import Path
import os, shutil, subprocess, sys, re, time
ROOT=Path(__file__).resolve().parents[2]
QA=ROOT/'build/unverified-qa'
QA.mkdir(parents=True,exist_ok=True)

def new(name,seed=61027,source=None):
    folder=QA/name
    folder.mkdir()
    if source: shutil.copytree(source/'world',folder/'world',ignore=shutil.ignore_patterns('session.lock'))
    (folder/'eula.txt').write_text('eula=true\n')
    (folder/'server.properties').write_text(f'level-seed={seed}\nserver-ip=127.0.0.1\nserver-port=0\nonline-mode=false\nmax-tick-time=0\nview-distance=3\nsimulation-distance=3\ndifficulty=normal\ngamemode=survival\n')
    return folder

def run(folder,suite,phase,marker,crash=False):
    print(folder.name,phase,flush=True)
    (folder/'stage7-mode').write_text(phase)
    cmd=[str(ROOT/('gradlew.bat' if os.name=='nt' else 'gradlew')),'--offline','--project-cache-dir',str(QA/('cache-'+suite)),'--no-configuration-cache','-I',str(ROOT/'tools/unverified-qa/init.gradle'),f'-PverifySuite={suite}',f'-PverifyDir={folder}','runServer']
    if os.getenv('SERIAL_GEO'): cmd.insert(-1,'-PserialGeo=true')
    log=folder/(phase+'.log')
    t=time.monotonic()
    with log.open('wb') as stream:
        result=subprocess.run(cmd,cwd=ROOT,stdout=stream,stderr=subprocess.STDOUT,timeout=360)
    text=log.read_text(encoding='utf8',errors='replace')
    print('elapsed_s',round(time.monotonic()-t,1),flush=True)
    for line in text.splitlines():
        if re.search(r'(STAGE7 |QA (PASS|FAIL)|AssertionError|error:|错误:)',line): print(line,flush=True)
    assert marker in text and ('STAGE7 ERROR' not in text) and ('_QA FAIL' not in text),log
    if crash: assert result.returncode and 'exit value 74' in text,log
    else: assert result.returncode==0 and 'All dimensions are saved' in text,log
    return text

if __name__=='__main__':
    name=sys.argv[1]
    if len(sys.argv)>2:
        QA=QA/sys.argv[2];QA.mkdir(parents=True,exist_ok=True)
    if name=='soak':run(new(name),'soak','soak','SOAK_QA PASS')
    elif name=='balance':run(new('balance'),'balance','balance','STAGE7 CULT PASS')
    elif name=='relogin':
        d=new('relogin')
        for phase in ('relog','relog-restart'):run(d,'relogin',phase,'STAGE7 RELOG PASS')
    elif name=='ops':
        a=new('anchors');(a/'natural-anchors').touch();run(a,'anchors','anchors','NATURAL_ANCHOR_QA PASS all four')
        s=new('story');run(s,'story','story','VOYAGE_QA PASS four masters');run(s,'story','reopen','VOYAGE_QA PASS restart')
        (s/'continue-voyage').touch();(s/'mine-ritual-supply').touch()
        run(s,'expedition','expedition','EXPEDITION_QA PASS all six');(s/'mine-ritual-supply').unlink()
        run(s,'expedition','final','EXPEDITION_QA PASS restart')
    elif name=='ring':
        a=new('ring-A');run(a,'ring','ring-init','STAGE7 BALANCE')
        b=new('ring-B',source=a);run(b,'ring','ring-transfer','STAGE7 BALANCE')
        crash=new('ring-interrupted',source=a);(crash/'isolated-stage7-crash').touch()
        run(crash,'ring','ring-crash','STAGE7 INTERRUPT',True)
        vault='world/data/dreamingofvisitingcoraltrees_storage_rings.dat'
        assert (crash/vault).read_bytes()==(a/vault).read_bytes()
        for key,players,vaults in [('AA',a,a),('BB',b,b),('AB',a,b),('BA',b,a),('recover',crash,crash),('restore',a,a)]:
            test=new('ring-'+key,source=players)
            shutil.copy2(vaults/vault,test/vault)
            run(test,'ring','ring-read','STAGE7 BALANCE')
        from check import rings
        rings(QA)
    elif name=='geo':
        import struct, collections, json
        for seed in [61027,9001]:
            pairs=[]
            for switch in ('off','on'):
                mode='geo-'+switch
                d=new(f'{mode}-{seed}',seed);run(d,mode,mode,f'STAGE7 GEO seed={seed}')
                pairs.append((list(struct.iter_unpack('>387i',(d/'columns.bin').read_bytes())),(d/'palette.txt').read_text().splitlines()))
            (a,pa),(b,pb)=pairs
            assert len(a)==len(b)==4096
            diff=collections.Counter();ores=collections.Counter();first=[]
            for l,r in zip(a,b):
                assert l[:2]==r[:2]
                diff['surface']+=int(l[2]!=r[2])
                for y,(i,j) in enumerate(zip(l[3:],r[3:]),-64):
                    u,v=pa[i],pb[j]
                    if u.startswith('Block{minecraft:') and '_ore}' in u: ores[u]+=1
                    if u==v:continue
                    diff['state']+=1
                    if u.split('}')[0]!=v.split('}')[0]:diff['block']+=1
                    if '_ore}' in u or '_ore}' in v:diff['ore']+=1
                    if len(first)<10:first.append([*l[:2],y,u,v])
            result=dict(seed=seed,columns=len(a),cells=len(a)*384,ores=sum(ores.values()),types=ores,diff=diff,examples=first)
            print(result,flush=True);(QA/f'geo-{seed}.json').write_text(json.dumps(result,indent=2))
