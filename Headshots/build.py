"""Build the Twilight60 add-on against a local NeoForge installation. No downloads."""
from pathlib import Path
from zipfile import ZipFile, ZipInfo, ZIP_DEFLATED
import argparse
import hashlib
import json
import os
import subprocess
import tempfile

ROOT = Path(__file__).resolve().parent
NAME = 'twilight-headshots-1.0.0-mc1.21.1.jar'
PB = '8226aac6c3035d20e8d17570c863f69e78746174f88764d866c7897e80ce05e0'


def classpath(mc, mods, temp):
    libs = mc / 'libraries'
    nf = libs / 'net/neoforged/neoforge/21.1.268'
    universal = nf / 'neoforge-21.1.268-universal.jar'
    with ZipFile(universal) as z:
        extras = temp / 'mixinextras.jar'
        extras.write_bytes(z.read('META-INF/jarjar/mixinextras-neoforge-0.5.5.jar'))
    pb = mods / 'pointblank-neoforge-1.21-1.11.1.jar'
    if hashlib.sha256(pb.read_bytes()).hexdigest() != PB:
        raise ValueError('Expected Point Blank 1.11.1 for NeoForge')
    cp = [universal, nf / 'neoforge-21.1.268-client.jar',
          libs / 'net/minecraft/client/1.21.1-20240808.144430/client-1.21.1-20240808.144430-srg.jar',
          extras, pb, mods / 'geckolib-neoforge-1.21.1-4.8.3.jar']
    for file in cp:
        if not file.is_file():
            raise FileNotFoundError(file)
    for version in ['neoforge-21.1.268', '1.21.1']:
        info = mc / 'versions' / version / (version + '.json')
        for lib in json.loads(info.read_bytes())['libraries']:
            relative = lib.get('downloads', {}).get('artifact', {}).get('path')
            if relative and (libs / relative).is_file() and 'natives-' not in relative:
                cp.append(libs / relative)
    return list(dict.fromkeys(cp))


def build(mc, mods, javac):
    source = ROOT / 'src/main'
    out = ROOT / 'out'
    out.mkdir(exist_ok=True)
    with tempfile.TemporaryDirectory(dir=out) as tmp:
        tmp = Path(tmp)
        classes = tmp / 'classes'
        classes.mkdir()
        args = ['-proc:none', '--release', '21', '-encoding', 'UTF-8', '-d', str(classes), '-cp',
                os.pathsep.join(map(str, classpath(mc.resolve(), mods.resolve(), tmp))),
                *map(str, sorted((source / 'java').rglob('*.java')))]
        params = tmp / 'compile.args'
        params.write_text('\n'.join('"'+s.replace(chr(92), '/')+'"' for s in args), encoding='utf-8')
        subprocess.run([javac, '-J-Dfile.encoding=UTF-8', '@'+str(params)], check=True)
        dest = tmp / NAME
        with ZipFile(dest, 'w') as z:
            for folder in (source / 'resources', classes):
                for f in sorted(folder.rglob('*')):
                    if f.is_file():
                        name = f.relative_to(folder).as_posix()
                        info = ZipInfo(name, (2026, 12, 25, 0, 0, 0))
                        z.writestr(info, f.read_bytes(), compress_type=ZIP_DEFLATED)
        with ZipFile(dest) as z:
            if z.testzip() or len(z.namelist()) != 4:
                raise ValueError('Unexpected payload')
        dest.replace(out / NAME)
    print(hashlib.sha256((out / NAME).read_bytes()).hexdigest(), NAME)


if __name__ == '__main__':
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--minecraft', type=Path, required=True)
    p.add_argument('--mods', type=Path, required=True)
    p.add_argument('--javac', default='javac')
    args = p.parse_args()
    build(args.minecraft, args.mods, args.javac)
