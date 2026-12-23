"""Publishable, offline build of the client import and SHA-256 comparison page."""
from html import escape
from pathlib import Path
from zipfile import ZipFile, ZipInfo, ZIP_DEFLATED
import hashlib, json, re, shutil

ROOT = Path(__file__).resolve().parent
PACK = ROOT/'pack'
OUTPUT = ROOT/'dist'
VERSION = '2.8.0'
DOG = 'trail-dogs-1.1.0-neoforge-1.21.1.jar'
ZIP = f'Twilight60-{VERSION}-CurseForge.zip'
CHECK = 'Twilight60-Check.html'
LOCK = json.loads((PACK/'files.lock.json').read_bytes())
MODS = {row['file']: row['sha256'] for row in LOCK if row['file'].endswith('.jar')}
REMOTE = [row for row in LOCK if 'projectID' in row]
LOCAL = [row for row in LOCK if 'projectID' not in row]

def sha(data):
    return hashlib.sha256(data).hexdigest()

def expect(condition, why):
    if not condition:
        raise ValueError(why)

def assemble():
    expect(len(REMOTE)==38 and len(LOCAL)==8 and len(MODS)==45 and len(set(MODS.values()))==len(MODS), 'Check lock file')
    expect(len({r['projectID'] for r in REMOTE})==len(REMOTE), 'Duplicate CurseForge project')
    for row in LOCK:
        expect(re.fullmatch(r'[\w. +\-]+',row['file']) and re.fullmatch('[0-9a-f]{64}',row['sha256']), 'Invalid name/hash')
    expect(all(r['url'].startswith('https://www.curseforge.com/minecraft/') for r in REMOTE), 'Invalid URL')
    manifest = {
        'minecraft': {'version':'1.21.1','modLoaders':[{'id':'neoforge-21.1.268','primary':True}],'recommendedRam':5120},
        'manifestType':'minecraftModpack','manifestVersion':1,'name':'Twilight60',
        'version':VERSION,'author':'Twilight60','overrides':'overrides',
        'files':[dict(projectID=r['projectID'],fileID=r['fileID'],required=True) for r in REMOTE]
    }
    OUTPUT.mkdir(exist_ok=True)
    data = {'manifest.json':(json.dumps(manifest,indent=2)+'\n').encode(),'overrides/pointblank/':b''}
    listing = ['<!doctype html><meta charset="utf-8"><title>Twilight60 '+VERSION+'</title><ul>']
    for row in REMOTE:
        listing.append('<li><a href="'+escape(row['url'])+'">'+escape(row['file'])+'</a></li>')
    listing.append('</ul>')
    data['modlist.html']='\n'.join(listing).encode()
    # Read only the local mods from the lock file. Downloaded mods stay on CurseForge.
    for item in LOCAL:
        name=item['file']
        path=ROOT/'TrailDogs/out'/name if name==DOG else PACK/'overrides/mods'/name
        content=path.read_bytes()
        expect(sha(content)==MODS[name], 'Mismatched JAR: '+name)
        with ZipFile(path) as archive:
            expect(not archive.testzip() and not any('trailprobe' in key for key in archive.namelist()),name)
        data['overrides/mods/'+name]=content
    for name in (PACK/'settings.txt').read_text(encoding='utf-8').splitlines():
        expect(name.startswith(('config/','schematics/','journeymap/config/')) or name=='options.txt',name)
        expect('..' not in name and '\\' not in name,name)
        data['overrides/'+name]=(PACK/'overrides'/name).read_bytes()
    html=(PACK/'check.template.html').read_text(encoding='utf-8')
    expect(html.count('__FILES__')==1 and '__VERSION__' in html,'Missing checker placeholders')
    payload=json.dumps(MODS,sort_keys=True,ensure_ascii=True).replace('<',r'\u003c')
    page=html.replace('__FILES__',payload).replace('__VERSION__',VERSION).replace('__COUNT__',str(len(MODS))).encode('utf-8')
    (OUTPUT/CHECK).write_bytes(page)
    data['overrides/'+CHECK]=page
    with ZipFile(OUTPUT/ZIP,'w') as out:
        for key,content in sorted(data.items()):
            out.writestr(ZipInfo(key,(2026,1,1,0,0,0)),content,compress_type=ZIP_DEFLATED)
    with ZipFile(OUTPUT/ZIP) as final:
        expect(final.testzip() is None and set(final.namelist())==set(data),'Corrupt client pack')
    shutil.copyfile(ROOT/'TrailDogs/out'/DOG,OUTPUT/DOG)
    sums=''.join(f'{sha((OUTPUT/file).read_bytes())}  {file}\n' for file in (ZIP,DOG,CHECK))
    (OUTPUT/'SHA256SUMS.txt').write_bytes(sums.encode())
    print(sums,end='')

if __name__=='__main__':
    assemble()
