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
  const {faces,solids}=model(name==="savoia"?"savoia":economy);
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
bake("savoia",false);

// Hand-pixelled side profile for JEI, hotbar, trades and inventory.
function icon(){
 const W=32,row=1+W*4,buf=Buffer.alloc(row*W);
 const rect=(c,x,y,w=1,h=1)=>{for(let j=y;j<y+h;j++)for(let i=x;i<x+w;i++)buf.writeUInt32BE((c*256+255)>>>0,j*row+1+i*4)};
 const {coal,red,rose,ox,wine,white,brass,cream,cedar,glass}=paint;
 for(let i=0;i<8;i++){rect(coal,8+i,5+i,3,2);rect(cedar,9+i,5+i,1,2)}
 rect(ox,11,7,10,4);rect(red,12,7,8,3);rect(rose,13,7,6,1);
 rect(brass,10,8,2,2);rect(coal,14,9,1);rect(coal,16,9,1);rect(coal,18,9,1);
 rect(ox,15,11,2,8);rect(coal,18,11,1,8);
 rect(ox,8,12,16,3);rect(red,9,12,14,2);rect(rose,10,12,11);rect(cream,12,12,2,2);
 rect(ox,25,15,5,6);rect(ox,24,17,7,4);rect(0x169456,25,16,1,3);rect(white,26,16,2,3);rect(red,28,16,1,3);
 rect(ox,9,16,2,3);rect(glass,10,16,1,2);rect(coal,12,17,2,2);
 rect(ox,1,18,30,3);rect(ox,2,21,24);rect(ox,3,22,17);rect(ox,5,23,11);
 rect(red,2,19,26,2);rect(rose,3,19,9);rect(wine,4,21,14);rect(cream,5,22,11);
 rect(white,7,20,2);rect(rose,23,19,6);
 rect(coal,17,14,1,10);rect(coal,21,14,1,10);
 rect(ox,14,23,11,2);rect(ox,16,25,8);rect(red,15,23,9);rect(white,16,24,7);
 write("assets/twilightflight/textures/item/savoia_s21.png",Buffer.concat([
   Buffer.from([137,80,78,71,13,10,26,10]),chunk("IHDR",Buffer.concat([u32(W),u32(W),Buffer.from([8,6,0,0,0])])),
   chunk("IDAT",zlib.deflateSync(buf)),chunk("IEND",Buffer.alloc(0))]));
}
icon();
// Bake the brass instrument surrounds, screws, graduations and burled walnut once.
// Live needles and the moving sky reference are rendered by the cockpit overlay.
function panel(){
 const W=312,H=76,stride=4*W+1,buf=Buffer.alloc(H*stride);
 const pixel=(x,y,c)=>buf.writeUInt32BE((c*256+255)>>>0,Math.round(y)*stride+1+Math.round(x)*4);
 const disc=(x,y,r,c)=>{for(let j=-r;j<=r;j++)for(let k=-r;k<=r;k++)if(k*k+j*j<=r*r)pixel(x+k,y+j,c)};
 for(let x=0;x<W;x++)for(let y=0;y<H;y++){
   const dx=Math.min(x,W-1-x),dy=Math.min(y,H-1-y);
   const edge=Math.min(dx,dy,dx+dy-10);
   if(edge<0)continue;
   const grain=Math.round(3*Math.sin(y*1.6+Math.sin(x/23))+2*Math.cos(y/5+x/47));
   const oak=0x46251b+grain*0x020101;
   pixel(x,y,edge===0?0x180f0f:edge===1?0x926337:edge===2?0xd9a967:edge===3?0x2b1512:oak);
 }
 for(const x of [10,301])for(const y of [10,65]){
   disc(x,y,3,0x241a16);disc(x,y,2,0xb98951);pixel(x,y,0x523623);pixel(x+1,y+1,0x523623);pixel(x-1,y-1,0x523623);
 }
 for(const x of [39,95,156,217,273]){
    const r=x===156?29:25;
    const y=32;
    disc(x,y,r+1,0x211b19);disc(x,y,r,0x926235);disc(x,y,r-1,0xf7ca7f);disc(x,y,r-2,0x865d35);
    disc(x,y,r-3,0x111719);disc(x,y,r-4,0x1c2729);
    if(x!==156)for(let i=0;i<=24;i++){
       const a=Math.PI*(-.75+i/16),major=i%3===0;
       for(let n=major?16:18;n<=20;n++)pixel(x+n*Math.sin(a),y-n*Math.cos(a),i>=22&&x===39?0xf46346:major?0xffedc6:0xab9b79);
    }
 }
 write("assets/twilightflight/textures/gui/panel.png",Buffer.concat([
   Buffer.from([137,80,78,71,13,10,26,10]),chunk("IHDR",Buffer.concat([u32(W),u32(H),Buffer.from([8,6,0,0,0])])),
   chunk("IDAT",zlib.deflateSync(buf)),chunk("IEND",Buffer.alloc(0))]));
}
panel();
