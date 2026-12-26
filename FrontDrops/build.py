"""Build Front Drops for Twilight60. No network or launcher access."""
import sys, argparse, tempfile, subprocess, zipfile, os, json, hashlib
from pathlib import Path

base=Path(__file__).resolve().parent
work=base/'.build'
parser=argparse.ArgumentParser()
parser.add_argument('--mc',type=Path,default=work/'mc')
parser.add_argument('--jdk',type=Path,default=work/'jdk')
parser.add_argument('--qa',action='store_true')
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



deps=[]
for name,digest in [
    ('1.21.1-neoForge-mod_CutAllSMP_v2.5.2.jar','a3eea9ecaf501f43d24ea3c4494b3ce8cb35f9fe6d401f339782cad4c2ef53ed'),
    ('1.21.1-neoForge-mod_MineAllSMP_v2.6.6.jar','9f6acdca35bf26dace3403c1ba0b58794dff8a384a7cb679467b942114cade00')]:
    f=args.mods/name
    if hashlib.sha256(f.read_bytes()).hexdigest()!=digest:raise ValueError('Unexpected version of '+name)
    deps.append(f)
jar=out/'front-drops-1.0.0-neoforge-1.21.1.jar'
compile_jar('main',jar,deps)
if args.qa:compile_jar('qa',work/'frontprobe.jar',[jar,*deps])
