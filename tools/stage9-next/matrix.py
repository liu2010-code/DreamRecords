from pathlib import Path
import hashlib,shutil,subprocess,sys,time,os
root=Path(__file__).resolve().parents[2]; host=root/'tools/stage8-qa'
batch=root/'qa-results/stage9-next'/sys.argv[1]; batch.mkdir(exist_ok=True)
jar=next((root/'build/libs').glob('*.jar')); sha=lambda x:hashlib.sha256(x.read_bytes()).hexdigest()
assert sha(jar)=='6fcd97d0db1f95623eb1219e7c9933186ec8c2fbfc42759b87c593edb4915699'
def run(combo,phase):
    client=phase in ('write','read');folder=batch/(combo+'-'+('client' if client else phase)); log=batch/(combo+'-'+phase+'.log')
    if phase!='read':
        folder.mkdir();mods=folder/'mods';mods.mkdir();shutil.copy2(jar,mods)
        for a in (root/'build/final-acceptance/both/mods').glob('*.jar'):
            if any(a.name.lower().startswith(id) and combo in (id,'both') for id in ('curios','jade')):shutil.copy2(a,mods)
        (folder/'config').mkdir();(folder/'config/fml.toml').write_text('disableConfigWatcher = true\nearlyWindowControl = false\n')
        if client:
            shutil.copytree(batch/(combo+'-new/world'),folder/'saves/stage8',ignore=shutil.ignore_patterns('session.lock'))
            (folder/'options.txt').write_text('lang:zh_cn\nguiScale:2\nrenderDistance:3\nsimulationDistance:5\npauseOnLostFocus:false\nmaxFps:45\n')
        else:
            if phase=='legacy':shutil.copytree(root/'build/unverified-qa/retry/ring-A/world',folder/'world',ignore=shutil.ignore_patterns('session.lock'))
            if phase=='test':shutil.copytree(root/'src/test/resources/gameteststructures',folder/'gameteststructures')
            (folder/'eula.txt').write_text('eula=true\n');(folder/'server.properties').write_text('level-seed=61027\nserver-ip=127.0.0.1\nserver-port=0\nonline-mode=false\nview-distance=3\nsimulation-distance=3\n')
    task='runClient' if client else ('runGameTestServer' if phase=='test' else 'runServer')
    cmd=[str(root/'gradlew.bat'),'-p',str(host),'--offline','--no-configuration-cache','--console=plain',f'-Pinstance={folder}',f'-Pphase={phase}',f'-Pcombo={combo}',f'-Phash={sha(jar)}',task]
    print('starting',combo,phase,flush=True); start=time.monotonic()
    with log.open('xb') as out: result=subprocess.run(cmd,cwd=root,stdout=out,stderr=subprocess.STDOUT,timeout=330)
    text=log.read_text(encoding='utf8',errors='replace'); lines=[x for x in text.splitlines() if 'S8 ' in x or 'required tests passed' in x];print(*lines,sep='\n',flush=True)
    with (batch/'exits.txt').open('a') as out:print(combo,phase,result.returncode,round(time.monotonic()-start,1),file=out)
    assert result.returncode==0 and 'All dimensions are saved' in text and f'S8 {combo} {phase} SOURCE' in text and ('All 70 required tests passed' if phase=='test' else f'S8 {combo} {phase} PASS') in text and f'S8 {combo} {phase} FAIL' not in text,log
for arg in sys.argv[2:]:run(*arg.split('-'))
