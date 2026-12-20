from pathlib import Path
from hashlib import sha256
import re,zipfile,zlib,struct
root=Path(__file__).resolve().parents[2]
qa=root/'qa-results/stage9'
manifest=qa/'SHA256SUMS.txt'
files={root/name:digest for digest,name in (line.split('  ',1) for line in manifest.read_text().splitlines())}
uid='cbb742cf-f623-3abf-becf-74c4b0ee719d'
for file,expected in files.items():
    assert sha256(file.read_bytes()).hexdigest()==expected,file
    if file.suffix=='.png':
        with file.open('rb') as stream:
            assert stream.read(8)==b'\x89PNG\r\n\x1a\n',file
            while True:
                size=struct.unpack('>I',stream.read(4))[0]
                chunk=stream.read(size+4)
                assert zlib.crc32(chunk)==struct.unpack('>I',stream.read(4))[0],file
                if chunk.startswith(b'IEND'):break
    if file.suffix=='.jar':assert expected=='cc774849ae058a52c7ba27f8ec1056498f97725288325bcfb870ce6b1beb87ac',file
print('Verified SHA256 entries:',len(files))
for base in [qa,qa/'B',qa/'continuation',qa/'flight',qa/'journey',qa/'relic']:
    sessions=samples=images=0
    for log in files:
        if log.parent==base/'client' and log.suffix=='.png':images+=1
        if log.parent!=base or log.suffix!='.log':continue
        text=log.read_text(encoding='utf-8',errors='replace')
        rows=re.findall('^S9 tick=.*$',text,re.M)
        if not rows:continue
        assert all('mode=SURVIVAL player='+uid in row for row in rows),log
        assert 'All dimensions are saved' in text and 'BUILD SUCCESSFUL' in text,log
        assert log.with_suffix('.java') in files,log
        samples+=len(rows)
        sessions+=1
    print(base.name,'sessions',sessions,'samples',samples,'screenshots',images)
for archive,base in [('A-survival',qa),('B-survival',qa/'B'),('B-foundation',qa/'continuation'),('B-flight',qa/'flight'),('B-journey',qa/'journey'),('B-relic',qa/'relic')]:
    path=qa/(archive+'.zip')
    if path not in files:continue
    saves=base/'client/saves'
    names={p.relative_to(saves).as_posix() for p in (saves/'survival').rglob('*') if p.is_file() and p.name!='session.lock'}
    with zipfile.ZipFile(path) as z:
        assert set(z.namelist())==names and z.testzip() is None,path
        for name in names:assert z.read(name)==(saves/name).read_bytes(),name
    print(archive,len(names),'files match')
links=re.findall(r'\]\(([^)]+)\)',(root/'SURVIVAL_PLAYTHROUGH_REPORT.md').read_text(encoding='utf8'))
for link in links:
    if not link.startswith('#'): assert (root/link).exists(),link
print('Checked links:',len(links))
