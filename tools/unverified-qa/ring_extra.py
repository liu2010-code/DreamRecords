"""Additional RING-06 cases. Input: a completed run.py ring <folder> run."""
import re, sys, shutil
import run

source = run.QA / sys.argv[1]
run.QA = run.QA / sys.argv[2]
run.QA.mkdir()
vault = 'world/data/dreamingofvisitingcoraltrees_storage_rings.dat'
pending = vault[:-3]+'pending'

def identity(path):
    text = (path/'ring-init.log').read_text(encoding='utf8',errors='replace')
    return re.search(r'HOLDER VerifyA uuid=([0-9a-f-]+)',text)[1]

key = identity(source/'ring-A')

def verify(name, parent, owner, bag, stored, *, replay=None, expected=key, journal=None, locked=False):
    folder = run.new(name,source=parent)
    if journal: shutil.copy2(journal/pending,folder/pending)
    text = run.run(folder,'ring-extra','ring-read','STAGE7 BALANCE')
    assert f'HOLDER Verify{owner} uuid={expected} bound=true opened={str(not locked).lower()}' in text
    assert f'holders=1 bagA={bag} bagB=0 stored={stored} total={-1 if locked else 23}' in text
    assert 'Ring checkpoint failed' not in text
    if locked:
        assert 'Inconsistent pending ring checkpoint' in text
        assert (folder/pending).read_bytes()==(journal/pending).read_bytes()
        assert (folder/vault).read_bytes()==(parent/vault).read_bytes()
    else:
        assert not (folder/pending).exists()
        if replay is not None: assert f'({replay} player files replayed)' in text
        else: assert 'Recovered ring checkpoint' not in text
    print('RING06 PASS',name,flush=True)
    return folder

def interrupt(phase, parent):
    folder = run.new(phase,source=parent)
    (folder/'isolated-stage7-crash').touch()
    run.run(folder,'ring-extra',phase,'STAGE7 INTERRUPT',True)
    assert (folder/vault).read_bytes()==(parent/vault).read_bytes() and (folder/pending).is_file()
    return folder

if 'edges' not in sys.argv[3:]:
    cursor = interrupt('ring-cursor-crash',source/'ring-A')
    returned = verify('cursor',cursor,'A',12,11,replay=0)
    verify('cursor-restart',returned,'A',12,11)
    handoff = interrupt('ring-handoff-crash',source/'ring-A')
    restored = verify('handoff',handoff,'B',7,16,replay=1)
    verify('handoff-restart',restored,'B',7,16)
    deposit = interrupt('ring-deposit-crash',source/'ring-recover')
    verify('deposit',deposit,'A',0,23,replay=0)
    verify('completed-pending',source/'ring-recover','A',7,16,replay=0,journal=source/'ring-interrupted')
    verify('wrong-pending',source/'ring-B','B',7,-1,journal=source/'ring-interrupted',locked=True)
    old = source.parent/'retry'/'ring-A'
    if old.exists():
        legacy = verify('legacy',old,'A',0,23,expected=identity(old))
        verify('legacy-restart',legacy,'A',0,23,expected=identity(old))

if 'basic' not in sys.argv[3:]:
    both = interrupt('ring-handoff-both',source/'ring-A')
    assert 'INTERRUPT after player B' in (both/'ring-handoff-both.log').read_text(encoding='utf8',errors='replace')
    verify('both-written',both,'B',7,16,replay=0)
    # Copy the pre-save files with the real pending record, as if interrupted before the first write.
    verify('before-first',source/'ring-A','B',7,16,replay=2,journal=both)
    # safeReplaceFile moved B to .dat_old but did not install the new .dat yet.
    previous = run.new('before-install',source=source/'ring-A')
    import uuid, hashlib
    recipient = uuid.UUID(bytes=hashlib.md5(b'stage7-player-B').digest(),version=3)
    file = previous/'world/playerdata'/f'{recipient}.dat'
    file.replace(file.with_suffix('.dat_old'))
    verify('rename-gap',previous,'B',7,16,replay=2,journal=both)
    dual = interrupt('ring-dual-crash',source/'ring-A')
    text = (dual/'ring-dual-crash.log').read_text(encoding='utf8',errors='replace')
    second = re.search(r'STAGE7 SECOND ([a-f0-9-]+)',text)[1]
    for name in ['dual','dual-restart']:
        dual = run.new(name,source=dual)
        text = run.run(dual,'ring-extra','ring-dual-read','STAGE7 DUAL PASS')
        assert f'STAGE7 DUAL PASS {key} emeralds=7+16 {second} diamonds=4+15' in text
        assert ('(1 player files replayed)' in text)==(name=='dual')
        assert not (dual/pending).exists() and 'Ring checkpoint failed' not in text
        print('RING06 PASS',name,flush=True)
