"""Build the 54-to-55 patch from the public v2.12.0 ZIP and the verified Warp Pipes JAR."""
import hashlib
import json
import re
import sys
from pathlib import Path
from zipfile import ZIP_DEFLATED, ZipFile, ZipInfo

here = Path(__file__).resolve().parent
repo = here.parents[1]
checker = 'Twilight60-Check.html'
sync = 'Twilight60-Sync.json'
guide = 'ワープパイプの使い方.txt'
delta = 'Twilight60-2.12.0-to-2.13.0-WarpPipes.zip'


def sha(data):
    return hashlib.sha256(data).hexdigest()


def windows_text(path):
    return path.read_text('utf-8-sig').replace('\n', '\r\n').encode('utf-8-sig')


def build(source):
    changes = json.loads((here / 'changes.json').read_bytes())
    new = changes['install']
    if sha(source.read_bytes()) != 'd82ce4032a9acb65aa92bcd0f924903b79104d1430e4dfb93366d052878eab2d':
        raise ValueError('Use the original Twilight60-2.11.0-to-2.12.0-TrailDogs.zip')
    with ZipFile(source) as z:
        previous = json.loads(z.read(sync))
        page = z.read(checker).decode()
    mods = previous['modsSHA256'].copy()
    expected = re.search(r'const expected=(\{[^\n]+\});', page)[1]
    if previous['version'] != changes['from'] or len(mods) != 54 or json.loads(expected) != mods:
        raise ValueError('Base manifest and checker must agree on all 54 mods')
    jar = (repo / 'WarpPipes/out' / new['file']).read_bytes()
    if sha(jar) != new['sha256'] or new['file'] in mods:
        raise ValueError('Expected the released Warp Pipes 1.0.0 build as a new mod')
    mods[new['file']] = new['sha256']
    mods = dict(sorted(mods.items()))
    current = dict(previous, version=changes['to'], base='v' + changes['from'], total=len(mods),
                   added=[new['file']], updated={}, modsSHA256=mods)
    page = page.replace(expected, json.dumps(mods, ensure_ascii=False))
    page = page.replace('v2.12.0', 'v2.13.0').replace('54個', '55個').replace('0 / 54', '0 / 55')
    page = page.replace('<span>IC2 Nostalgia</span>', '<span>IC2 Nostalgia</span><span>Warp Pipes 1.0.0</span>')
    files = {
        'mods/' + new['file']: jar,
        checker: page.encode(),
        guide: windows_text(repo / 'WarpPipes' / guide),
        sync: (json.dumps(current, ensure_ascii=False, indent=2) + '\n').encode(),
        '更新手順.txt': windows_text(here / '更新手順.txt'),
        'changes.json': (here / 'changes.json').read_text('utf-8').encode(),
    }
    out = repo / 'dist' / changes['to']
    out.mkdir(exist_ok=True, parents=True)
    with ZipFile(out / delta, 'w') as z:
        for name, blob in files.items():
            z.writestr(ZipInfo(name, (2026, 12, 26, 0, 0, 0)), blob, compress_type=ZIP_DEFLATED)
    (out / checker).write_bytes(files[checker])
    sums = ''.join(f'{sha((out / name).read_bytes())}  {name}\n' for name in (delta, checker))
    (out / 'SHA256SUMS.txt').write_bytes(sums.encode())
    print(sums, end='')


if __name__ == '__main__':
    if len(sys.argv) != 2:
        raise SystemExit('Usage: python updates/2.13.0/pack.py Twilight60-2.11.0-to-2.12.0-TrailDogs.zip')
    build(Path(sys.argv[1]))
