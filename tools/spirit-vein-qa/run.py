"""Fresh dedicated server surveys. Use Java 21 and the project wrapper."""
import argparse, json, os, subprocess, tempfile
from pathlib import Path
ROOT = Path(__file__).resolve().parents[2]
QA = ROOT / 'build/spirit-veins'
AREAS = '''cloud -8 -8 16
grove 0 56 16
snow -64 -80 16
ruins 80 0 16
sky 80 -56 16
abyss 144 56 16
main 48 -32 8
'''


def survey(folder,seed,areas,reverse=False,disabled=False,shuffle=False):
    folder.mkdir(parents=True)
    (folder/'eula.txt').write_text('eula=true\n')
    (folder/'server.properties').write_text(f'level-seed={seed}\nserver-ip=127.0.0.1\nserver-port=0\nonline-mode=false\nmax-tick-time=0\nview-distance=3\nsimulation-distance=3\n')
    (folder/'areas.txt').write_text(areas)
    if reverse: (folder/'reverse').touch()
    if shuffle: (folder/'shuffle').touch()
    if disabled:
        pack=folder/'world/datapacks/vein_control'
        mod='dreamingofvisitingcoraltrees'
        name=Path('data')/mod/mod/'spirit_vein/natural.json'
        (pack/name).parent.mkdir(parents=True)
        (pack/'pack.mcmeta').write_text(json.dumps({'pack':{'pack_format':48,'description':'No natural veins'}}))
        settings=json.loads((ROOT/'src/main/resources'/name).read_text())
        settings['enabled']=False
        (pack/name).write_text(json.dumps(settings))
    cmd=[str(ROOT/('gradlew.bat' if os.name=='nt' else 'gradlew')), '--offline','--no-configuration-cache','-I',str(ROOT/'tools/spirit-vein-qa/init.gradle'),f'-PsurveyDir={folder}','runServer']
    with (folder/'survey.log').open('wb') as log:
        subprocess.run(cmd,cwd=ROOT,stdout=log,stderr=subprocess.STDOUT,check=True,timeout=1200)
    assert (folder/'complete.txt').read_text()==str(seed)
    print(folder, 'complete',flush=True)


if __name__=='__main__':
    p=argparse.ArgumentParser()
    p.add_argument('--seeds',type=int,nargs='+',default=[61027,9001,20261212])
    p.add_argument('--batch')
    p.add_argument('--controls',type=int,help='Only run reverse and disabled checks for this seed')
    args=p.parse_args()
    QA.mkdir(parents=True,exist_ok=True)
    batch=QA/args.batch if args.batch else Path(tempfile.mkdtemp(dir=QA))
    print(batch,flush=True)
    if args.controls is not None:
        seed=args.controls
        survey(batch/f'{seed}-reverse',seed,AREAS,reverse=True)
        survey(batch/f'{seed}-off',seed,AREAS,disabled=True)
    else:
        for seed in args.seeds: survey(batch/str(seed),seed,AREAS)
