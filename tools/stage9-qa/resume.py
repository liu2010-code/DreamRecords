from pathlib import Path
from hashlib import sha256
import argparse, shutil, subprocess, zipfile

parser = argparse.ArgumentParser(description='Open an isolated stage 9 survival save using the original offline character.')
parser.add_argument('slot', choices=['A','B'])
parser.add_argument('--check', action='store_true', help='Verify archive, JAR and compile the client helper without opening Minecraft')
args = parser.parse_args()
project = Path(__file__).resolve().parent
root = project.parents[1]
qa = root/'qa-results/stage9'
source = qa if args.slot == 'A' else qa/'B'
instance = qa/('manual-'+args.slot)
save = instance/'saves/survival'
archive = qa/('B-relic.zip' if args.slot == 'B' else 'A-survival.zip')
jar = source/'client/mods/dreamingofvisitingcoraltrees-1.0.0.jar'
expected = 'cc774849ae058a52c7ba27f8ec1056498f97725288325bcfb870ce6b1beb87ac'
if sha256(jar.read_bytes()).hexdigest() != expected:
    raise SystemExit('Different mod version. Preserve the original instance.')
with zipfile.ZipFile(archive) as z:
    if z.testzip() or 'survival/level.dat' not in z.namelist():
        raise SystemExit('Save archive failed verification.')
    if not args.check and not instance.exists():
        (instance/'mods').mkdir(parents=True)
        (instance/'config').mkdir()
        shutil.copy2(jar,instance/'mods')
        shutil.copy2(source/'client/config/fml.toml',instance/'config')
        shutil.copy2(source/'client/options.txt',instance)
        z.extractall(instance/'saves')
if not args.check and not (save/'level.dat').is_file():
    raise SystemExit('Manual save missing. Refusing to overwrite an existing instance.')
subprocess.run([str(root/'gradlew.bat'),'-p',str(project),'--offline','--no-configuration-cache','--console=plain',f'-Pinstance={instance}','classes' if args.check else 'runClient'],cwd=root,check=True)
