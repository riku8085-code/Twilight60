"""Build Twilight Flight for the Twilight60 BuildCraft profile. No network or launcher access."""
import sys, argparse, tempfile, subprocess, zipfile, os, json, hashlib
from pathlib import Path

base=Path(__file__).resolve().parent
work=base/'.build'
parser=argparse.ArgumentParser()
parser.add_argument('--mc',type=Path,default=work/'mc')
parser.add_argument('--jdk',type=Path,default=work/'jdk')
parser.add_argument('--mods',type=Path,required=True)
args=parser.parse_args()
mc=args.mc.resolve()
libs=mc/'libraries'
out=base/'out'
out.mkdir(exist_ok=True)
work.mkdir(exist_ok=True)
cp=[libs/'net/neoforged/neoforge/21.1.268/neoforge-21.1.268-client.jar',libs/'net/neoforged/neoforge/21.1.268/neoforge-21.1.268-universal.jar',libs/'net/minecraft/client/1.21.1-20240808.144430/client-1.21.1-20240808.144430-srg.jar']
for v in ['neoforge-21.1.268','1.21.1']:
    for entry in json.loads((mc/'versions'/v/(v+'.json')).read_bytes())['libraries']:
        f=libs/entry['downloads']['artifact']['path']
        if f.is_file() and f not in cp and 'natives-' not in f.name:cp.append(f)
def compile_jar(project,jar,more=[]):
    src=base/project
    with tempfile.TemporaryDirectory(dir=work) as tmp:
        sources=sorted((src/'java').rglob('*.java'))
        cmd=[str(args.jdk/'bin'/('javac.exe' if os.name=='nt' else 'javac')),'-proc:none','--release','21','-encoding','UTF-8','-d',tmp,'-cp',os.pathsep.join(map(str,cp+list(more))),*map(str,sources)]
        cmd[1:1]=['-J-Duser.language=en','-J-Dfile.encoding=UTF-8']
        status=subprocess.run(cmd)
        if status.returncode:raise SystemExit(status.returncode)
        with zipfile.ZipFile(jar,'w') as z:
            for d in [Path(tmp),src/'resources']:
                for f in sorted(d.rglob('*')):
                    if f.is_file():z.writestr(zipfile.ZipInfo(f.relative_to(d).as_posix(),(2026,1,1,0,0,0)),f.read_bytes(),compress_type=zipfile.ZIP_DEFLATED)
    print(jar.name,jar.stat().st_size,hashlib.sha256(jar.read_bytes()).hexdigest())


deps=args.mods
for glob,checksum in [('immersive','320ba8991dacfe5e0f67f191066f69b270f8a82ee3be69e15074bc3c4fe02a93'),('man_of','1d38611a0830fef982dd1718e50a7b820329c1ab49e4dec1492a359758a2f622')]:
    dep=next(deps.glob(glob+'*.jar'))
    assert hashlib.sha256(dep.read_bytes()).hexdigest()==checksum
    cp.append(dep)
cp.append(args.mods/'DoggyTalentsNext-1.21.1-1.19.0.jar')
subprocess.run(['node',str(base/'model'/'bake.cjs')],check=True)
jar=out/'twilight-flight-1.2.0-neoforge-1.21.1.jar'
compile_jar('main',jar)
