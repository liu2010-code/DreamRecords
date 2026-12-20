"""Run from any directory with Java 21 and the project Gradle wrapper."""
import argparse
import json
import os
from pathlib import Path
import subprocess
import tempfile

ROOT = Path(__file__).resolve().parents[2]
TOOLS = Path(__file__).resolve().parent
DATA = ROOT / 'src/main/resources/data/dreamingofvisitingcoraltrees'


def biome_profiles():
    atlas = json.loads((DATA / 'dimension/citong_dream.json').read_text())['generator']['atlas']['landscapes']
    profiles = {}
    for name in atlas:
        b = json.loads((DATA / f'worldgen/biome/{name}.json').read_text())
        profiles[name] = [b['temperature'], b['downfall'], b['effects']['sky_color'], b['effects']['foliage_color'], b['features'][9]]
    if len({json.dumps(p) for p in profiles.values()}) != 15:
        raise RuntimeError('Duplicate biome profile')
    return profiles


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('--seeds', nargs='+', type=int, default=[61027, 9001])
    args = parser.parse_args()
    base = ROOT / 'build/dream-world-qa'
    base.mkdir(parents=True, exist_ok=True)
    batch = Path(tempfile.mkdtemp(prefix='run-', dir=base))
    print(batch, flush=True)
    (batch/'biomes.json').write_text(json.dumps(biome_profiles(), indent=2))
    for seed in args.seeds:
        original = batch / str(seed)
        for phase in ('generate', 'restart', 'ticks', 'replay'):
            run = batch / f'{seed}-replay' if phase == 'replay' else original
            run.mkdir(exist_ok=True)
            (run/'eula.txt').write_text('eula=true\n')
            (run/'server.properties').write_text(f'level-seed={seed}\nserver-ip=127.0.0.1\nserver-port=0\nonline-mode=false\nview-distance=3\nsimulation-distance=3\nmax-tick-time=0\ndifficulty=easy\n')
            (run/'phase.txt').write_text(phase)
            cmd = [str(ROOT/('gradlew.bat' if os.name == 'nt' else 'gradlew')), '--offline', '--no-configuration-cache', '-I', str(TOOLS/'init.gradle'), f'-PdreamQaDir={run}', 'runServer']
            with (run/f'{phase}.log').open('wb') as log:
                subprocess.run(cmd, cwd=ROOT, stdout=log, stderr=subprocess.STDOUT, check=True, timeout=900)
            text = (run/f'{phase}.log').read_text(errors='replace')
            rows = [line.split('DREAM_QA ')[-1] for line in text.splitlines() if 'DREAM_QA ' in line]
            print(seed, phase, *rows, sep='\n', flush=True)
            if f'PASS {phase} {seed}' not in rows:
                raise RuntimeError(f'Inspect {run}/{phase}.log')
            if phase == 'replay':
                reference = (original/'deposits.csv').read_bytes()
                if (run/'deposits.csv').read_bytes() != reference:
                    raise RuntimeError(f'Same-seed ore coordinates changed: {run}')
                print(f'REPLAY_MATCH seed={seed} ore_blocks={len(reference.splitlines())}', flush=True)


if __name__ == '__main__':
    main()
