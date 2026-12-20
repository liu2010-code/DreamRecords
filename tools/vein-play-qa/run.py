"""Run with JDK 21. Each test uses a disposable copy of a Stage 4 save or a fresh fixed seed."""
import os, shutil, subprocess, tempfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
QA = ROOT/'build/vein-play'
QA.mkdir(parents=True, exist_ok=True)
batch = Path(tempfile.mkdtemp(dir=QA,prefix='run-'))
print(batch,flush=True)
for seed, phases in [(61027,['play','restart']), (9001,['supreme']), (61027,['herbs'])]:
    folder = batch/f'{seed}-{phases[0]}'
    folder.mkdir()
    source = ROOT/f'build/spirit-veins/check/{seed}/world'
    if source.is_dir():
        shutil.copytree(source,folder/'world',ignore=shutil.ignore_patterns('session.lock'))
    (folder/'eula.txt').write_text('eula=true\n')
    (folder/'server.properties').write_text(f'level-seed={seed}\nserver-ip=127.0.0.1\nserver-port=0\nonline-mode=false\nmax-tick-time=0\nview-distance=3\nsimulation-distance=3\n')
    for phase in phases:
        (folder/'phase.txt').write_text(phase)
        cmd=[str(ROOT/('gradlew.bat' if os.name=='nt' else 'gradlew')), '--offline','--no-configuration-cache','-I',str(ROOT/'tools/vein-play-qa/init.gradle'),f'-PsurveyDir={folder}','runServer']
        with (folder/f'{phase}.log').open('wb') as log:
            subprocess.run(cmd,cwd=ROOT,stdout=log,stderr=subprocess.STDOUT,check=True,timeout=240)
        text=(folder/f'{phase}.log').read_text(errors='replace')
        print('\n'.join(l for l in text.splitlines() if 'PLAY_QA' in l),flush=True)
        assert f'PLAY_QA PASS {phase}' in text and 'All dimensions are saved' in text
