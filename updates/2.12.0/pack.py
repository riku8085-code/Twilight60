"""Build the single-mod patch from the v2.11.0 release and a local Trail Dogs build."""
from pathlib import Path
from zipfile import ZipFile, ZipInfo, ZIP_DEFLATED
import hashlib, json, re, sys

here = Path(__file__).resolve().parent
repo = here.parents[1]
out = repo / 'dist/2.12.0'
out.mkdir(exist_ok=True, parents=True)
if len(sys.argv) != 2:
    raise SystemExit('Usage: python updates/2.12.0/pack.py Twilight60-2.10.0-to-2.11.0-TrailDogs.zip')
source = Path(sys.argv[1])
changes = json.loads((here / 'changes.json').read_bytes())
old, new = changes['remove'], changes['install']
checker = 'Twilight60-Check.html'
sync = 'Twilight60-Sync.json'
guide = '犬種と出現場所.txt'
traits = '12犬種の特性.md'
delta = 'Twilight60-2.11.0-to-2.12.0-TrailDogs.zip'

def sha(data):
    return hashlib.sha256(data).hexdigest()

def text(path):
    return path.read_text('utf-8-sig').replace('\n','\r\n').encode('utf-8-sig')

if sha(source.read_bytes()) != 'be815a02f910ea2f2a33bbd7708f1231763d8bd55fcad0a2bc6597dbf92e75cf':
    raise ValueError('Expected the original v2.11.0 Twilight60-2.10.0-to-2.11.0-TrailDogs.zip')
with ZipFile(source) as z:
    previous = json.loads(z.read(sync))
    page = z.read(checker).decode()
    assert sha(z.read('mods/'+old['file'])) == old['sha256']
jar = (repo/'TrailDogs/out'/new['file']).read_bytes()
if sha(jar) != new['sha256']:
    raise ValueError('Trail Dogs build differs from release')
mods = previous['modsSHA256'].copy()
assert len(previous['configSHA256']) == 9 and previous['neoForge'] == '21.1.268'
assert previous['minecraft'] == '1.21.1' and previous['java'] == 21
assert len(mods) == 54 and previous['version'] == changes['from']
assert mods[old['file']] == old['sha256'] and new['file'] not in mods
del mods[old['file']]
mods[new['file']] = new['sha256']
mods = dict(sorted(mods.items()))
current = dict(previous, version=changes['to'], base='v'+changes['from'], added=[],
               updated={old['file']:new['file']}, modsSHA256=mods)
expected = re.search(r'const expected=(\{[^\n]+\});',page)[1]
assert 'v2.11.0' in page and 'Trail Dogs 1.2.0' in page
assert json.loads(expected) == previous['modsSHA256']
page = page.replace(expected,json.dumps(mods,ensure_ascii=False))
page = page.replace('v2.11.0','v2.12.0').replace('Trail Dogs 1.2.0','Trail Dogs 1.6.1')
files = {'mods/'+new['file']:jar, checker:page.encode(), guide:text(repo/'TrailDogs'/guide),
         traits:(repo/'TrailDogs'/traits).read_text('utf-8').encode(),
         sync:(json.dumps(current,ensure_ascii=False,indent=2)+'\n').encode(),
         '更新手順.txt':text(here/'更新手順.txt'), 'changes.json':(here/'changes.json').read_text('utf-8').encode()}
with ZipFile(out/delta,'w') as z:
    for name, blob in files.items():
        z.writestr(ZipInfo(name,(2026,12,26,0,0,0)),blob,compress_type=ZIP_DEFLATED)
(out/checker).write_bytes(files[checker])
(out/'SHA256SUMS.txt').write_bytes(''.join(f'{sha((out/n).read_bytes())}  {n}\n' for n in (delta,checker)).encode())
