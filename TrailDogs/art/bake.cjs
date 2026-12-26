// Offline mesh compiler. No downloaded assets or run-time JS dependencies.
const fs=require('node:fs'), path=require('node:path'), zlib=require('node:zlib');
const {createHash}=require('node:crypto');
const make=require('./sculpt.cjs').sculpt;
const {profiles}=require('./field.cjs');
const coats=require('./coats.cjs');
function paint(id,o,palette){
 if(!palette||profiles[id]||o.group==='collar'||o.group==='tongue'||o.group.startsWith('eye')||o.nose)return o.color;
 const r=o.color>>16,g=o.color>>8&255,b=o.color&255;
 if((o.group==='head'||o.group==='jaw')&&['4d2923','201c20','2b2024','3f2124','352225'].includes(o.color.toString(16)))return o.color;
 let v=(r*.28+g*.56+b*.16)/255;
 if(id==='samoyed')v=(v-.69)*2.77;
 if(id==='doberman'&&r>g*1.3&&r>80)return o.color;
 if(id==='tosa'&&palette[0]===0x422519){
    const [x,y,z]=o.b.slice(9);
    if(Math.sin(z*2.21+x*.42-y*.69)>.21)v*=.38;
 }
 const levels={golden:[.23,.65,1],shepherd:[.06,.45,.89],schnauzer:[.19,.46,.94],
     giant_schnauzer:[.065,.155,.52],tosa:[.13,.35,.65],doberman:[.05,.154,.58],samoyed:[0,.46,.9]};
 const a=levels[id],i=v<a[1]?0:1,t=Math.min(1,Math.max(0,(v-a[i])/(a[i+1]-a[i])));
 const ch=n=>Math.round(((palette[i]>>n)&255)*(1-t)+((palette[i+1]>>n)&255)*t);
 return ch(16)<<16|ch(8)<<8|ch(0);
}
const {vec,pos,I,joint,state}=require('./rig.cjs');
const root=path.resolve(__dirname,'../.build/main');
function write(p,data){
  const file=path.join(root,p);
  fs.mkdirSync(path.dirname(file),{recursive:true});
  fs.writeFileSync(file,data);
}
const breeds={
 golden:   ['ゴールデンレトリバー','Golden Retriever','168980','e8a753',1,'plains'],
 shepherd: ['ジャーマンシェパード','German Shepherd','b13e35','bb773c',1.015,'forest taiga old_growth_pine_taiga old_growth_spruce_taiga windswept_forest'],
 schnauzer:['ミニチュア・シュナウザー','Miniature Schnauzer','3559a4','737980',.744,'flower_forest'],
 samoyed:  ['サモエド','Samoyed','2f92bd','f3f0ea',.945,'snowy_plains grove snowy_slopes ice_spikes'],
 tosa:     ['土佐犬','Tosa Inu','732b37','a85530',1.105,'bamboo_jungle jungle'],
 doberman: ['ドーベルマン','Doberman','ad7035','282833',1.012,'savanna savanna_plateau windswept_savanna sparse_jungle'],
 giant_schnauzer:['ジャイアント・シュナウザー','Giant Schnauzer','ab4832','303641',1,'windswept_hills windswept_gravelly_hills'],
 shiba:['柴犬','Shiba Inu','af3930','de782f',.84,'cherry_grove'],
 borzoi:['ボルゾイ','Borzoi','2c7087','ce9b61',1.10,'sunflower_plains'],
 beagle:['ビーグル','Beagle','2b8764','a65824',.83,'birch_forest old_growth_birch_forest'],
 border_collie:['ボーダーコリー','Border Collie','b12e3d','22222a',.96,'meadow'],
 husky:['シベリアンハスキー','Siberian Husky','365b96','596372',1,'snowy_taiga'],
 dachshund:['ミニチュアダックスフンド','Miniature Dachshund','158778','282224',.83,'swamp'],
 wolfdog:['ウルフドッグ','Wolfdog','8d2e32','807971',1.04,'dark_forest stony_peaks']
};
const sections=['trunk','ruff','collar','head','jaw','eye-1','eye1','ear-1','ear1','tail','front-1','front1','back-1','back1'];
function section(g){
 if(g.startsWith('ear-tip'))return 'ear'+g.slice(7);
 if(g.startsWith('plume'))return 'tail';
 return g.replace(/^(shoulder|foreleg|paw)/,'front').replace('haunch','back');
}
function art(id,mode,gray=false,palette=null) {
 const sit=mode===1,rest=mode===2,def=breeds[id],unit=.057*def[4];
 state.gear.golden.color='#'+def[2];
 const a=make(id,sit,gray,rest,palette);
 // Reuse the seated hocks and grounded tail when resting on the belly.
 if(rest){
   const bent=make(id,true,gray,false,palette).filter(o=>/^(haunch|plume)/.test(o.group));
   for(let i=a.length-1;i>=0;i--)if(/^(haunch|plume)/.test(a[i].group))a.splice(i,1);
   a.push(...bent);
 }
 const names=[...sections,'brow-1','brow1','tongue'];
 const groups=names.map(()=>[]);
 const defaultCollar=state.gear.golden.color;
 const parts=a.filter(o=>o.group==='collar');
 state.gear.golden.color='#000000';
 const night=make(id,sit).filter(o=>o.group==='collar');
 state.gear.golden.color='#ffffff';
 const day=make(id,sit).filter(o=>o.group==='collar');
 state.gear.golden.color=defaultCollar;
 for(let i=0;i<parts.length;i++)if(day[i].color!==night[i].color)
   parts[i].dye=[night[i].color&255,day[i].color&255];
 const r=a.rig;
 const headY=r?r.hy:sit?16.57:17.02,headZ=r?r.hz:sit?3.79:8.71;
 const sleepHeight=r?(id.endsWith('schnauzer')?6.32:id==='dachshund'?6.43:id==='tosa'?5.84:5.54):5.51;
 const armY=r?r.sy:8.86;
 for(const o of a){
    const sec=section(o.group),bucket=names.indexOf(sec);
    if(bucket<0||![...o.b,...o.size,o.color].every(Number.isFinite))throw Error(o.group);
    if(rest && sec==='jaw' && (o.color>>16)>165 && ((o.color>>8)&255)<165)continue;
    if(rest){
       const b=o.b;
       if(sec==='tail'||sec.startsWith('back'))b[11]-=id==='dachshund'?2.69:3.25;
       if(sec==='trunk'){b[10]=4.12+(b[10]-(r?(r.yf+r.hyb+2.29)/2:10.31))*.82;o.size[1]*=.82}
       if(sec==='ruff'||sec==='collar'){b[10]=4.25+(b[10]-(r?r.yf+.69:11.5))*.62;b[11]-=1.32;o.size[1]*=.67}
       if(sec.startsWith('front')){
         const foot=o.group.startsWith('paw');
         if(foot){b[11]+=7.37+(armY-8.86)*.985;b[9]*=1.21}
         else {
            const f=joint(I,0,2.43,5.45,-1.433);
            o.b=[...vec(f,...b.slice(0,3)),...vec(f,...b.slice(3,6)),...vec(f,...b.slice(6,9)),...pos(f,b[9]*1.21,b[10]-armY,b[11]-6.08)];
            o.size[2]*=.87;
         }
       }
       if((bucket>=3&&bucket<=8)||bucket>=14){b[10]-=r?headY-sleepHeight:11.51;b[11]+=1.06}
    }
    groups[bucket].push(o);
 }
 const point=([x,y,z])=>[x*unit,1.5-y*unit,-z*unit];
 const hy=rest?sleepHeight:headY,hz=rest?headZ+1.06:headZ;
 const pivots=[[0,10,0],[0,10,6],[0,11.6,7],[0,hy,hz],[0,hy-2.49,hz+3.60],
  ...[5,6].map(i=>groups[i][0].b.slice(9)),[-3.6,hy+2.17,hz-.45],[3.6,hy+2.17,hz-.45],
  rest?[-1.51,3.91,-8.19]:sit?[-1.51,3.91,-4.94]:[0,11.09,-7.15],
  [-2.37,8.858,sit?2.62:6.08],[2.37,8.858,sit?2.62:6.08],[-2.38,7.35,-5.86],[2.38,7.35,-5.86]];
 if(r){
   pivots[4]=[r.jaw[0],r.jaw[1]+hy-r.hy,r.jaw[2]+hz-r.hz];
   if(!rest)pivots[9]=r.tailBase;
   if(rest && id==='dachshund')pivots[9]=[-1.51,3.91,-12.26];
   pivots[10]=[-r.xx,r.sy,r.zf];pivots[11]=[r.xx,r.sy,r.zf];
   pivots[12]=[-r.hh,r.hyb,r.hzb];pivots[13]=[r.hh,r.hyb,r.hzb];
   if(groups.some(g=>g.length===0)||a.some(o=>o.size.some(d=>!Number.isFinite(d)||d<=0)))
      throw Error('Invalid geometry '+id+' '+mode);
 }
 pivots.push(...[14,15,16].map(i=>groups[i][0].b.slice(9)));
 pivots[16][1]+=.5;
 if(profiles[id]){
   const [w,y,z]=profiles[id].hinge;
   for(const s of [-1,1])pivots[s<0?7:8]=[s*w,hy+y,hz+z];
 }else if(id.endsWith('schnauzer')){
   pivots[7]=[-3.17,hy+2.52,hz+.9];
   pivots[8]=[3.17,hy+2.52,hz+.9];
 }else if(['shepherd','samoyed','doberman'].includes(id)){
   const [w,y]=id==='shepherd'?[2.77,2.09]:id==='samoyed'?[3.04,2.31]:[2.27,1.94];
   for(const s of [-1,1])pivots[s<0?7:8]=[s*w,hy+y,hz-.54];
 }else{
   const [w,y,z]=id==='golden'?[3.68,2.21,-.19]:[4.14,2.06,-.34];
   for(const s of [-1,1])pivots[s<0?7:8]=[s*w,hy+y,hz+z];
 }
 // Remove a quad only when a single rigid neighbour covers all its corners.
 // Small details are drawn up close and culled separately at distance.
 return groups.map((boxes,i)=>{
    let near=[],detail=[];
    for(const o of boxes) {
       const isDetail=Math.max(...o.size)<1.28||Math.min(...o.size)<.13;
       const lod=isDetail&&i!==5&&i!==6;
       const neighbours=boxes.filter(e=>e!==o&&(lod||!(Math.max(...e.size)<1.28||Math.min(...e.size)<.13))
          && Math.hypot(...[0,1,2].map(k=>o.b[k+9]-e.b[k+9])) < .51*(Math.hypot(...o.size)+Math.hypot(...e.size)));
       for(let axis=0;axis<3;axis++)for(const side of [-1,1]){
         const n=[0,0,0];n[axis]=side;
         const [nx,ny,nz]=vec(o.b,...n);
         const corners=[[-1,-1],[1,-1],[1,1],[-1,1]].map(([u,v])=>{
            const p=[...n];p[(axis+1)%3]=u*side;p[(axis+2)%3]=v;
            return pos(o.b,...p.map((x,k)=>x*o.size[k]/2));
         });
         if(neighbours.some(e=>corners.every(c=>{
            const b=e.b,x=c[0]-b[9],y=c[1]-b[10],z=c[2]-b[11];
            for(let j=0;j<9;j+=3)if(Math.abs(b[j]*x+b[j+1]*y+b[j+2]*z)>=e.size[j/3]/2-.0001)return false;
            return true;
         })))continue;
         const rec=Buffer.alloc(66);
         rec.writeUInt32BE(paint(id,o,palette));if(o.dye)rec.set(o.dye,4);
         [nx,-ny,-nz,...corners.flatMap(point)].forEach((v,j)=>rec.writeFloatBE(v,6+j*4));
         (lod?detail:near).push(rec);
       }
    }
    const h=Buffer.alloc(16);point(pivots[i]).forEach((n,k)=>h.writeFloatBE(n,k*4));
    h.writeUInt16BE(near.length,12);h.writeUInt16BE(detail.length,14);
    return Buffer.concat([h,...near,...detail]);
 });
}
function be(n){let b=Buffer.alloc(4);b.writeUInt32BE(n>>>0);return b}
function chunk(type,data){
 const payload=Buffer.concat([Buffer.from(type),data]);
 let c=-1; for(const byte of payload){c^=byte;for(let i=0;i<8;i++)c=(c>>>1)^((c&1)?0xedb88320:0)}
 return Buffer.concat([be(data.length),payload,be(~c)]);
}
// Stable DTN skin identifiers come from these PNG bytes. Keep this tile unchanged for saved worlds.
// Pigment is carried in vertex colors, sampled on the white center of the tile.
function swatch(hex){
 const rows=[];
 for(let y=0;y<16;y++){
   rows.push(0);
   for(let x=0;x<16;x++)rows.push(...(x<2||x>13||y<2||y>13?Buffer.from(hex,'hex'):[255,255,255]));
 }
 return Buffer.concat([Buffer.from('89504e470d0a1a0a','hex'),
  chunk('IHDR',Buffer.concat([be(16),be(16),Buffer.from([8,2,0,0,0])])),
  chunk('IDAT',zlib.deflateSync(Buffer.from(rows),{level:0})),chunk('IEND',Buffer.alloc(0))]);
}
const entries=[],cases=[],zones=[],seen=new Set();
for(const [id,[ja,en,color,coat,scale,biomes]] of Object.entries(breeds)){
 const resource='traildogs:textures/entity/dog/'+id;
 const png=swatch(coat),name=id.toUpperCase(),asset='resources/assets/traildogs/';
 write(asset+'textures/entity/dog/'+id+'.png',png);
 const biomeIds=biomes.split(' ').map(x=>'minecraft:'+x);
 for(const b of biomeIds){if(seen.has(b))throw Error('duplicate biome '+b);seen.add(b)}
 cases.push('            case '+name+' -> "'+createHash('sha1').update(png).digest('hex')+'";');
 zones.push('            case '+biomeIds.map(x=>JSON.stringify(x)).join(', ')+' -> Breed.'+name+';');
 entries.push({skin_name:ja+(id==='golden'?'（豆粒の目）':''),skin_id:resource,use_model:'traildogs:'+id,author:'Trail Dogs',tags:'Trail Dogs, '+en+', '+ja,description:en+' / Trail Dogs'});
 const payload=Buffer.concat([be(0x54443132),...[0,1,2].flatMap(m=>art(id,m))]);
 write(asset+'models/'+id+'.mesh',payload);
 write('resources/data/traildogs/neoforge/biome_modifier/'+id+'.json',JSON.stringify({
   type:'neoforge:add_spawns',biomes:biomeIds,spawners:[{type:'doggytalents:dog',weight:id==='tosa'?6:11,minCount:1,maxCount:id==='tosa'?1:2}]
 },null,2)+'\n');
 console.log(id,Math.round(payload.length/1024)+' KiB');
}
const gray='giant_schnauzer_gray', base='giant_schnauzer';
const patch=swatch('80868b');
const grayHash=createHash('sha1').update(patch).digest('hex');
if(cases.some(line=>line.includes(grayHash)))throw Error('duplicate dog skin');
write('resources/assets/traildogs/textures/entity/dog/'+gray+'.png',patch);
write('resources/assets/traildogs/models/'+gray+'.mesh',Buffer.concat([be(0x54443132),...[0,1,2].flatMap(m=>art(base,m,true))]));
entries.push({skin_name:'ジャイアント・シュナウザー（グレー）',skin_id:'traildogs:textures/entity/dog/'+gray,use_model:'traildogs:'+gray,author:'Trail Dogs',tags:'Trail Dogs, Giant Schnauzer, Gray, Pepper and Salt, ジャイアント・シュナウザー, グレー, ソルト＆ペッパー',description:'Giant Schnauzer / Pepper and Salt'});
write('java/dev/traildogs/GrayCoat.java','package dev.traildogs;\nfinal class GrayCoat { static final String MODEL="'+gray+'", HASH="'+grayHash+'"; }\n');
let rows=[],unique=new Set();
for(const [id,[normal,...variants]] of Object.entries(coats)){
  const key=id.toUpperCase(), def=breeds[id];
  function row(tier,name,label,png){
    const hash=createHash('sha1').update(png).digest('hex');
    if(unique.has(hash))throw Error('duplicate '+name);
    unique.add(hash);
    rows.push('        new Coat(Breed.'+key+', '+tier+', "'+name+'", "'+label+'", "'+hash+'")');
  }
  row(0,id,normal,swatch(def[3]));
  for(const [idx,[suffix,label,stops]] of variants.entries()){
    const model=id+'_'+suffix;
    if(model===gray){row(1,gray,label,patch);continue}
    const palette=stops.split(' ').map(s=>parseInt(s,16));
    const png=swatch(stops.split(' ')[1]);
    row(idx+1,model,label,png);
    const path='resources/assets/traildogs/';
    write(path+'textures/entity/dog/'+model+'.png',png);
    write(path+'models/'+model+'.mesh',Buffer.concat([be(0x54443132),...[0,1,2].flatMap(m=>art(id,m,false,palette))]));
    entries.push({skin_name:def[0]+'（'+label+'）',skin_id:'traildogs:textures/entity/dog/'+model,
       use_model:'traildogs:'+model,author:'Trail Dogs',tags:'Trail Dogs, '+def[1]+', '+label,description:def[1]+' / '+suffix});
  }
}
write('java/dev/traildogs/CoatTable.java','package dev.traildogs;\nfinal class CoatTable {\n    static final Coat[] ALL={\n'+rows.join(',\n')+'\n    };\n}\n');
write('resources/assets/traildogs/skins.json',JSON.stringify({dog_skins:entries},null,2)+'\n');
write('java/dev/traildogs/SkinKeys.java','package dev.traildogs;\n\n// Generated by art/bake.cjs together with the DTN skins and biome modifiers.\nfinal class SkinKeys {\n    static String hash(Breed b) {\n        return switch (b) {\n'+cases.join('\n')+'\n        };\n    }\n    static Breed habitat(String id) {\n        return switch (id) {\n'+zones.join('\n')+'\n            default -> null;\n        };\n    }\n}\n');
