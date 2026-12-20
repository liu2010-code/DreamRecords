import sys
import run
base=run.QA
run.QA=base/sys.argv[1]
run.QA.mkdir()
if sys.argv[2]=='load':
    d=run.new('load',source=base/'fix4/ring-A')
    for phase in ('load-init','load-read'):
        text=run.run(d,'risk',phase,'RISK_QA PASS load')
        for line in text.splitlines():
            if 'RISK_QA PERF' in line:print(line,flush=True)
elif sys.argv[2]=='owner':
    import shutil, subprocess
    folder=run.QA/'client'
    world=folder/'saves/ring-test'
    shutil.copytree(base/'fix4/ring-A/world',world,ignore=shutil.ignore_patterns('session.lock'))
    (folder/'config').mkdir()
    (folder/'config/fml.toml').write_text('disableConfigWatcher = true\nearlyWindowControl = false\n')
    (folder/'options.txt').write_text('lang:zh_cn\nguiScale:2\nrenderDistance:3\nsimulationDistance:5\npauseOnLostFocus:false\nmaxFps:45\nskipMultiplayerWarning:true\n')
    pending=world/'data/dreamingofvisitingcoraltrees_storage_rings.pending'
    for mode in ['init','write-failure','rollback','crash','read','read-again']:
        (folder/'owner-mode').write_text(mode)
        if mode=='crash':
            (folder/'owner-crash').touch()
            owner=world/'playerdata/8379367a-d149-3b80-a7f0-59e32059cdaa.dat'
            vault=pending.with_suffix('.dat')
            before=(owner.read_bytes(),vault.read_bytes())
        log=folder/(mode+'.log')
        cmd=[str(run.ROOT/'gradlew.bat'),'--offline','--project-cache-dir',str(run.QA/'owner-cache'),'--no-configuration-cache','-I',str(run.ROOT/'tools/unverified-qa/init.gradle'),'-PverifySuite=owner',f'-PverifyDir={folder}','runClient']
        with log.open('wb') as stream:
            result=subprocess.run(cmd,cwd=run.ROOT,stdout=stream,stderr=subprocess.STDOUT,timeout=280)
        text=log.read_text(encoding='utf8',errors='replace')
        for line in text.splitlines():
            if any(s in line for s in ['OWNER_QA','Recovered ring checkpoint','Restored integrated player','错误:']):print(line,flush=True)
        assert 'OWNER_QA FAIL' not in text and ('Ring checkpoint failed' in text)==(mode=='write-failure'),log
        if mode=='crash':
            assert result.returncode and 'non-zero exit value' in text and 'OWNER_QA INTERRUPT owner file replaced' in text and pending.is_file(),log
            assert owner.read_bytes()!=before[0] and vault.read_bytes()==before[1] ,log
            assert (world/'level.dat').read_bytes()==(folder/'before-click-level.dat').read_bytes(),log
            print(next(line for line in text.splitlines() if 'non-zero exit value' in line),flush=True)
            (folder/'owner-crash').unlink()
        else:
            assert not result.returncode and f'OWNER_QA PASS {mode} ' in text and not pending.exists(),log
            assert ('Recovered ring checkpoint' in text)==(mode=='read'),log
            if mode=='read':assert 'Restored integrated player' in text
elif sys.argv[2]=='fault':
    from pathlib import Path
    start=base/'fix4/ring-A'
    vault=Path('world/data/dreamingofvisitingcoraltrees_storage_rings.dat')
    pending=vault.with_suffix('.pending')
    player=Path('world/playerdata/54f70ad1-199e-35bf-a792-9daa3055c265.dat')
    def test(d,mode):return run.run(d,'risk','fault-'+mode,'RISK_QA PASS '+mode+' ')
    for mode in ['pre','vault','player']:
        d=run.new(mode,source=start)
        assert 'Ring checkpoint failed' in test(d,mode)
        assert (d/vault).read_bytes()==(start/vault).read_bytes()
        assert ((d/player).read_bytes()==(start/player).read_bytes())==(mode!='vault')
        after=run.new(mode+'-restore',source=d)
        text=test(after,'old' if mode=='pre' else 'new')
        assert not (after/pending).exists()
        if mode!='pre':assert f'({int(mode=="player")} player files replayed)' in text
    d=run.new('full',source=start)
    (d/'isolated-stage7-crash').touch()
    run.run(d,'risk','fault-full-crash','STAGE7 INTERRUPT full',True)
    for phase in ['full-wait','full-free','full-final']:
        d=run.new(phase,source=d)
        text=test(d,phase)
        assert ('Recovered ring checkpoint' in text)==(phase=='full-wait') and not (d/pending).exists()
    for mode in ['bad-log','bad-store','wrong-player']:
        d=run.new(mode,source=base/'fix4/ring-interrupted')
        item=d/(pending if mode=='bad-log' else vault if mode=='bad-store' else player)
        item.write_bytes((base/'fix4/ring-B'/player).read_bytes() if mode=='wrong-player' else item.read_bytes()[:32])
        old=[(d/file).read_bytes() for file in [pending,vault]]
        assert 'Inconsistent pending ring checkpoint' in test(d,'blocked')
        assert old==[(d/file).read_bytes() for file in [pending,vault]]
elif sys.argv[2]=='snapshot':
    import subprocess, shutil, msvcrt
    world=base/'riskCore/ring-interrupted/world'
    snapshot=run.QA/'snapshot'
    def cli(*args, refused=False):
        proc=subprocess.run([sys.executable,'-B',str(run.ROOT/'tools/ring_snapshot.py'),*args],capture_output=True,text=True)
        print(proc.stdout or proc.stderr,flush=True)
        assert proc.returncode==(2 if refused else 0)
    with (world/'session.lock').open('r+b') as stream:
        msvcrt.locking(stream.fileno(),msvcrt.LK_NBLCK,1)
        cli('backup',world,snapshot,refused=True)
    assert not snapshot.exists()
    cli('backup',world,snapshot)
    cli('verify',snapshot)
    restored=run.new('restored')
    cli('restore',snapshot,restored/'world')
    cli('restore',snapshot,restored/'world',refused=True)
    bad=run.QA/'bad'
    shutil.copytree(snapshot,bad)
    (bad/'world/data/dreamingofvisitingcoraltrees_storage_rings.pending').write_bytes(b'truncated')
    cli('restore',bad,run.QA/'invalid',refused=True)
    assert not (run.QA/'invalid').exists()
    text=run.run(restored,'ring-backup','ring-read','STAGE7 BALANCE')
    assert 'holders=1 bagA=7 bagB=0 stored=16 total=23' in text and 'Recovered ring checkpoint' in text
    cli('verify',snapshot)
    print('RISK_QA PASS snapshot recovery',flush=True)
