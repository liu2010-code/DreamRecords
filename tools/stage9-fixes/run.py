from pathlib import Path
import subprocess, shutil, sys, hashlib, zipfile, re
here=Path(__file__).resolve().parent
root=here.parents[1]
qa=root/'qa-results/stage9-fixes'
assert re.fullmatch(r'[A-Za-z0-9_-]+',sys.argv[1])
d=qa/sys.argv[1]
(d/'mods').mkdir(parents=True)
jar=next((root/'build/libs').glob('dreamingofvisitingcoraltrees-*.jar'))
shutil.copy2(jar,d/'mods')
if 'legacy' in sys.argv[2:]:
    with zipfile.ZipFile(root/'qa-results/stage9/B-relic.zip') as z:
        z.extractall(d/'saves')
    (d/'legacy.flag').touch()
else:
    shutil.copytree(root/'qa-results/stage9/fresh/world',d/'saves/survival',ignore=shutil.ignore_patterns('session.lock'))
(d/'config').mkdir()
(d/'config/fml.toml').write_text('disableConfigWatcher = true\nearlyWindowControl = false\n')
(d/'options.txt').write_text('lang:zh_cn\nguiScale:2\nrenderDistance:7\nsimulationDistance:5\npauseOnLostFocus:false\nmaxFps:45\nautoJump:false\n')
flag=d/'probe.flag'
flag.touch()
try:
    with (qa/(d.name+'.log')).open('xb') as out:
        out.write((hashlib.sha256(jar.read_bytes()).hexdigest()+'\n').encode());out.flush()
        result=subprocess.run([str(root/'gradlew.bat'),'-p',str(here),'--offline','--no-configuration-cache','--console=plain',f'-Pinstance={d}','runClient'],cwd=root,stdout=out,stderr=subprocess.STDOUT)
finally:
    flag.unlink(missing_ok=True)
text=(qa/(d.name+'.log')).read_text(encoding='utf8',errors='replace')
assert result.returncode==0 and 'PROBE stop=complete forward=false' in text and 'All dimensions are saved' in text
