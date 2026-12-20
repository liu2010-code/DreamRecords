"""Read-only checks for the archived stage 9 continuation. Run without -O."""
from pathlib import Path
import base64, hashlib, json, re, zipfile
import struct, zlib

if not __debug__:
    raise RuntimeError('assertions required')
root = Path(__file__).resolve().parents[2]
qa = root/'qa-results/stage9-next'
old = 'a5f22532bd44a4ce9dd23bf2bc959d9b479765c8779b5216c2763b1b04d8eaa7'
new = '6fcd97d0db1f95623eb1219e7c9933186ec8c2fbfc42759b87c593edb4915699'
uid = 'cbb742cf-f623-3abf-becf-74c4b0ee719d'
jar = 'dreamingofvisitingcoraltrees-1.0.0.jar'

def sha(p):
    with p.open('rb') as fh:
        return hashlib.file_digest(fh, 'sha256').hexdigest()

def log(name):
    s = (qa/(name+'.log')).read_text(encoding='utf8', errors='replace')
    assert 'All dimensions are saved' in s and 'BUILD SUCCESSFUL' in s, name
    return s

def notices(name):
    return [base64.b64decode(x).decode() for x in re.findall(r'^NOTICE \d+ (.+)',log(name),re.M)]

def combo(line, v):
    assert 'minecraft@1.21.1' in line and 'neoforge@21.1.267' in line and 'dreamingofvisitingcoraltrees@1.0.0' in line
    for key, version in [('curios','9.6.1'),('jade','15.10.6')]:
        if v in (key,'both'):
            assert key+'@'+version in line, line
        else:
            assert key+'@' not in line, line

for batch, prefix, digest in [('packed','matrix-',old), ('final-packed','final-',new)]:
    for v in ['none','curios','jade','both']:
        test = batch+'/'+v+'-test'
        s = log(test)
        assert 'All 70 required tests passed' in s, test
        source = next(x for x in s.splitlines() if x.startswith('S8 '+v+' test SOURCE '))
        assert 'sha256='+digest in source and jar in source
        combo(source,v)
        client = prefix+v
        c = log(client)
        combo(next(x for x in c.splitlines() if x.startswith('MODS ')),v)
        for d in [test, client if digest==new else v]:
            assert sha(qa/d/'mods'/jar)==digest,d
        assert 'SAVED_ROUTE_END' in c and 'citong_dream rank=foundation_' in c and '(-40, 138, 205)' in c
        if digest==new:
            assert 'action=specialquest status' in c and '缺守阵见证' in c
            assert c.count('action=mengxu travel')==2 and '在来时的人间岸上醒来' in c
            rows = re.findall('^S9 tick=.*$', c,re.M)
            assert all('rank=foundation_middle xp=1048' in x for x in rows)
            assert all('x=16, y=78, z=3} dim=minecraft:overworld' in x for x in [rows[0],rows[-1]])
            assert rows[0].split('bag=')[1].split(' hit=')[0]==rows[-1].split('bag=')[1].split(' hit=')[0]
    print(batch, '4 x 70 GameTests and 4 clients')

assert 'SURVEY FAIL' in log('fastBefore') and 'AssertionError: request rejected' in log('fastBefore')
for tag, expected in [('survey',4),('surveyWide',5),('fastDefault',4),('fastAfter',5)]:
    s = log(tag)
    assert 'DUPLICATE rejected' in s and 'retiredReplies=0' in s
    retry = re.search(r'REMOVED ([\w-]+)',s)[1]
    assert 'QUERY ticks='+('6' if tag.startswith('fast') else '22')+' '+retry+' KAIYUAN' in s
    assert 'RESULT '+retry+' KAIYUAN pos=[-69, -125] count=1 start=true intact=true reason=null' in s
    assert s.count('count=1 start=true intact=true reason=null')==expected
    if expected==5:
        assert 'SURVEY PASS' in s and 'CAOAN pos=[194, -660]' in s
    else:
        assert 'SURVEY INCOMPLETE' in s and 'CAOAN pos=null count=0 start=false intact=true' in s
print('reconnect: failure reproduced, same-tick retry passed at both ranges')
assert sum('需钻石级铲' in x for x in notices('stones')) == 1
assert '培养成功。' in notices('stones') and any('需钻石级镐' in x for x in notices('second'))
assert '3 dreamingofvisitingcoraltrees:raw_ling_stone' in log('stones')
assert '2 dreamingofvisitingcoraltrees:raw_ling_stone' in log('rescue')
assert '持续受阻，正在降落。' in notices('shaft')
assert 'riding=true qi=45' in log('shaft') and 'riding=false qi=50' in log('shaft')
assert '突破成功，已达筑基期中期。' in notices('altar') and 'rank=foundation_middle xp=1048' in log('confirmed')
assert 'raw_ling_stone' not in log('confirmed')
assert 'ABORT input or player state' in log('second') and 'HALT empty' in log('rise')

for tag,action,feedback in [('bridge','ring','2/3'),('dam','answer','3/3'),('listen','listen','M07')]:
    text=log(tag).split('action=mengxu act M06 '+action+' do',1)
    assert len(text)==2 and feedback in text[1] and 'SAVED_ROUTE_END' in text[1]
assert sum('已完成 M06' in x for x in notices('listen'))==1
assert any('这页已翻过' in x for x in notices('bellCheck'))
assert not any('已完成 M06' in x for x in notices('bellCheck'))
assert any('X 1704  Z -3880' in x for x in notices('bellCheck'))
sessions = samples = images = 0
for route in qa.glob('*.route'):
    tag = route.stem
    text = log(tag)
    assert route.read_text(encoding='utf8').splitlines()[0]==tag
    digest = new if tag.startswith('final-') or tag in ['fastAfter','fastDefault','west','bridge','bellCheck','dam','listen'] else old
    assert text.splitlines()[0]==digest,tag
    rows = re.findall('^S9 tick=.*$',text,re.M)
    if not rows:
        assert tag.startswith(('survey','fast')),tag
        continue
    sessions += 1
    samples += len(rows)
    assert all('mode=SURVIVAL player='+uid in x for x in rows),tag
    assert 'REJECT ' not in text and 'FATAL]' not in text
    commands = re.findall(r'^WALK \d+ action=(.*)$',text,re.M)
    for cmd in commands:
        assert cmd in {'mengxu','mengxu locate','mengxu travel','mengxu death','expeditions','cultivation','cultivation use mend','cultivation land','cultivation breakthrough','relic train dreamingofvisitingcoraltrees:tide_needle','specialquest status','mengxu act M06 ring do','mengxu act M06 answer do','mengxu act M06 listen do','sect','lingmai'},cmd
    shots=list(qa.glob('*/'+tag+'-*.png'))
    assert shots,tag
    for shot in shots:
        with shot.open('rb') as stream:
            assert stream.read(8)==b'\x89PNG\r\n\x1a\n'
            while True:
                size=struct.unpack('>I',stream.read(4))[0]
                chunk=stream.read(size+4)
                assert zlib.crc32(chunk)==struct.unpack('>I',stream.read(4))[0],shot
                if chunk.startswith(b'IEND'):break
        images+=1
print('clients',sessions,'survival samples',samples,'PNG checks',images)
for name, folder in [('B-middle','B'),('B-latest','final-none')]:
    base=qa/folder/'saves'
    with zipfile.ZipFile(qa/(name+'.zip')) as z:
        paths={p.relative_to(base).as_posix() for p in (base/'survival').rglob('*') if p.is_file() and p.name!='session.lock'}
        assert paths==set(z.namelist()) and z.testzip() is None
        for f in paths:
            assert z.read(f)==(base/f).read_bytes(),f
        data=json.loads(z.read('survival/stats/'+uid+'.json'))['stats']['minecraft:custom']
        print(name,len(paths),'files match',data['minecraft:deaths'],'deaths',data['minecraft:play_time'],'ticks')
        assert data['minecraft:deaths']==2
for f in [qa/'B/mods'/jar,qa/'final-none/mods'/jar]:
    with zipfile.ZipFile(f) as z:
        assert not any(x.startswith(('survivalqa/','stage8qa/')) for x in z.namelist())
report=root/'SURVIVAL_CONTINUATION_REPORT.md'
links=re.findall(r'\]\(([^)]+)\)',report.read_text(encoding='utf8'))
for link in links:
    assert (root/link).exists(),link
print(len(links),'report links verified')
for folder in [qa.parent/'stage9-fixes',qa]:
    manifest=(folder/'SHA256SUMS.txt').read_text(encoding='utf8').splitlines()
    for line in manifest:
        expected,path=line.split('  ',1)
        assert sha(root/path)==expected,path
    print(folder.name,len(manifest),'hashes verified')
