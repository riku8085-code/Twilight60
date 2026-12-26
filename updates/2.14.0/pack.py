"""Build the v2.14.0 release from the published v2.13.0 patch and two local builds."""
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
delta = 'Twilight60-2.13.0-to-2.14.0.zip'
base_hash = '9a5f01f2dea022768ed46973e796f38d8602aa8866be2c833fad62ebf1f3ee1b'


def sha(data):
    return hashlib.sha256(data).hexdigest()


def build(source):
    if sha(source.read_bytes()) != base_hash:
        raise ValueError('Expected the original Twilight60-2.12.0-to-2.13.0-WarpPipes.zip')
    with ZipFile(source) as z:
        previous = json.loads(z.read(sync))
        page = z.read(checker).decode()
    changes = json.loads((here / 'changes.json').read_bytes())
    mods = previous['modsSHA256'].copy()
    expected = re.search(r'const expected=(\{[^\n]+\});', page)[1]
    if previous['version'] != changes['from'] or len(mods) != 55 or json.loads(expected) != mods:
        raise ValueError('The v2.13.0 checker must match the original 55 mods')
    old = changes['remove']
    replacement, addition = changes['install']
    if mods.pop(old['file']) != old['sha256']:
        raise ValueError('Invalid Trail Dogs 1.6.1 baseline')
    files = {}
    for project, item in [('TrailDogs', replacement), ('FrontDrops', addition)]:
        name = item['file']
        jar = (repo / project / 'out' / name).read_bytes()
        if name in mods or sha(jar) != item['sha256']:
            raise ValueError(f'Unexpected build or duplicate file: {name}')
        files['mods/' + name] = jar
        mods[name] = item['sha256']
    mods = dict(sorted(mods.items()))
    current = dict(previous, version=changes['to'], base='v' + changes['from'], total=len(mods),
                   added=[addition['file']], updated={old['file']: replacement['file']}, modsSHA256=mods)
    page = page.replace(expected, json.dumps(mods, ensure_ascii=False))
    page = page.replace('v2.13.0', 'v2.14.0').replace('55個', '56個').replace('0 / 55', '0 / 56')
    page = page.replace('Trail Dogs 1.6.1', 'Trail Dogs 1.8.0')
    page = page.replace('<span>Warp Pipes 1.0.0</span>', '<span>Warp Pipes 1.0.0</span><span>Front Drops 1.0.0</span>')
    files[checker] = page.encode()
    files[sync] = (json.dumps(current, ensure_ascii=False, indent=2) + '\n').encode()
    for path in [here / '更新手順.txt', here / 'changes.json', repo / 'TrailDogs/犬種と出現場所.txt',
                 repo / 'TrailDogs/14犬種の特性.md', repo / 'FrontDrops/一括破壊の使い方.txt']:
        content = path.read_text('utf-8-sig')
        files[path.name] = content.replace('\n', '\r\n').encode('utf-8-sig') if path.suffix == '.txt' else content.encode()
    out = repo / 'dist' / changes['to']
    out.mkdir(parents=True, exist_ok=True)
    with ZipFile(out / delta, 'w') as z:
        for name, data in files.items():
            z.writestr(ZipInfo(name, (2026, 12, 26, 0, 0, 0)), data, compress_type=ZIP_DEFLATED)
    (out / checker).write_bytes(files[checker])
    sums = ''.join(f'{sha((out / name).read_bytes())}  {name}\n' for name in (delta, checker))
    (out / 'SHA256SUMS.txt').write_bytes(sums.encode())
    print(sums, end='')


if __name__ == '__main__':
    if len(sys.argv) != 2:
        raise SystemExit('Usage: python updates/2.14.0/pack.py Twilight60-2.12.0-to-2.13.0-WarpPipes.zip')
    build(Path(sys.argv[1]))
