from pathlib import Path
import sys,shutil,subprocess,zipfile,re,hashlib
host=Path(__file__).resolve().parent;root=host.parents[1];q=root/'qa-results/stage9-next'
jar=next((root/'build/libs').glob('dreaming*.jar'));sha=lambda p:hashlib.sha256(p.read_bytes()).hexdigest()
assert sha(jar)=='6fcd97d0db1f95623eb1219e7c9933186ec8c2fbfc42759b87c593edb4915699'
name,tag=sys.argv[1:3];assert all(re.fullmatch('[a-zA-Z0-9_-]+',v) for v in (name,tag));d=q/name;server=name.startswith('survey');log=q/(tag+'.log');assert not log.exists()
if not d.exists():
    (d/'mods').mkdir(parents=True);shutil.copy2(jar,d/'mods');(d/'config').mkdir();(d/'config/fml.toml').write_text('disableConfigWatcher = true\nearlyWindowControl = false\n')
    if server:
        if name.startswith('surveyWide'):
            config=Path('dreamingofvisitingcoraltrees-server.toml');(d/'config'/config).write_text((q/'survey/config'/config).read_text().replace('scanPlacementRings = 12','scanPlacementRings = 24'))
        shutil.copy2(root/'qa-results/stage9/fresh/eula.txt',d);shutil.copytree(root/'qa-results/stage9/fresh/world',d/'world',ignore=shutil.ignore_patterns('session.lock'))
        (d/'server.properties').write_text('gamemode=survival\ndifficulty=peaceful\nserver-ip=127.0.0.1\nserver-port=0\nonline-mode=false\nview-distance=3\nsimulation-distance=3\n')
    else:
        for a in (root/'build/final-acceptance/both/mods').glob('*.jar'):
            if any(a.name.lower().startswith(i) and name.removeprefix('final-') in (i,'both') for i in ('jade','curios')):shutil.copy2(a,d/'mods')
        with zipfile.ZipFile(q/'B-middle.zip' if name.startswith('final-') else root/'qa-results/stage9/B-relic.zip') as z:z.extractall(d/'saves')
        (d/'options.txt').write_text('lang:zh_cn\nguiScale:2\nrenderDistance:7\nsimulationDistance:5\npauseOnLostFocus:false\nmaxFps:45\nautoJump:false\n')
assert sha(d/'mods'/jar.name)==sha(jar)
flag=d/('survey.flag' if server else 'route.flag');flag.write_text(tag+'\n'+('' if server else sys.argv[3]),encoding='utf8');shutil.copy2(flag,q/(tag+'.route'))
try:
    with log.open('xb') as out:
        out.write((sha(jar)+'\n').encode());out.flush()
        r=subprocess.run([str(root/'gradlew.bat'),'-p',str(host),'--offline','--no-configuration-cache','--console=plain',f'-Pinstance={d}','runServer' if server else 'runClient'],cwd=root,stdout=out,stderr=subprocess.STDOUT)
finally:flag.unlink(missing_ok=True)
text=log.read_text(encoding='utf8',errors='replace');print(tag,r.returncode,text[-220:]);assert r.returncode==0 and 'All dimensions are saved' in text
