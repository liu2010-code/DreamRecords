from pathlib import Path
import os,sys,subprocess,shutil
root=Path(__file__).resolve().parents[2]; q=root/'qa-results/stage9'; h=Path(__file__).resolve().parent
name,log=sys.argv[1:3];q=q/'continuation';q.mkdir(exist_ok=True);d=q/name
if name=='fresh' and not d.exists():
    (d/'mods').mkdir(parents=True);shutil.copy2(next((root/'build/libs').glob('*.jar')),d/'mods');shutil.copy2(q.parent/'scout/eula.txt',d)
    (d/'server.properties').write_text('level-seed='+sys.argv[3]+'\ngamemode=survival\ndifficulty=normal\nlevel-type=minecraft:normal\nserver-ip=127.0.0.1\nserver-port=0\nview-distance=4\nsimulation-distance=4\nonline-mode=false\n')
if name=='client' and not d.exists():
    shutil.copytree(q/'fresh/mods',d/'mods');shutil.copytree(q/'fresh/world',d/'saves/survival',ignore=shutil.ignore_patterns('session.lock'))
    (d/'config').mkdir();(d/'config/fml.toml').write_text('disableConfigWatcher = true\nearlyWindowControl = false\n');(d/'options.txt').write_text('lang:zh_cn\nguiScale:2\nrenderDistance:7\nsimulationDistance:5\npauseOnLostFocus:false\nmaxFps:45\nautoJump:false\n')
cmd=[str(root/'gradlew.bat'),'-p',str(h),'--offline','--no-configuration-cache','--console=plain',f'-Pinstance={d}','runClient' if name=='client' else 'runServer']
with (q/(log+'.log')).open('xb') as out:result=subprocess.run(cmd,cwd=root,stdout=out,stderr=subprocess.STDOUT)
print(result.returncode);sys.exit(result.returncode)
