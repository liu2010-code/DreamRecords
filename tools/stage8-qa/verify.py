from pathlib import Path
import hashlib,shutil,json,zipfile,tomllib
p=Path('qa-results/stage8');f=p/'formal'; b=f/'build';jar=next((b/'libs').glob('*.jar'))
def sha(a):return hashlib.sha256(a.read_bytes()).hexdigest()
files=[Path(x) for x in ['build.gradle','settings.gradle','gradle.properties','gradlew','gradlew.bat']]+[a for d in ('gradle','src') for a in Path(d).rglob('*') if a.is_file()]
assert all(sha(a)==sha(f/a) for a in files)
with zipfile.ZipFile(jar) as z:
 assert z.testzip() is None
 names=z.namelist();assert len(set(names))==len(names)
 for base in ['classes/java/main','resources/main']:
  folder=b/base; inputs=[a for a in folder.rglob('*') if a.is_file()];assert all(z.read(a.relative_to(folder).as_posix())==a.read_bytes() for a in inputs);print(base,len(inputs))
 js=[a for a in names if a.endswith(('.json','.mcmeta'))];[json.loads(z.read(a)) for a in js];print('json/mcmeta',len(js))
 for cls in ('RingTransactions','RingSaveMixin','RingBatchMixin','RingCursorMixin','RingOwnerMixin','SpecialQuests','VeinReserves','SpiritVein'):
  print(next(n for n in names if n.endswith('/'+cls+'.class')))
 assert not any('stage8qa' in a or 'RingOwnerCheck' in a or 'VeinPlayAudit' in a for a in names)
 meta=tomllib.loads(z.read('META-INF/neoforge.mods.toml').decode()); print(meta['mods'],meta['dependencies']);print('verified inputs',len(files),'sha256',sha(jar),jar.stat().st_size)
old=Path('build/libs')/jar.name;assert sha(old)==sha(p/'previous'/jar.name) or sha(old)==sha(jar)
shutil.copy2(jar,old); assert sha(old)==sha(jar);old.with_suffix('.jar.sha256').write_text(sha(old)+'  '+old.name+'\n',encoding='ascii')
