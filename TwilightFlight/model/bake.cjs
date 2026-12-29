"use strict";
// Offline geometry compiler. No Minecraft, Blockbench or external texture assets required.
const fs = require("node:fs"), path = require("node:path"), zlib = require("node:zlib");
const {model, maps, paint} = require("./shape.cjs");
const out = path.resolve(__dirname, "../main/resources");
function write(file, data) {
  const target = path.join(out, file);
  fs.mkdirSync(path.dirname(target), {recursive:true});
  fs.writeFileSync(target, data);
}
const clamp = x=>Math.round(Math.max(0, Math.min(255,x)));
function u32(n){const b=Buffer.alloc(4);b.writeUInt32BE(n>>>0);return b}
function chunk(name, buf){
  const data=Buffer.concat([Buffer.from(name),buf]);
  let crc=-1;
  for(const value of data) {
    crc^=value;
    for(let i=0;i<8;i++)crc=(crc>>>1)^((crc&1)?0xedb88320:0);
  }
  return Buffer.concat([u32(buf.length),data,u32(~crc)]);
}
// Each tile repeats the study's texels four times, leaving a gutter around every UV span.
const width=512,height=256,tile=128;
function atlas(){
  const row=width*4+1, pixels=Buffer.alloc(height*row);
  for(let y=0;y<height;y++)for(let x=0;x<width;x++){
    const kind=(x>>7)+4*(y>>7), k=1+row*y+4*x;
    const value=maps[kind][(x&31)+32*(y&31)];
    let rgb=clamp(219+value*225);
    pixels[k]=pixels[k+1]=pixels[k+2]=rgb;pixels[k+3]=255;
    if(kind===3){
      const line=(x-y+128)%16;
      const bright=line===1||(line===2&&(y&7)>4)||(line===4&&(y&3)>1);
      pixels[k]=bright?206:100;pixels[k+1]=bright?245:193;
      pixels[k+2]=bright?255:219;pixels[k+3]=bright?148:58;
    }
  }
  write("assets/twilightflight/textures/entity/airframes.png",Buffer.concat([
    Buffer.from([137,80,78,71,13,10,26,10]),
    chunk("IHDR",Buffer.concat([u32(width),u32(height),Buffer.from([8,6,0,0,0])])),
    chunk("IDAT",zlib.deflateSync(pixels,{level:9})),chunk("IEND",Buffer.alloc(0))
  ]));
}
function material(f){
  if(f.mt===6)return 3; // transparent glazing
  if(f.mt===7)return 7; // windshield divider
  if(f.mt)return f.mt;
  if([paint.sea,paint.green,paint.mint].includes(f.col))return 6;
  if([paint.cream,paint.white].includes(f.col))return 7;
  return 0;
}
function hidden(f,idx,solids){
  if(f.rotor||f.mt===6)return false;
  const box=[];
  for(let axis=0;axis<3;axis++){
    const coords=f.p.map(v=>v[axis]+f.n[axis]*.0001);
    box[axis]=Math.min(...coords)+1e-7;box[axis+3]=Math.max(...coords)-1e-7;
  }
  return solids.some(b=>!(idx>=b[6]&&idx<b[6]+6)&&
    b[0]<=box[0]&&b[1]<=box[1]&&b[2]<=box[2]&&b[3]>=box[3]&&b[4]>=box[4]&&b[5]>=box[5]);
}
function bake(name,economy){
  const {faces,solids}=model(economy);
  const groups=new Map(),seen=new Set();
  for(const [index,f] of faces.entries()){
    if(hidden(f,index,solids))continue;
    const id=JSON.stringify([f.rotor,f.p,f.n]);
    if(seen.has(id))continue;
    seen.add(id);
    const kind=material(f),glass=kind===3;
    const key=glass?"glass":f.mt===7?"divider":f.rotor?f.rotor.join(","):"body";
    if(!groups.has(key))groups.set(key,{key,pivot:f.rotor||[0,0,0],quads:[]});
    const rgb=[f.col>>>16,(f.col>>8)&255,f.col&255];
    const dyeable=!glass&&(economy?
      (rgb[1]>rgb[0]*1.55&&rgb[2]>rgb[0]*1.55&&f.mt!==4):
      (rgb[0]>rgb[1]*2.12&&rgb[0]>rgb[2]*1.8&&rgb[2]>=rgb[1]*.65&&f.mt===0));
    const baked=glass?[255,255,255]:rgb.map(c=>clamp(c*1.165));
    const dye=dyeable?clamp(Math.max(...rgb)*(economy?2.04:1.16)):0;
    const normal=f.n;
    const planes=Math.abs(normal[1])>.72?[0,2]:Math.abs(normal[0])>Math.abs(normal[2])?[2,1]:[0,1];
    const pixels=glass?9:8;
    const [u,v]=planes;
    const shift=planes.map(i=>32-32*Math.floor(Math.min(...f.p.map(p=>p[i]))*pixels/32));
    const coords=f.p.map(p=>{
      const a=shift[0]+p[u]*pixels,b=shift[1]+p[v]*pixels;
      if(!(a>0&&b>0&&a<tile&&b<tile))throw Error("UV range "+a+","+b);
      return [...p,((kind%4)*tile+a)/width,((kind>>2)*tile+b)/height];
    });
    if(f.p[1]===f.p[2])coords[2]=coords[3];
    // Store geometry once. The renderer gets its light, dye, damage and spin from the entity.
    const data=Buffer.alloc(4+4*(3+4*5));
    data.set([...baked,dye],0);
    [...normal,...coords.flat()].forEach((v,i)=>{
      if(!Number.isFinite(v))throw Error("invalid mesh data");
      data.writeFloatBE(v,4+4*i)
    });
    groups.get(key).quads.push(data);
  }
  const parts=[Buffer.from("TFA1"),u32(groups.size)];
  const ordered=[...groups.values()].sort((a,b)=>(a.key==="glass")-(b.key==="glass"));
  console.log(name,faces.length,"->",ordered.map(g=>g.key+" "+g.quads.length).join(" | "));
  if(ordered.filter(g=>g.pivot[2]!==0).length!==(economy?2:1))throw Error("motor count");
  for(const g of ordered){
    const head=Buffer.alloc(17);
    head[0]=g.key==="body"?0:g.key==="glass"?2:g.key==="divider"?3:1;
    g.pivot.forEach((v,i)=>head.writeFloatBE(v,1+4*i));
    head.writeInt32BE(g.quads.length,13);
    parts.push(head,...g.quads);
  }
  write("dev/twilightflight/client/"+name+".mesh",Buffer.concat(parts));
}
atlas();
bake("economy",true);
bake("scarlet",false);
