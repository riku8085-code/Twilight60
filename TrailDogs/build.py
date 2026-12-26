"""Offline Java 21 build for Trail Dogs and the optional Jade tooltip integration."""
import argparse, hashlib, json, os, shutil, struct, subprocess, tempfile, zipfile
from pathlib import Path

VERSION='1.8.0'
# Apply each row's multiplier once to the sizes shipped in 1.4.0.
BASELINE=1.25
TOP_ROW=('schnauzer','beagle','shiba','border_collie','husky','samoyed','dachshund')
BOTTOM_ROW=('golden','shepherd','giant_schnauzer','doberman','tosa','borzoi','wolfdog')
SIZE_CHANGE={**dict.fromkeys(TOP_ROW,1.25), **dict.fromkeys(BOTTOM_ROW,1.10)}
DTN='DoggyTalentsNext-1.21.1-1.19.0.jar'
DTN_SHA256='2ce6753c4fd9d1e0a0ab725503f26bbe2c78b1b60677be991a35eab64e43d7e1'
def shoulder(mesh):
    # The first rigid section is the rib cage, excluding the neck, ears, and tail.
    # MC model Y points down. Paws are at 24/16 in a standing pose.
    data = mesh.read_bytes()
    assert data[:4]==b'TD12'
    quads = sum(struct.unpack_from('>HH',data,16))
    ys = [struct.unpack_from('>f',data,20+66*i+22+12*j)[0] for i in range(quads) for j in range(4)]
    high = 1.5-min(ys)
    if not .4<high<1.3: raise ValueError(mesh)
    return high

def assign_scale(main):
    assets=main/'resources/assets/traildogs'
    src=main/'java/dev/traildogs'
    heights = json.loads((base/'art/heights.json').read_bytes())
    skins=json.loads((assets/'skins.json').read_bytes())['dog_skins']
    assert len(TOP_ROW)==len(BOTTOM_ROW)==7 and set(SIZE_CHANGE)==set(heights)
    assert len(heights)==14 and len(skins)==3*len(heights) and {s['use_model'].split(':')[1] for s in skins}=={f.stem for f in (assets/'models').glob('*.mesh')}
    assert shoulder(assets/'models/giant_schnauzer.mesh')==shoulder(assets/'models/giant_schnauzer_gray.mesh')
    cases=[]
    for breed,(male,female) in heights.items():
        reference_cm = 100 * shoulder(assets/'models'/(breed+'.mesh'))
        # DTN's model-wide default also scales the collar and shadow. The sex
        # ratio in setupAnim divides by that default, so apply the multiplier once.
        ratio=BASELINE*SIZE_CHANGE[breed]
        male *= ratio
        female *= ratio
        factors = [round(v / reference_cm,8) for v in (male,female,(male+female)/2)]
        assert all(.3 < x < 1.5 for x in factors)
        a,b,c = (f'{x:.8f}f' for x in factors)
        expr = a if a==b else f'sex == DogGender.MALE ? {a} : sex == DogGender.FEMALE ? {b} : {c}'
        cases.append(f'            case {breed.upper()} -> {expr};')
        print(f'{breed} {reference_cm:.2f} cm -> {male} / {female} cm')
    (src/'LifeSize.java').write_text("""package dev.traildogs;
import doggytalents.api.feature.DogGender;

// Generated once from the standing mesh. Keep the same scale through all poses.
final class LifeSize {
    static float factor(Breed breed, DogGender sex) {
        return switch (breed) {
""" + '\n'.join(cases) + """
        };
    }
}
""",encoding='utf-8')

base=Path(__file__).resolve().parent
work=base/'.build'
parser=argparse.ArgumentParser()
parser.add_argument('--mc',type=Path,required=True,help='Minecraft root with libraries and versions')
parser.add_argument('--jdk',type=Path,required=True)
parser.add_argument('--mods',type=Path,required=True,help='Directory containing Doggy Talents Next')
parser.add_argument('--qa',action='store_true',help='Also compile the isolated demo probe')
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
def compile_jar(project,jar,more=()):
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
                    if not f.is_file():
                        continue
                    key=f.relative_to(d).as_posix()
                    content=f.read_bytes()
                    if key=='META-INF/neoforge.mods.toml':
                        # Match the shipped JAR on both LF and CRLF checkouts.
                        content=content.replace(b'\r\n',b'\n').replace(b'\n',b'\r\n')
                    z.writestr(zipfile.ZipInfo(key,(2026,1,1,0,0,0)),content,compress_type=zipfile.ZIP_DEFLATED)
    print(jar.name,jar.stat().st_size,hashlib.sha256(jar.read_bytes()).hexdigest())


dependency=args.mods.resolve()/DTN
jade=args.mods.resolve()/'Jade-1.21.1-NeoForge-15.10.5.jar'
if hashlib.sha256(jade.read_bytes()).hexdigest()!='067bb4b007e1d6f6b79f0afe99c91252aa825472b99a76d33a60d24442f9e92d':
    raise ValueError('Wrong Jade dependency')
if hashlib.sha256(dependency.read_bytes()).hexdigest()!=DTN_SHA256:
    raise ValueError('Wrong dependency '+DTN)
main=work/'main'
shutil.copytree(base/'src',main,dirs_exist_ok=True)
subprocess.run(['node',str(base/'art/bake.cjs')],check=True,cwd=base)
assign_scale(main)
jar=out/f'trail-dogs-{VERSION}-neoforge-1.21.1.jar'
compile_jar(main,jar,[dependency,jade])
if args.qa:
    compile_jar('qa',work/'trailprobe.jar',[jar,dependency,jade,args.mods.resolve()/'dog-moods-1.0.0-neoforge-1.21.1.jar'])
