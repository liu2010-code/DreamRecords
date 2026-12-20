"""Offline world snapshots. Always write a new directory and verify all file hashes."""
import argparse
from contextlib import contextmanager
import hashlib
import json
import os
from pathlib import Path
import shutil
import tempfile


@contextmanager
def stopped(world):
    # Minecraft holds an exclusive OS lock on session.lock for the running world.
    lock = world / 'session.lock'
    if not lock.is_file() or lock.is_symlink():
        raise ValueError('Expected a previously opened world with a regular session.lock')
    with lock.open('r+b') as stream:
        if os.name == 'nt':
            import msvcrt
            msvcrt.locking(stream.fileno(), msvcrt.LK_NBLCK, 1)
        else:
            import fcntl
            fcntl.lockf(stream, fcntl.LOCK_EX | fcntl.LOCK_NB)
        yield


def hashes(root):
    result = {}
    if not (root/'level.dat').is_file() or root.is_symlink() or root.is_junction():
        raise ValueError('Expected an ordinary world directory with level.dat')
    for folder, dirs, files in root.walk(on_error=raise_io):
        for name in dirs + files:
            path = folder / name
            if path.is_symlink() or path.is_junction():
                raise ValueError(f'Cannot snapshot linked path {path}')
        for name in files:
            path = folder / name
            key = path.relative_to(root).as_posix()
            if key == 'session.lock':
                continue
            if not path.is_file():
                raise ValueError(f'Not a regular file {path}')
            with path.open('rb') as stream:
                result[key] = hashlib.file_digest(stream, 'sha256').hexdigest()
    return result


def raise_io(exc):
    raise exc


def verify(snapshot):
    expected = json.loads((snapshot/'manifest.json').read_text(encoding='utf8'))
    if hashes(snapshot/'world') != expected:
        raise ValueError('Snapshot missing, changed or extra files')
    return expected


def copy_new(source, destination, backup):
    source = source.resolve(strict=True)
    destination = destination.absolute()
    if destination.exists() or destination.is_symlink() or destination.resolve().is_relative_to(source):
        raise ValueError('Destination must be new and outside the source tree')
    world = source if backup else source/'world'
    expected = hashes(world) if backup else verify(source)
    with tempfile.TemporaryDirectory(dir=destination.parent, prefix='.ring-snapshot-') as tmp:
        stage = Path(tmp)/'copy'
        output = stage/'world' if backup else stage
        shutil.copytree(world, output, symlinks=True, ignore=lambda folder, names: ['session.lock'] if Path(folder)==world else [])
        if hashes(output) != expected or hashes(world) != expected:
            raise ValueError('World changed during copy')
        if backup:
            (stage/'manifest.json').write_text(json.dumps(expected, sort_keys=True, indent=2), encoding='utf8')
            verify(stage)
        if destination.exists():
            raise FileExistsError(destination)
        stage.rename(destination)
    return expected


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('action', choices=('backup', 'verify', 'restore'))
    parser.add_argument('source', type=Path)
    parser.add_argument('destination', nargs='?', type=Path)
    args = parser.parse_args()
    if (args.action == 'verify') != (args.destination is None):
        parser.error('backup and restore require a new destination. verify takes only the snapshot.')
    try:
        if args.action == 'backup':
            with stopped(args.source):
                files = copy_new(args.source, args.destination, True)
        elif args.action == 'restore':
            files = copy_new(args.source, args.destination, False)
        else:
            files = verify(args.source)
    except (OSError, ValueError) as err:
        parser.error(str(err))
    print(args.action, 'OK', len(files), 'files, pending =', any(name.endswith('_storage_rings.pending') for name in files))


if __name__ == '__main__':
    main()
