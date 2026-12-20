from pathlib import Path
from hashlib import sha256
from zipfile import ZipFile
from math import ceil
import re, json, difflib
root=Path(__file__).resolve().parents[2]
q=root/'qa-results/stage9-fixes'
jar=root/'build/libs/dreamingofvisitingcoraltrees-1.0.0.jar'
digest=sha256(jar.read_bytes()).hexdigest()
print('JAR SHA256',digest)
with ZipFile(jar) as z:
    assert z.testzip() is None and not any(n.startswith('survivalqa/') for n in z.namelist())
    for lang in ('zh_cn','en_us'):
        data=json.loads(z.read('assets/dreamingofvisitingcoraltrees/lang/'+lang+'.json'))
        for key in ('flight.blocked','flight.auto_land','ling.tool.shovel','ling.tool.pickaxe','technique.bolt_hint','technique.bolt_miss','technique.link_need','technique.link_ready','relic.train_stock'):
            assert data[key]
print('Archive, 2 languages and QA exclusion OK')
for name in ['final-build','final-gametest','final','legacy']:
    log=(q/(name+'.log')).read_text(encoding='utf8',errors='replace')
    assert 'BUILD SUCCESSFUL' in log
    if name=='final-gametest': assert 'All 70 required tests passed' in log
    if name not in ['final','legacy']: continue
    assert log.startswith(digest) and sha256((q/name/'mods'/jar.name).read_bytes()).hexdigest()==digest
    assert 'All dimensions are saved' in log and 'PROBE stop=complete forward=false' in log
    assert '/ERROR]' not in log and "Can't keep up!" not in log
    print(name,'installed SHA256, shutdown, input release and logs OK')
    if name=='legacy':
        assert log.count('foundation_early xp=1515 qi=50')==2 and 'M06 第二声铃' in log and '(-40, 138, 205)' in log
        continue
    assert log.count('[CHAT] 泉州关帝庙 · X 2728  Z 3128')==2
    print('Round trips ms',re.findall(r'PROBE reply=.*? ms=(\d+)',log))
    for phase in ('idle','walk','cold','cached'):
        rows=re.findall(r'^TIMING '+phase+r' (\d+) (\d+)',log,re.M)
        work,interval=[sorted(int(r[i])/1000 for r in rows) for i in [0,1]]
        print(phase,'ticks',len(rows),'work p95/max ms',work[ceil(len(work)*.95)-1],max(work),'work >50ms',sum(v>50 for v in work),'max interval ms',max(interval))
for name in ['tickets','release','final']:
    sizes=[f.stat().st_size for f in (q/name/'saves/survival/region').glob('*.mca')]
    print(name,'regions',len(sizes),'empty',sizes.count(0),'bytes',sum(sizes))
original=q/'original'
paths=[f.relative_to(original) for f in original.rglob('*') if f.is_file()]
paths.append(Path('src/main/java/com/example/examplemod/SurvivalGameTests.java'))
with (q/'source.diff').open('w',encoding='utf8',newline='\n') as diff:
    for f in sorted(paths):
        before=(original/f).read_text(encoding='utf8').splitlines(True) if (original/f).exists() else []
        after=(root/f).read_text(encoding='utf8').splitlines(True)
        diff.writelines(difflib.unified_diff(before,after,fromfile='a/'+f.as_posix() if before else '/dev/null',tofile='b/'+f.as_posix()))
