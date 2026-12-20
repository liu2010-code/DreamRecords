"""Compare complete survey windows by coordinate, including block properties and saved vein data."""
import csv
import json
from pathlib import Path
import sys


def load(folder):
    seed = int((folder / 'complete.txt').read_text())
    log = (folder / 'survey.log').read_text(errors='replace')
    if 'All dimensions are saved' not in log or 'BUILD SUCCESSFUL' not in log:
        raise ValueError(f'incomplete server shutdown {folder}')
    areas = (folder / 'areas.txt').read_text().splitlines()
    if any('VEIN_QA scanned ' + line not in log for line in areas):
        raise ValueError('incomplete window scan')
    rows = {name: {} for name in ('regional', 'base', 'overworld', 'veins')}
    with (folder / 'ores.csv').open(newline='') as f:
        reader = csv.reader(f)
        next(reader)
        for area, x, y, z, state in reader:
            group = 'overworld' if area == 'main' else 'base' if 'minecraft:' in state else 'regional'
            key = (area, int(x), int(y), int(z))
            if key in rows[group]:
                raise ValueError(f'duplicate position {key}')
            rows[group][key] = state
    with (folder / 'blocks.csv').open(newline='') as f:
        reader = csv.reader(f)
        next(reader)
        for area, x, y, z, *state in reader:
            key = (area, int(x), int(y), int(z))
            if key in rows['veins']:
                raise ValueError(f'duplicate position {key}')
            rows['veins'][key] = state
    if not rows['regional'] or not rows['base']:
        raise ValueError('empty ore scan')
    return (seed, areas), rows


def compare(a, b):
    result = {}
    for name, left in a.items():
        right = b[name]
        changes = [(key, value, right.get(key)) for key, value in left.items() if value != right.get(key)]
        changes.extend((key, None, value) for key, value in right.items() if key not in left)
        result[name] = dict(first=len(left), second=len(right), differences=len(changes), examples=changes[:5])
    return result


if __name__ == '__main__':
    if len(sys.argv) < 3:
        raise SystemExit('usage: compare_order.py reference_directory other_directory [...]')
    reference, *others = map(Path, sys.argv[1:])
    args, baseline = load(reference)
    checks = {}
    for path in others:
        other_args, rows = load(path)
        if args != other_args:
            raise ValueError('different seed or survey areas')
        checks[str(path)] = compare(baseline, rows)
        del rows
    print(json.dumps(dict(seed=args[0], reference=str(reference), comparisons=checks), indent=2))
    # The overworld is a control only. Its separate on/off experiment belongs to GEO-10.
    sys.exit(any(row[k]['differences'] for row in checks.values() for k in ('regional', 'base', 'veins')))
