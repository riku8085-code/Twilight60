// Geometry of the approved bean-eye retriever. Units: 0.057 blocks, +Y up, muzzle along +Z.
const state={old:false,gear:{golden:{style:'collar',color:'#168980'}}};
const sin=Math.sin,cos=Math.cos,min=Math.min,max=Math.max,abs=Math.abs,pi=Math.PI;
const clamp=(x,a,b)=>min(b,max(a,x));
const rad=pi/180;
const vec=(b,x,y,z)=>[x*b[0]+y*b[3]+z*b[6],x*b[1]+y*b[4]+z*b[7],x*b[2]+y*b[5]+z*b[8]];
const pos=(b,x,y,z)=>[b[9]+x*b[0]+y*b[3]+z*b[6],b[10]+x*b[1]+y*b[4]+z*b[7],b[11]+x*b[2]+y*b[5]+z*b[8]];
const I=[1,0,0,0,1,0,0,0,1,0,0,0];
function joint(p,x=0,y=0,z=0,rx=0,ry=0,rz=0) {
  const a=cos(rx),b=sin(rx),c=cos(ry),d=sin(ry),e=cos(rz),f=sin(rz);
  return [...vec(p,c*e+d*b*f,a*f,-d*e+c*b*f),...vec(p,d*b*e-c*f,a*e,d*f+c*b*e),...vec(p,d*a,-b,a*c),...pos(p,x,y,z)];
}
function neckwear(kind,pivot,box,swing){
 const {style,color}=state.gear[kind];
 if(style==='none')return;
 const small=kind==='shiba', u=small?.765:1, d=small?.69:1;
 function dye(shade,light=0){
   const channels=[1,3,5].map(i=>parseInt(color.slice(i,i+2),16));
   return channels.map(x=>Math.round(clamp(x*shade*(1-light)+255*light,0,255)).toString(16).padStart(2,'0')).join('');
 }
 const main=dye(1), low=dye(.76), seam=dye(.53), trim=dye(1,.24), thread=dye(1,.55);
 const add=(frame,c,x,y,z,w,h,l,rx,ry,rz)=>box(frame,c,x*u,y*u,z*d,w*u,h*u,l*d,rx,ry,rz);
 const K=(...args)=>add(pivot,...args);
 K(low,0,-.08,-.07,8.76,1.42,7.53);
 K(main,0,.06,-.04,8.84,1.14,7.56);
 K(trim,0,.49,-.02,8.87,.22,7.57);
 K(seam,0,-.65,-.07,8.80,.25,7.57);
 if(style==='bandana'){
   for(let j=0;j<5;j++){
     K(j===0?dye(1,.055):main,0,-.47-j*.61,3.54+j*.235,7.25-j*1.38,.76,1.01);
     for(const side of [-1,1])K(thread,side*(3.39-j*.69),-.66-j*.61,4.08+j*.235,.37,.14,.054);
   }
   K('fff2d1',0,-1.67,4.66,1.61,.37,.15);
   for(const side of [-1,1])for(const j of [-1,1])K('fff2d1',side*.89,-1.67+j*.22,4.66,.49,.44,.15);
   for(const side of [-1,1]){
     K(thread,side*4.438,.15,1.61,.08,.24,.43);
     K(dye(.92),side*3.38,-.34,3.01,1.65,1.20,1.69,.12,side*-.22,-side*.22);
     K(low,side*2.20,-1.23,3.45,1.72,1.46,1.57,.09,side*-.21,-side*.31);
   }
   K(low,0,.07,-3.83,1.73,1.30,1.08);
   K(main,-1.02,-.41,-4,1.42,2.08,.69,.12,0,-.59);
   K(low,.74,-.57,-4.04,1.18,2.48,.65,.23,0,.41);
   return;
 }
 // Leather binding, contrasting stitches and a solid brass buckle.
 K(low,0,-.19,3.63,5.85,1.31,.70);
 K(main,0,-.07,3.89,5.76,1.08,.36);
 K(trim,0,.42,3.91,5.75,.22,.37);
 for(const side of [-1,1]){
   for(let j=0;j<8;j++)K(thread,side*4.439,-.32,-3.14+j*.90,.05,.095,.38);
   for(let j=0;j<3;j++)K(thread,side*(.94+j*.75),-.36,4.094,.31,.115,.056);
   K(low,side*4.50,-.04,-1.68,.24,1.61,1.69);
   for(const t of [-1,1]){
     K(t===1?'ffe391':'c7832a',side*4.62,-.04+t*.65,-1.68,.32,.25,1.84);
     K('f7b644',side*4.62,-.04,-1.68+t*.80,.32,1.25,.24);
   }
   K('ffda65',side*4.67,-.04,-1.32,.34,.20,1.24);
   K('f6bd50',side*4.47,.07,.34,.145,.29,.28);
   K('f6bd50',side*4.47,.07,1.45,.145,.29,.28);
 }
 K(seam,0,-.23,4.08,.94,1.44,.43);
 K(trim,0,-.17,4.23,.67,1.37,.28);
 K('97521f',0,-.74,4.43,.68,.53,.43);
 K('ffce57',0,-.82,4.52,.42,.81,.35);
 const hinge=joint(pivot,0,-.94*u,4.56*d,-.135,0,swing);
 const T=(...args)=>add(hinge,...args);
 // A hanging enamel paw medal with a stepped edge.
 T('a36020',0,-1.10,.085,2.10,1.40,.51);
 T('a36020',0,-1.10,.085,1.50,2.03,.51);
 T('f8b536',0,-1.04,.23,2.05,1.43,.46);
 T('ffd65f',0,-1.04,.23,1.45,2.02,.46);
 T('ffeb98',-.33,-.175,.474,.64,.19,.084);
 const ink='8f4a24';
 T(ink,0,-1.31,.491,.91,.40,.085);
 T(ink,0,-1.14,.498,.55,.38,.087);
 for(let i=-1;i<=1;i++)T(ink,i*.45,-.64-.12*abs(i),.495,.252,.30,.09);
}
module.exports={state,vec,pos,joint,I,neckwear};
