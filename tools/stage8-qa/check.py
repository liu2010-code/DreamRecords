from pathlib import Path
import hashlib, re
p=Path('qa-results/stage8');jar=next(Path('build/libs').glob('*.jar'))
def sha(f):return hashlib.sha256(f.read_bytes()).hexdigest()
assert sha(jar)==sha(p/'formal/build/libs'/jar.name)==jar.with_suffix('.jar.sha256').read_text().split()[0]
keys=set(); records=[]
for c in ['base','curios','jade','both']:
 for a in ['new','legacy','write','read','test']:
    batch=p/('packed' if a=='test' else 'matrix'); log=batch/f'{c}-{a}.log';text=log.read_text(encoding='utf8',errors='replace')
    assert f'{c} {a} 0 ' in (batch/'exits.txt').read_text() and 'BUILD SUCCESSFUL' in text and 'FATAL' not in text and 'S8 '+c+' '+a+' FAIL' not in text,log
    source=next(line for line in text.splitlines() if line.startswith(f'S8 {c} {a} SOURCE '))
    assert sha(jar) in source and 'minecraft@1.21.1' in source and 'neoforge@21.1.267' in source
    for id in ['curios','jade']:assert (id+'@' in source)==(c in [id,'both'])
    instance=batch/(c+'-'+('client' if a in ('write','read') else a));assert sha(instance/'mods'/jar.name)==sha(jar)
    assert text.rfind('All dimensions are saved')>text.rfind('Stopping server')>=0,log
    if a=='test':assert 'All 67 required tests passed' in text and text.count('Storage ring checkpoint mismatch')==2 and 'unreadablePocketSurvivesHealthyVaultWrites' in text
    else:
        assert f'S8 {c} {a} PASS' in text and 'Storage ring checkpoint mismatch' not in text and 'ThreadedAnvilChunkStorage (citong_dream): All chunks are saved' in text
        if a=='new':assert 'GENERATED seed=61027 chunk=[-4, -6]' in text
        elif a=='legacy':assert 'LEGACY key=c3e62dd0-3874-4c20-b47a-3599824162c7 cargo=23 minecraft:emerald bag=0' in text
        else:
            identity=(instance/'identity.txt').read_text();keys.add(identity)
            assert 'CLIENT dimension=dreamingofvisitingcoraltrees:citong_dream' in text and 'CLIENT RingScreen slot3=23 minecraft:emerald' in text
            assert f'journal={c} specialquest=1' in text and identity in text and ('NEUTRAL 108 251049588 ore=1' if a=='write' else 'NEUTRAL 96 682936453 ore=2') in text
            for tag in ('ring','dream'):assert (instance/f'{a}-{tag}.png').read_bytes().startswith(b'\x89PNG')
    print(c,a,'OK',source.split('mods=')[-1]);records.append(log)
assert len(keys)==4
files=records+list(p.glob('*.log'))+list((p/'matrix').glob('*-client/*.png'))+[jar]+list((p/'matrix/both-client/mods').glob('*.jar'))
(p/'evidence.sha256').write_text(''.join(f'{sha(x)}  {x.as_posix()}\n' for x in sorted(set(files))),encoding='utf8')
