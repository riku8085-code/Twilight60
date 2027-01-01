"use strict";
// Geometry and 16-pixel material patterns from the approved Twilight Flight study.
// Coordinates are right-handed, with +Z at the propellers and +Y up. Pets are real passengers.
const PI=Math.PI,R=PI/180,C=Math.cos,S=Math.sin,max=Math.max,min=Math.min,abs=Math.abs,
lim=(a,b,c)=>max(b,min(a,c)), sides=[-1,1],zero=[0,0,0],X=[1,0,0],Y=[0,1,0],Z=[0,0,1];
const add=(a,b)=>[a[0]+b[0],a[1]+b[1],a[2]+b[2]], sub=(a,b)=>[a[0]-b[0],a[1]-b[1],a[2]-b[2]], mul=(a,n)=>[a[0]*n,a[1]*n,a[2]*n];
const dot=(a,b)=>a[0]*b[0]+a[1]*b[1]+a[2]*b[2],cross=(a,b)=>[a[1]*b[2]-a[2]*b[1],a[2]*b[0]-a[0]*b[2],a[0]*b[1]-a[1]*b[0]], norm=a=>mul(a,1/(Math.hypot(...a)||1));
const rot=(v,x,y,z)=>{let [a,b,c]=v;[b,c]=[b*C(x)-c*S(x),c*C(x)+b*S(x)];[a,c]=[a*C(y)+c*S(y),c*C(y)-a*S(y)];return [a*C(z)-b*S(z),b*C(z)+a*S(z),c]};
const tone=(color,k)=>lim(Math.round((color>>>16)*k),0,255)<<16|lim(Math.round((color>>8&255)*k),0,255)<<8|lim(Math.round((color&255)*k),0,255);
const paint={red:0xd13730,wine:0x8d2326,rose:0xf25439,ox:0x652029,cream:0xffedc3,white:0xfff6dc,linen:0xd7bc8e,
 sea:0x19777a,green:0x17535c,blue:0x103847,mint:0x56a99e,orange:0xf39d30,honey:0xffc347,
 brass:0xd79b4d,gold:0xffda83,copper:0xae632e,bronze:0x714126,walnut:0x63311e,cedar:0x99542a,hickory:0xc47d42,leather:0x753e29,
 coal:0x252735,black:0x171b25,tyre:0x292932,iron:0x464851,steel:0x838990,nickel:0xc6c5b7,glass:0x83c6d4,sky:0xc4e7e5,deep:0x366378};
const {red,wine,rose,ox,cream,white,linen,sea,green,blue,mint,orange,honey,brass,gold,copper,bronze,walnut,cedar,hickory,leather,coal,black,tyre,iron,steel,nickel,glass,sky,deep}=paint;

let faces,activeRotor,activeStyle,cutaway=false,solids;
function face(a,b,c,d,col,mt=activeStyle){
  const n=norm(cross(sub(b,a),sub(d,a)));
  if(!dot(n,n))return;
  faces.push({p:[a,b,c,d],n,col,mt,rotor:activeRotor});
}
function band(a,b,col,mt=activeStyle){
 for(let i=0;i<a.length;i++){
   const j=(i+1)%a.length;
   face(a[i],a[j],b[j],b[i],Array.isArray(col)?col[i%col.length]:col,mt)
 }
}
function block(p,w,h,l,col,right=X,up=Y,fore=Z,mt=activeStyle){
 if(!activeRotor&&mt!==6&&right===X&&up===Y&&fore===Z){
    solids.push([p[0]-w/2,p[1]-h/2,p[2]-l/2,p[0]+w/2,p[1]+h/2,p[2]+l/2,faces.length])
 }
 const a=mul(right,w*.5),b=mul(up,h*.5),c=mul(fore,l*.5);
 const corners=mid=>[sub(sub(mid,a),b),sub(add(mid,a),b),add(add(mid,a),b),add(sub(mid,a),b)];
 const k=corners(sub(p,c)),u=corners(add(p,c));
 band(k,u,col,mt);face(k[3],k[2],k[1],k[0],col,mt);face(u[0],u[1],u[2],u[3],col,mt);
}
function box(col,x,y,z,w,h,l,rx=0,ry=0,rz=0,mt=activeStyle){
 if(rx||ry||rz){
   const turn=v=>rot(v,rx*R,ry*R,rz*R);
   block([x,y,z],w,h,l,col,turn(X),turn(Y),turn(Z),mt);
 }else block([x,y,z],w,h,l,col,X,Y,Z,mt)
}
function beam(col,p,q,w,h=w,mt=1){
 const dir=sub(q,p),v=norm(dir),u=norm(cross(abs(v[1])>.92?Z:Y,v)),b=cross(v,u);
 block(mul(add(p,q),.5),w,h,Math.hypot(...dir),col,u,b,v,mt)
}
function cap(points,center,col,rev=false,mt=activeStyle){
 for(let i=0;i<points.length;i++){
   const a=points[i],b=points[(i+1)%points.length];
   face(center,rev?b:a,rev?b:a,rev?a:b,col,mt)
 }
}
function drum(col,x,y,z,r,len,n=12,axis=2,mt=1){
 const center=[x,y,z],dir=[X,Y,Z][axis],A=[Y,Z,X][axis],B=[Z,X,Y][axis];
 function loop(d){
  let pts=[],mid=add(center,mul(dir,d));
  for(let i=0;i<n;i++){
   const rot=2*PI*(i+.5)/n;
   pts.push(add(mid,add(mul(A,r*C(rot)),mul(B,r*S(rot)))))
  }
  cap(pts,mid,col,d<0,mt);return pts
 }
 band(loop(-len/2),loop(len/2),col,mt)
}
function hull(parts,col,ends,mt=0){
 let last;
 for(let i=0;i<parts.length;i++){
  const [z,y,w,h,b=.27,x=0]=parts[i],r=w*.5,s=h*.5,dx=min(r,s)*b;
  const loop=[[-r+dx,-s],[r-dx,-s],[r,-s+dx],[r,s-dx],[r-dx,s],[-r+dx,s],[-r,s-dx],[-r,-s+dx]].map(([a,k])=>[x+a,y+k,z]);
  if(i===0)cap(loop,[x,y,z],ends,true,mt);
  if(last) band(last,loop,typeof col==="function"?col(i):col,mt);
  if(i===parts.length-1)cap(loop,[x,y,z],ends,false,mt);
  last=loop
 }
}
const oak=0xC98C46,bark=0x59321F,soot=0x24222C,tin=0xA2A6AC;
function timber(col,x,y,z,w,h,l){box(col,x,y,z,w,h,l,0,0,0,2)}
function metal(col,x,y,z,w,h,l){box(col,x,y,z,w,h,l,0,0,0,1)}
function felt(col,x,y,z,w,h,l){box(col,x,y,z,w,h,l,0,0,0,5)}
function pane(col,x,y,z,w,h,l){box(col,x,y,z,w,h,l,0,0,0,6)}
function hub(col,x,y,z,r,len,axis=2,cut=.25,mt=1){
 const a=r*(1-cut*2),b=r-a;
 function layer(d,h,w){
   if(axis===2)box(col,x,y+d,z,w,h,len,0,0,0,mt);
   else box(col,x,y+d,z,len,h,w,0,0,0,mt)
 }
 layer(0,2*a,2*r);
 for(const d of sides)layer((a+b*.5)*d,b,2*a)
}
function strip(col,w,bottom,top,back,front,mt=0){
 box(col,0,(bottom+top)/2,(back+front)/2,w,top-bottom,front-back,0,0,0,mt)
}
function bolts(col,x,y,z,dx,dy,dz,num,size=.047){
 for(let i=0;i<num;i++)metal(col,x+dx*i,y+dy*i,z+dz*i,size,size,size)
}
const glyphs={"1":["010","110","010","010","111"],"0":["111","101","101","101","111"],"7":["111","001","010","010","010"],"3":["111","001","111","001","111"],"2":["111","001","111","100","111"]};
function serial(num,col,p,r,u,unit){
 let normal=cross(r,u);
 for(let a=0;a<num.length;a++)for(let j=0;j<5;j++)for(let k=0;k<3;k++) {
   if(glyphs[num[a]][j][k]!=="1")continue;
   const pos=add(p,add(mul(r,unit*(k+a*4-3)),mul(u,unit*(2-j))));
   block(pos,unit*1.008,unit*1.008,.016,col,r,u,normal)
 }
}
function insignia(x,y,z,size,base,mark){
 const b=(col,dx,dz,w,l,t)=>box(col,x+dx*size,y+t,z+dz*size,w*size,.014,l*size);
 b(base,0,0,.69,.86,.008);b(base,0,0,.86,.69,.009);
 b(mark,0,-.088,.32,.22,.022);b(mark,0,-.16,.445,.15,.023);
 for(const s of sides){
    b(mark,s*.084,.147,.115,.142,.023);b(mark,s*.236,.062,.105,.123,.023);
    for(let k=0;k<3;k++)b(mark,s*(.56-.04*k),.126-.122*k,.42-.077*k,.079,.02)
 }
}

function trunk(x,y,z,w,h,l){
 const p=(col,dx,dy,dz,a,b,c)=>box(col,x+w*dx,y+h*dy,z+l*dz,w*a,h*b,l*c,0,0,0,2);
 p(walnut,0,.5,0,1,.96,1);
 for(let i=0;i<4;i++)p([hickory,cedar,hickory,0xc98c4b][i],0,.135+.24*i,0,1.006,.214,1.006);
 p(bronze,0,.685,0,1.04,.069,1.04);
 p(cedar,0,.979,0,.965,.068,.978);
 for(const s of sides){
   p(leather,.315*s,.51,0,.101,1.04,1.042);
   p(copper,s*.32,1.04,0,.027,.02,1.043);
   p(brass,0,.6,.529*s,.156,.305,.071);
   p(gold,0,.648,.563*s,.092,.12,.022);
   p(walnut,0,.55,.567*s,.031,.064,.01);
   p(brass,.52*s,.628,0,.052,.298,.182);
   p(gold,.554*s,.68,0,.02,.113,.1);
   p(black,.556*s,.587,0,.021,.06,.044);
   for(const j of sides){
     for(const k of [.113,.891])p(brass,.463*j,k,.459*s,.13,.19,.15);
     p(gold,s*.32,.82,.535*j,.062,.073,.024);
     p(gold,s*.32,.176,.535*j,.062,.073,.024);
   }
 }
}
function wheel(x,y,z,r,accent){
 const s=Math.sign(x)||1;
 drum(black,x,y,z,r,.34*r,16,0);
 drum(tyre,x,y,z,.954*r,.497*r,16,0);
 for(const d of sides){
  drum(iron,x+d*r*.24,y,z,.70*r,.045*r,16,0);
  drum(steel,x+d*r*.277,y,z,.59*r,.05*r,16,0);
  drum(accent,x+d*r*.308,y,z,.49*r,.064*r,12,0);
  drum(brass,x+d*r*.35,y,z,.239*r,.12*r,10,0);
  drum(coal,x+d*r*.421,y,z,.125*r,.058*r,8,0);
  for(let j=0;j<6;j++)box(nickel,x+d*r*.348,y+r*.372*C(j*PI/3),z+r*.372*S(j*PI/3),r*.028,r*.076,r*.076)
 }
}
function props(x,y,z,r,count,angle,wood){
 activeRotor=[x,y,z];
 const col=wood?walnut:coal;
 for(let i=0;i<count;i++){
   let a=angle+360*i/count;
   const blade=(col,d,w,h,t,off=0,z0=0)=>box(col,x+r*(off*C(a*R)-d*S(a*R)),y+r*(d*C(a*R)+off*S(a*R)),z+z0,w*r,h*r,t*r,0,0,a,2);
   blade(col,.365,.106,.51,.067);
   blade(wood?cedar:iron,.625,.139,.476,.056,-.015);
   blade(col,.844,.117,.24,.055,-.028);
   blade(wood?honey:orange,.923,.119,.083,.062,-.028);
   blade(wood?cream:white,.989,.085,.054,.05,-.034);
   blade(wood?hickory:steel,.547,.027,.47,.012,-.047,r*.034);
   blade(wood?brass:nickel,.226,.109,.075,.081);
 }
 activeRotor=null;
 drum(iron,x,y,z,.226,.241);drum(brass,x,y,z+.112,.196,.154);drum(gold,x,y,z+.206,.133,.075,8);drum(steel,x,y,z+.259,.072,.045,8);
}
function radial(x,y,z,r,n,collar){
 drum(black,x,y,z,r,.47,16);
 drum(iron,x,y,z+.16,r*.77,.286,16);
 for(let k=0;k<n;k++){
  const a=2*PI*k/n,b=a/R;
  function along(col,d,w,h,l,f){
    box(col,x-r*d*S(a),y+r*d*C(a),z+f,r*w,r*h,l,0,0,b,1)
  }
  along(coal,.676,.31,.51,.304,.225);
  for(let j=0;j<4;j++)along(steel,.58+j*.088,.36,.045,.321,.255);
  along(nickel,.913,.279,.09,.257,.208);
  along(brass,.93,.083,.06,.316,.25);
  along(copper,.525,.067,.541,.058,.435);
 }
 drum(iron,x,y,z+.35,.391*r,.22,12);
 drum(collar,x,y,z+.483,.327*r,.129,12);
 drum(coal,x,y,z+.56,.206*r,.097,10);
 for(let j=0;j<6;j++)box(gold,x+.26*r*C(j*PI/3),y+.26*r*S(j*PI/3),z+.552,.045,.045,.035);
}
function wingPair(high){
 const y=high?4.03:1.58,z=high?2.02:1.28,h=high?.201:.197,len=high?6.84:6.12;
 const sideHi=y+h*.5;
 box(wine,0,y,z+(high?.32:0),2.11,h,high?1.23:1.88);
 box(red,0,y+.021,z+(high?.32:0),2.12,h-.004,high?1.22:1.86);
 for(let s of sides){
  const slab=(col,a,b,back,front,dy=0,height=h)=>box(col,s*(a+b)/2,y+dy,z+(back+front)/2,b-a,height,front-back);
  slab(red,.96,1.3,high?-.62:-.94,.94);
  slab(red,1.3,len-.39,-.94,.94);
  slab(red,len-.39,len-.15,-.76,.8);
  slab(wine,len-.15,len,-.57,.62);
  slab(rose,.95,len-.39,.809,.952,.04,.122);
  slab(wine,1.26,len-.435,-.956,-.79,-.017,.121);
  slab(ox,2.93,len-.47,-.706,-.664,.105,.015);
  for(let a=1.53;a<len-.41;a+=.52){
    if((a>4.7&&a<5.65)||(a>2.85&&a<4.6))continue;
    slab(0xc3322b,a,a+.034,-.889,.82,.102,.019);
    slab(0xec503d,a+.034,a+.074,-.832,.854,.103,.014);
  }
  for(const a of [1.45,2.92,4.35,len-.49]){
    box(ox,s*a,y+.11,z-.808,.041,.019,.24);
    box(brass,s*a,y+.127,z-.71,.102,.028,.079);
  }
  for(let k of [-1,1]){
    for(const [col,a,b] of [[ox,len-1.33,len-1.225],[cream,len-1.21,len-.805],[honey,len-.765,len-.666]]){
     slab(col,a,b,-.939,.943,k*.108,.019);
    }
  }
  slab(0xb12a26,len-.5,len-.438,-.945,.94,.104,.018);
  if(high&&s===1)serial("07",cream,[3.77,sideHi+.018,z+.04],X,mul(Z,-1),.209);
  else insignia(s*3.76,sideHi+.01,z,1.458,cream,wine);
  if(high){
   for(let q of [-1,1]){
     const a=[s*4.43,1.669,1.32+q*.634],b=[s*4.87,3.96,2.03+q*.67];
     beam(walnut,a,b,.135,.116,2);beam(hickory,add(a,[.018,0,.026]),add(b,[.018,0,.026]),.114,.124,2);
     beam(iron,a,add(a,mul(sub(b,a),.16)),.165,.146);
     beam(copper,b,add(b,mul(sub(a,b),.112)),.162,.158);
     beam(iron,[s*4.43,1.669,1.32-q*.634],b,.026);
     const inner=[s*.646,2.42,1.83+q*.415],innerTop=[s*1.17,3.982,2.143+q*.607];
     beam(walnut,inner,innerTop,.092);
     beam(brass,innerTop,add(innerTop,mul(sub(inner,innerTop),.16)),.116);
     beam(iron,innerTop,a,.026);
     beam(iron,[s*1.04,1.683,1.32+q*.64],b,.026)
   }
  }
 }
}
function cockpit(){
 const d=.78;
 box(black,0,2.162,.027,1.35,.15,2.99);
 box(cedar,0,2.306,d,.818,.165,.773,0,0,0,2);
 box(leather,0,2.625,.288,.923,.821,.18,-9);
 box(cedar,0,2.837,.221,.843,.46,.181,-9);
 for(let k=-2;k<=2;k++)box(hickory,k*.154,2.828,.338,.028,.37,.033,-9);
 box(walnut,0,3.04,.213,.935,.098,.214);
 for(let s of sides){
   box(leather,s*.481,2.495,d,.152,.21,.86);
   box(copper,s*.46,2.632,d,.13,.085,.86);
   box(bronze,s*.57,2.482,-.81,.107,.16,1.24);
   box(cedar,s*.51,2.368,-.767,.192,.12,1.316);
 }
 box(steel,0,2.523,1.118,.055,.56,.06,-8);
 box(black,0,2.76,1.07,.29,.066,.075);
 box(walnut,0,2.792,1.393,1.166,.473,.18,12);
 for(let j=-2;j<=2;j++){
    const x=j*.211;
    drum(brass,x,2.868,1.279,.092,.053,8);
    drum(coal,x,2.868,1.237,.076,.037,8);
    box(cream,x,2.878,1.212,.013,.081,.013,0,0,j*29);
    box(j===1?red:brass,x,2.72,1.229,.068,.042,.067);
 }
 box(bronze,0,2.977,1.407,1.15,.085,.145);
 box(glass,0,3.172,1.43,1.024,.352,.048,-19,0,0,4);
 box(nickel,0,3.35,1.362,1.095,.044,.06);
 for(let s of sides){
    beam(steel,[s*.52,2.97,1.499],[s*.52,3.36,1.36],.046);
    beam(brass,[s*.571,2.816,.962],[s*.52,3.36,1.36],.039)
 }
 box(sky,0,3.194,1.471,.068,.279,.024,-19,0,-27,4);
 box(sky,-.121,3.182,1.475,.034,.29,.021,-19,0,-27,4);
 box(leather,0,2.318,-.772,1.103,.13,1.352);
 box(ox,0,2.685,-1.51,1.09,.681,.116);
 box(walnut,0,2.963,-1.51,1.139,.132,.156);
}
function scarlet(){
 activeStyle=0;
 hull([[-5.9,1.02,.28,.4],[-5.47,1.122,.43,.57],[-4.697,1.351,.673,.783],[-4.44,1.423,.752,.852],[-4.32,1.459,.79,.89],[-3.43,1.721,1.13,1.132],[-2.615,2.023,1.574,1.37],[-1.56,2.023,1.574,1.37]],
  i=>i===3?cream:i===4?brass:[wine,0xb42d2a,red,rose,0xe13a2f,rose,red,0xb42d2a],wine);
 hull([[-1.576,1.79,1.58,.91],[1.604,1.79,1.614,.91]],[ox,wine,red,red,black,red,red,wine],red);
 hull([[1.47,2.028,1.606,1.395],[2.05,2.095,1.709,1.601],[2.785,2.131,1.89,1.733],[3.08,2.151,1.86,1.84]],[wine,wine,red,0xdf4534,red,0xe04235,red,wine],ox);
 cockpit();
 for(let s of sides){
  box(red,s*.706,2.404,-.02,.185,.591,3.074);
  box(rose,s*.748,2.659,-.02,.133,.113,3.074);
  box(walnut,s*.659,2.738,-.024,.192,.149,3.103);
  box(cedar,s*.659,2.814,-.024,.16,.03,3.1);
  box(brass,s*.664,2.738,.242,.186,.162,.119);
  box(cream,s*.812,2.244,-.528,.028,.154,4.102);
  box(honey,s*.819,2.117,-.528,.027,.05,4.106);
  box(wine,s*.819,1.83,-.606,.032,.065,4.037);
  bolts(wine,s*.808,2.56,-2.45,0,0,.235,17,.047);
  for(let j=0;j<4;j++){
   const z=1.742+j*.248;
   box(iron,s*(.852+j*.025),2.227,z,.14,.476,.12,18);
   box(nickel,s*(.926+j*.025),2.239,z-.034,.047,.505,.044,18)
  }
  for(let j=0;j<3;j++){
   let k=[s*.907,1.866,2.194+j*.266];
   beam(copper,k,add(k,[s*.144,-.316,-.084]),.142);
   beam(black,add(k,[s*.134,-.288,-.065]),add(k,[s*.157,-.323,-.126]),.145)
  }
  beam(cream,[s*.801,2.233,-2.58],[s*.249,1.24,-5.404],.124,.05,0);
  box(cream,s*.826,2.17,-1.497,.054,.807,.791);
  box(wine,s*.864,2.174,-1.497,.03,.706,.686);
  serial("07",cream,[s*.893,2.173,-1.497],[0,0,-s],Y,.085);
  beam(walnut,[s*.665,1.758,-.934],[s*.989,1.346,-.992],.071);
  box(steel,s*1.004,1.328,-1.028,.218,.064,.613);
  box(bronze,s*.604,2.79,-2.052,.075,.15,1.066);
 }
 box(walnut,0,2.73,-2.09,1.312,.092,1.073);
 trunk(0,2.784,-2.089,1.15,.653,.806);
 for(const s of sides){
   box(leather,0,3.475,-2.089+s*.245,1.269,.057,.086);
   for(const d of sides){
     beam(leather,[d*.619,3.49,-2.089+s*.245],[d*.805,2.56,-2.089+s*.245],.079,.062,2);
     box(brass,d*.747,2.918,-2.089+s*.245,.063,.133,.125,0,0,d*11);
     box(gold,d*.786,2.931,-2.089+s*.245,.027,.049,.071);
     box(iron,d*.814,2.563,-2.089+s*.245,.046,.077,.139);
   }
 }
 wingPair(false); wingPair(true);
 drum(wine,0,2.14,2.853,.995,.42,16);
 drum(brass,0,2.14,2.998,1.038,.083,16);
 drum(red,0,2.14,3.164,1.034,.255,16);
 drum(rose,0,2.14,3.302,1.011,.105,16);
 radial(0,2.14,3.252,.924,9,red);
 props(0,2.14,3.969,1.902,2,-34,true);
 for(let s of sides){
   const a=[s*1.323,.552,1.855];
   beam(coal,a,[s*.76,1.399,2.632],.122);
   beam(coal,a,[s*.744,1.364,.25],.1);
   beam(copper,a,[s*.814,1.176,1.998],.105);
   beam(steel,a,[-s*.742,1.398,2.617],.039);
   wheel(s*1.354,.565,1.878,.575,red)
 }
 box(iron,0,.563,1.879,2.69,.142,.151);
 box(red,0,.583,1.887,2.001,.17,.431);
 box(wine,0,1.371,-4.96,4.16,.138,1.054);
 box(red,0,1.4,-4.868,4.24,.113,.999);
 box(red,0,1.363,-5.696,3.698,.133,.389);
 for(let s of sides){
   box(cream,s*1.893,1.406,-4.948,.199,.151,.905);
   box(wine,s*2.149,1.386,-4.949,.219,.118,.704);
   beam(steel,[s*1.477,1.341,-4.917],[s*.133,.91,-5.456],.044)
 }
 const fin=(c,z,d,h)=>box(c,0,1.392+h/2,z,.181,h,d);
 fin(red,-4.28,.52,.672);fin(red,-4.645,.409,.966);fin(red,-4.94,.22,1.26);
 fin(red,-5.374,.71,1.54);fin(cream,-5.87,.308,1.545);fin(red,-6.128,.202,1.355);
 for(let s of sides){
   box(wine,.094*s,2.079,-5.649,.022,1.39,.049);
   box(brass,.115*s,2.84,-5.33,.023,.068,.621);
   box(brass,.115*s,1.704,-5.33,.023,.062,.624);
   serial("07",cream,[s*.13,2.269,-5.254],[0,0,-s],Y,.103);
   beam(iron,[s*.111,.985,-5.362],[s*.105,.234,-5.671],.088)
 }
 wheel(0,.207,-5.688,.216,red)
}
// S.21. The chines step up behind the cockpit. Keep the coamings low and both
// seating cavities empty because Minecraft supplies live player and pet models.
function savoia(){
 const flag=0x16874a, vermilion=0xe02b23, scarletRed=0xcf211d, crimson=0xa21e21;
 const skin=[linen,cream,scarletRed,vermilion,vermilion,vermilion,scarletRed,cream];
 hull([[-5.75,1.48,.14,.27],[-4.87,1.40,.44,.51],[-3.35,1.22,.72,.78],[-2.01,1.05,1.23,1.11],
  [-1.04,.90,1.68,1.39],[-.70,.81,1.8,1.34],[-.57,.67,1.82,1.24],[1.68,.67,1.82,1.24],[2.58,.76,1.62,1.18],
  [3.24,.91,1.34,1.04],[3.84,1.14,.75,.82],[4.31,1.36,.16,.54]],skin,red);
 hull([[-.58,.20,1.69,.4,.68],[1.72,.20,1.69,.4,.68],[2.59,.304,1.47,.4,.68],[3.23,.57,1.25,.40,.68],
       [3.9,1.015,.60,.35,.66],[4.28,1.29,.1,.25]], [linen,cream,white,cream,cream,cream,white,cream],linen);
 hull([[2.07,1.405,1.72,.42],[2.8,1.44,1.49,.44],[3.34,1.52,1.18,.365],[3.92,1.54,.68,.28],[4.30,1.56,.16,.15]],red,scarletRed);
 hull([[-4.75,1.615,.39,.18],[-2.22,1.62,1.12,.33],[-.65,1.53,1.79,.54]],vermilion,crimson);
 // Teak cockpit liner, seats, instrument binnacle and two small brass-rimmed windscreens.
 for(const z of [.05,1.4]){
    felt(leather,0,1.303,z,1.04,.108,.87);
    felt(walnut,0,1.595,z-.47,1.02,.70,.15);
    felt(leather,0,1.67,z-.385,.89,.50,.06);
    felt(cedar,0,1.87,z-.465,.99,.095,.19);
    timber(walnut,0,1.535,z+.602,1.35,.46,.15);
    timber(cedar,0,1.785,z+.58,1.35,.09,.18);
    for(let i=-1;i<=1;i++){
        drum(brass,i*.26,1.611,z+.511,.117,.037,8);
        drum(black,i*.26,1.611,z+.486,.092,.026,8);
        box(cream,i*.26,1.635,z+.466,.012,.08,.013,0,0,23+i*30);
    }
    box(glass,0,2.043,z+.64,1.04,.512,.051,-17,0,0,6);
    box(brass,0,2.295,z+.56,1.136,.047,.055,0,0,0,7);
    for(const s of sides){
        beam(brass,[s*.54,1.78,z+.718],[s*.54,2.301,z+.56],.057);
        beam(bronze,[s*.71,1.745,z+.277],[s*.54,2.29,z+.56],.045);
        beam(glass,[s*.66,1.926,z+.452],[s*.546,1.99,z+.642],.051,.32,6);
    }
 }
 for(const s of sides){
    const x=s*.813;
    box(red,x,1.371,.67,.195,.61,2.92);
    timber(walnut,x,1.716,.69,.209,.092,2.92);
    metal(brass,x,1.759,.69,.136,.027,2.9);
    // Boot stripe and riveted spray rails following the prow.
    const chine=[[-4.87,1.27,.22],[-3.35,.986,.37],[-2.02,.746,.623],[-1.04,.546,.85],[-.57,.397,.918],
        [1.68,.397,.918],[2.58,.495,.816],[3.24,.625,.68],[3.84,.97,.379],[4.29,1.28,.08]];
    for(let k=1;k<chine.length;k++){
        const at=([z,y,w])=>[s*w,y,z];
        beam(cream,at(chine[k-1]),at(chine[k]),.036,.056);
    }
    bolts(brass,.92*s,.50,-.59,0,0,.22,11,.036);
    serial("21",white,[.921*s,.961,1.115],[0,0,-s],Y,.104);
    metal(ox,.37*s,1.689,2.91,.205,.114,.96);
    metal(iron,.37*s,1.77,2.94,.119,.10,.88);
    drum(coal,.37*s,1.758,3.396,.069,.184,8);
    metal(cream,.49*s,1.184,3.64,.14,.17,.075);
    beam(crimson,[s*.69,1.65,-.83],[s*1.23,3.09,.18],.145);
    beam(vermilion,[s*.69,1.65,-.83],[s*1.25,3.09,-1.51],.146);
    beam(coal,[s*.63,1.619,-1.73],[s*1.235,3.094,.17],.048);
    beam(iron,[s*.778,1.16,.952],[s*3.05,3.05,-.141],.036);
    beam(iron,[s*.768,1.037,-.92],[s*3.05,3.05,-1.422],.034);
 }
 metal(brass,0,1.678,3.99,.19,.113,.13);
 // One parasol wing. Segmented wooden spars, tapered tips and hinged ailerons.
 for(const s of sides){
    box(scarletRed,2.905*s,3.155,-.68,5.81,.265,1.89);
    box(red,2.845*s,3.182,.323,5.69,.20,.242);
    box(crimson,1.76*s,3.12,-1.698,3.52,.128,.196);
    box(vermilion,2.9075*s,3.296,-.454,5.815,.068,1.269);
    box(vermilion,s*5.938,3.148,-.677,.286,.199,1.584);
    box(scarletRed,s*6.161,3.14,-.614,.17,.155,1.16);
    box(s===1?flag:white,s*6.249,3.14,-.248,.081,.115,.199,0,0,0,1);
    metal(ox,s*4.605,3.15,-1.625,2.14,.064,.12);
    box(red,s*4.605,3.14,-1.792,2.125,.097,.247);
    for(let k=0;k<3;k++)metal(brass,s*(3.695+k*.907),3.196,-1.67,.057,.052,.187);
    for(let k=0;k<9;k++)box(red,s*(.712+k*.576),3.332,-.466,.048,.021,1.31);
    for(let k=0;k<3;k++){
        const c=[flag,white,vermilion][k],x=s*(4.788+.4*k);
        box(c,x,3.351,-.59,.402,.018,1.82,0,0,0,1);
        box(c,x,3.015,-.613,.402,.021,1.806,0,0,0,1);
    }
    // Outrigger floats sit just above calm water at rest.
    const f=s*4.03;
    hull([[-1.79,.66,.12,.13,.28,f],[-1.21,.552,.40,.346,.35,f],[-.357,.526,.568,.474,.4,f],
        [.362,.569,.525,.409,.34,f],[.91,.748,.169,.225,.3,f]],skin,crimson);
    for(const z of [-1.152,.138]){
       beam(red,[f,.72,z],[s*3.867,3.027,z-.096],.091,.13);
       beam(iron,[f,.72,z],[s*3.055,3.033,z-.144],.053);
       metal(ox,f,.735,z,.234,.102,.213);
    }
    beam(coal,[f,.737,-1.17],[s*3.862,3.025,.038],.026);
    beam(coal,[f,.737,.136],[s*3.862,3.025,-1.237],.026);
    // High tailplane with two external braces.
    box(red,s*1.051,1.716,-4.892,1.951,.157,1.09);
    box(vermilion,s*2.091,1.712,-4.932,.159,.123,.732);
    box(scarletRed,s*.997,1.686,-5.595,1.78,.095,.237);
    beam(iron,[s*.151,1.247,-4.799],[s*1.439,1.637,-4.862],.061);
 }
 box(red,0,1.979,-4.914,.231,1.012,1.77);
 box(vermilion,0,2.651,-5.151,.199,.635,1.349);
 box(vermilion,0,3.015,-5.204,.166,.177,1.07);
 for(let k=0;k<3;k++)metal([flag,white,scarletRed][k],0,2.309,-4.64-.437*k,.242,1.334,.436);
 // Engine struts, long cowling with side exhausts and a square radiator grille.
 for(const s of sides)for(const z of [-1.17,.042]){
    beam(iron,[s*.717,3.353,z],[s*.285,3.88,z-.088],.113);
    metal(bronze,s*.714,3.376,z,.22,.105,.228);
 }
 hull([[-2.57,4.038,.24,.263],[-2.22,4.09,.616,.535],[-1.402,4.164,.989,.827],[.253,4.164,1.042,.934],
       [.61,4.15,.879,.78]],i=>i===4?crimson:vermilion,red);
 for(const s of sides){
    metal(crimson,s*.495,4.082,-.566,.075,.182,1.604);
    for(let k=0;k<6;k++){
       const z=.134-.228*k;
       beam(bronze,[s*.476,4.124,z],[s*.646,4.203,z-.131],.121);
       metal(coal,s*.644,4.204,z-.204,.122,.114,.151);
    }
    metal(rose,s*.287,4.567,-.539,.222,.129,1.714);
 }
 metal(brass,0,4.14,.623,.773,.68,.118);
 metal(black,0,4.14,.691,.702,.607,.059);
 for(let i=-3;i<=3;i++)metal(iron,.089*i,4.14,.727,.036,.58,.026);
 drum(ox,0,4.16,.80,.287,.209);
 props(0,4.16,.99,1.253,2,-32,true);
}
function transportWing(s){
 const slab=(c,a,b,low,high,back,front,mt=0)=>box(c,s*(a+b)*.5,(low+high)*.5,(back+front)*.5,b-a,high-low,front-back,0,0,0,mt);
 const panel=(a,b,y,back,front,c)=>{
  slab(c,a,b,y-.375,y,back,front);
  slab(tone(c,.71),a,b,y-.313,y-.061,back-.0625,back);
  slab(tone(c,1.15),a,b,y-.28,y-.02,front,front+.0625);
  slab(tone(c,.68),a,b,y,y+.013,back+.3,back+.365)
 };
 panel(.875,3.875,1.75,-.5,2.8125,sea);
 panel(3.875,6.375,1.875,-.25,2.5,sea);
 panel(6.375,6.625,1.875,0,2.25,green);
 panel(6.625,6.875,1.875,0,2.25,cream);
 panel(6.875,7.625,1.875,0,2.25,honey);
 panel(7.625,8.375,1.875,.1875,2.0625,sea);
 panel(8.375,8.875,1.875,.375,1.875,orange);
 for(const [a,b,z] of [[3.875,6.375,2.5],[6.375,8.375,2.25],[8.375,8.875,1.875]]){
   const end=a===6.375?7.625:b;
   slab(a<6?mint:gold,a,end,1.792,1.875,z,z+.09);
 }
 slab(mint,7.625,8.375,1.792,1.875,2.0625,2.15);
 slab(blue,1.31,2.31,1.75,1.781,.0625,.1875);
 for(const a of [1.625,2.125,4.0625,4.8125,5.5625,6.188,7.9375]){
   const y=a<3?1.75:1.875,back=a<3?-.5:a<6.375?-.25:.1875;
   metal(green,a*s,y+.015,back+.325,.125,.047,.25);
   metal(tin,a*s,y+.043,back+.3125,.09,.021,.09);
 }
 if(s>0)serial("32",cream,[s*5.16,1.89,1.25],X,mul(Z,-1),.255);
 else insignia(s*5.125,1.89,1.25,1.57,cream,green);
 metal(blue,s*8.9,1.7,1.45,.125,.248,.405);
 metal(s>0?0x71df79:0xff5536,s*8.99,1.7,1.46,.125,.185,.275);
 metal(s>0?0xd2ffa2:0xffc181,s*9.06,1.73,1.52,.025,.069,.114)
}
function landWheel(x,y,z,r,accent){
 hub(black,x,y,z,r,.61*r,0,.222);
 for(const d of sides){
   const at=t=>x+d*t*r;
   hub(tyre,at(.324),y,z,.879*r,.087*r,0,.219);
   hub(iron,at(.387),y,z,.646*r,.076*r,0,.216);
   hub(tin,at(.439),y,z,.55*r,.054*r,0,.245);
   metal(accent,at(.492),y,z,.08*r,.64*r,.65*r);
   metal(brass,at(.578),y,z,.109*r,.35*r,.35*r);
   metal(coal,at(.635),y,z,.025*r,.166*r,.166*r)
 }
}
function turboprop(x,y,z,s){
 const r=.9375;
 hub(blue,x,y,z-.53125,r,.3125,2,.19);
 hub(orange,x,y,z-.125,r,.5,2,.19);
 hub(honey,x,y,z+.125,r+.031,.188,2,.199);
 hub(soot,x,y,z+.25,r-.125,.144,2,.194);
 const front=(col,a,b,w,h,d,l)=>metal(col,x+a,y+b,z+d,w,h,l);
 for(const a of sides){
   for(let k=-1;k<=1;k++){
     const t=k*.28;
     front(iron,t,.578*a,.215,.289,.357,.122);
     front(steel,t,.687*a,.215,.077,.43,.06);
     front(iron,.578*a,t,.289,.215,.357,.122);
     front(steel,.687*a,t,.077,.215,.43,.06)
   }
   for(const b of sides){
     front(bronze,a*.496,b*.496,.201,.201,.373,.15);
     front(gold,a*.496,b*.496,.095,.095,.461,.03)
   }
   front(copper,.404*a,0,.101,.74,.466,.124);
   front(brass,0,.404*a,.74,.101,.466,.124);
 }
 hub(steel,x,y,z+.455,.368,.29,2,.21);
 hub(blue,x,y,z+.605,.288,.219,2,.2);
 const spindle=z+.789;
 activeRotor=[x,y,spindle];
 for(let j=0;j<3;j++){
   const a=(s>0?49:-21)+120*j;
   function blade(c,d,w,h,t,dx=0,dz=0){
     box(c,x+dx*C(a*R)-d*S(a*R),y+dx*S(a*R)+d*C(a*R),spindle+dz,w,h,t,0,0,a,1)
   }
   blade(iron,.44,.22,.59,.1875);
   blade(tin,.4375,.265,.109,.203);
   blade(coal,1.02,.344,.939,.156);
   blade(iron,1.04,.094,.85,.08,-.113,.054);
   blade(black,1.14,.0625,.688,.17,.19);
   blade(honey,1.596,.344,.216,.164);
   blade(cream,1.773,.226,.137,.158,-.02)
 }
 activeRotor=null;
 hub(green,x,y,spindle,.313,.244,2,.201);
 hub(honey,x,y,spindle+.142,.26,.133,2,.219);
 metal(gold,x,y,spindle+.221,.267,.267,.065);
 metal(tin,x,y,spindle+.264,.131,.131,.078)
}
function enginePod(s){
 const x=3.125*s,y=2.1875;
 box(green,x,1.73,.02,.75,.75,1.04);
 box(sea,x,1.91,.897,1.122,1.245,1.115);
 hub(green,x,2.041,1.9375,.765,1.9,2,.17,0);
 hub(sea,x,2.188,2.313,.844,1.25,2,.187,0);
 for(const d of sides){
   const a=x+d*.842;
   metal(blue,a,2.201,2.19,.061,.58,1.001);
   for(let j=0;j<4;j++){
      metal(iron,a+.047*d,2.188,1.859+j*.219,.091,.43,.116);
      metal(steel,a+.094*d,2.347,1.859+j*.219,.045,.108,.118)
   }
   metal(blue,x+.41*d,1.361,2.465,.211,.197,.811);
   metal(copper,x+.41*d,1.332,1.995,.186,.186,.24);
   metal(black,x+.41*d,1.324,1.847,.135,.131,.065)
 }
 turboprop(x,y,3.313,s);
 const axle=[x,.625,2.125];
 beam(iron,axle,[x,1.464,.939],.181,.187);
 metal(steel,x,1.119,2.125,.247,1.09,.247);
 metal(blue,x,1.326,2.125,.315,.247,.315);
 beam(iron,axle,[x-s*.63,1.414,1.799],.138);
 landWheel(x,.625,2.125,.625,green)
}
function cargoCase(x,y,z){
 const part=(c,dx,dy,dz,w,h,l,mt=2)=>box(c,x+dx,y+dy,z+dz,w,h,l,0,0,0,mt);
 part(0x44261c,0,.625,0,.808,1.25,1.59);
 for(const s of sides){
   part(0xA45B26,.406*s,.428,0,.046,.666,1.401);
   part(0xDB8B32,.43*s,.422,0,.028,.563,1.316);
   part(0xb76626,.406*s,.992,0,.049,.317,1.4);
   part(0xe69636,.428*s,.984,0,.034,.215,1.32);
   part(0xfec65f,.447*s,1.047,0,.013,.075,1.31);
   part(0xffbc54,.448*s,.67,0,.012,.069,1.31);
   part(0x9a562b,0,1.254,.445*s,.636,.027,.482);
   part(0xd3903e,0,.43,.794*s,.637,.66,.036);
   part(0xb97630,0,.99,.794*s,.637,.316,.036);
   part(brass,.421,.161,s*.71,.069,.156,.121,1);
   part(0x77431c,.412,.608,s*.722,.073,1.081,.106);
   part(0x55331b,.432,.792,0,.032,.082,1.59)
 }
 part(0xc27a2c,0,1.263,0,.61,.028,1.324);
 part(coal,.478,.75,0,.082,.493,.305,1);
 part(steel,.535,.764,0,.082,.425,.254,1);
 part(nickel,.58,.803,.019,.048,.341,.195,1);
 part(white,.61,.919,.019,.016,.101,.195,1);
 part(iron,.61,.705,0,.02,.097,.079,1)
}
function hatch(s){
 const z=-1.6875,x=s*1.25;
 box(blue,x,2.3125,z,.125,1.875,2.125);
 if(s<0){
   box(sea,-1.332,2.298,z,.085,1.739,1.948);
   box(cream,-1.377,2.755,z,.06,.829,1.948);
   box(honey,-1.377,2.248,z,.06,.1875,1.948);
   for(const d of sides){
     box(blue,-1.41,2.766,z+d*.438,.069,.612,.721);
     box(0x448292,-1.457,2.766,z+d*.438,.041,.437,.55);
     pane(0x77cedd,-1.481,2.826,z+d*.438,.033,.343,.547);
     metal(brass,-1.416,2.34+.548*d,z-.934,.129,.225,.168);
     metal(tin,-1.434,1.933+d*.156,z+.71,.117,.112,.136)
   }
   metal(iron,-1.521,1.935,z+.71,.104,.42,.106);
   box(cream,-1.389,1.791,z,.061,.424,.153);
   box(cream,-1.389,1.791,z,.062,.148,.451);
   return
 }
 metal(black,1.323,2.25,z,.04,1.684,1.94);
 for(let i=0;i<6;i++)timber(i%2?walnut:bark,1.365,2.258,z-.78125+i*.3125,.063,1.561,.298);
 metal(blue,1.588,1.492,z,.957,.204,2.153);
 metal(steel,2.098,1.507,z,.107,.142,2.109);
 for(const d of sides){
   metal(brass,1.459,2.308,z+1*d,.316,1.802,.125);
   metal(iron,1.511,2.314,z+1.093*d,.212,1.875,.087);
   for(const y of [1.68,2.928])metal(gold,1.625,y,z+1*d,.061,.094,.094);
   beam(iron,[1.55,2.547,z+.973*d],[2.209,3.19,z+.973*d],.079)
 }
 box(cream,1.785,3.202,z,1.153,.176,2.254);
 box(sea,2.337,3.197,z,.173,.236,2.287);
 metal(steel,1.272,3.243,z,.186,.25,2.215);
 cargoCase(1.641,1.594,z);
 for(const d of sides){
    timber(leather,2.123,2.213,z+.507*d,.106,1.387,.103);
    timber(leather,1.661,2.894,z+.507*d,.988,.086,.104);
    metal(brass,2.184,1.862,z+.507*d,.054,.22,.19);
    metal(gold,2.222,1.886,z+.507*d,.039,.085,.087)
 }
}
function cabin(){
 const glassFrame=(s,x,y,z,h,l)=>{
   const edge=(c,w,dy,dz,a,b)=>box(c,x*s,y+dy,z+dz,w,a,b);
   for(const d of sides){
      edge(blue,.118,(h*.5-.04)*d,0,.08,l);
      edge(blue,.118,0,(l*.5-.04)*d,h,.08)
   }
   if(!cutaway)pane(0x71c7da,x*s,y,z,.042,h-.147,l-.147)
 };
 strip(blue,2.506,1.502,1.756,-.75,3.813);
 for(let i=0;i<8;i++)timber(i%2?cedar:0xad6838,-1.09+i*.3125,1.777,1.54,.304,.09,4.498);
 strip(green,2.485,1.731,3.905,-.824,-.625);
 for(let j=0;j<8;j++)timber(j%2?0xa46536:0xb0713d,-1.09+j*.311,2.836,-.616,.309,2.015,.062);
 strip(walnut,2.481,3.699,3.894,-.635,-.544,2);
 strip(walnut,2.481,2.375,2.506,-.635,-.544,2);
 for(const s of sides){
   metal(bronze,s*.771,3.28,-.547,.345,.348,.115);
   metal(honey,s*.771,3.283,-.47,.225,.232,.09);
   box(0xffe7a1,s*.771,3.294,-.41,.129,.115,.038)
 }
 box(ox,0,1.838,.316,2.054,.056,1.714);
 felt(0xBB4938,0,1.88,.335,1.907,.088,1.576);
 felt(0xe8ae58,0,1.925,1.027,1.891,.023,.069);
 for(const s of sides){
   timber(walnut,s*1.037,2.058,.334,.142,.451,1.793);
   timber(oak,s*1.037,2.319,.334,.134,.113,1.793);
   felt(honey,s*.828,1.925,.326,.095,.029,1.547);
   metal(steel,s*.709,1.852,1.161,.247,.066,.158)
 }
 metal(iron,0,1.917,2.331,.978,.219,1.03);
 timber(bark,0,2.129,2.356,1.166,.22,1.1);
 felt(0xa44a30,0,2.259,2.392,1.034,.172,.902);
 timber(walnut,0,2.527,1.841,1.201,1.064,.204);
 felt(0xb75935,0,2.66,1.976,1.032,.723,.135);
 felt(0x80371f,0,3.076,1.862,1.041,.225,.297);
 for(let j=-2;j<=2;j++)timber(cedar,j*.207,2.587,1.729,.17,.826,.025);
 for(const s of sides){
   timber(walnut,s*.561,2.39,2.363,.145,.525,.921);
   timber(oak,s*.561,2.688,2.362,.167,.095,.929);
   metal(brass,s*.481,2.945,1.703,.105,.105,.044);
   metal(brass,s*.481,2.229,1.703,.105,.105,.044)
 }
 strip(blue,2.43,1.751,2.577,3.594,3.999);
 strip(walnut,2.331,2.312,2.703,3.441,3.725,2);
 for(let j=-3;j<=3;j++){
   const a=j*.299;
   metal(tin,a,2.535,3.421,.237,.237,.058);
   metal(coal,a,2.535,3.379,.173,.173,.042);
   metal(j===-2?red:cream,a,2.542,3.351,.037,.093,.031)
 }
 metal(iron,0,2.317,3.184,.096,.964,.109);
 metal(coal,0,2.763,3.177,.665,.113,.114);
 metal(brass,0,2.761,3.095,.141,.147,.059);
 for(const s of sides){
   metal(black,s*.302,2.79,3.184,.103,.295,.111);
   metal(red,s*.303,2.96,3.184,.095,.061,.099);
   metal(steel,s*.407,1.987,3.344,.226,.254,.089);
   const wall=(c,a,b,d,w,h,l)=>box(c,s*a,b,d,w,h,l);
   wall(sea,1.21875,2.03,1.588,.1875,.68,4.674);
   wall(honey,1.336,2.188,1.588,.064,.17,4.674);
   wall(cream,1.303,2.329,1.588,.15,.126,4.674);
   wall(walnut,1.109,2.32,1.588,.19,.128,4.635);
   for(const k of [-.654,1.724]){
     if(cutaway&&k===1.724)continue;
     wall(cream,1.226,3.108,k,.254,1.595,.186);
     wall(green,1.361,3.108,k,.057,1.503,.067)
   }
   if(!cutaway){
     glassFrame(s,1.246,3.114,.534,1.486,2.245);
     glassFrame(s,1.246,3.114,2.783,1.486,1.965);
     wall(cream,1.22,3.872,1.574,.279,.174,4.813);
     wall(blue,1.333,3.819,1.574,.089,.074,4.623)
   }
 }
 if(!cutaway){
   const glassSide=(x,p1,p2,p3)=>{
     const [a,b,c]=[p1,p2,p3].map(([y,z])=>[x,y,z]);
     face(a,b,c,c,0x6bc4dc,6);face(a,c,b,b,0x6bc4dc,6)
   };
   for(const d of sides){
     const y1=2.69,y2=3.888,z1=4.419,z2=3.754;
     const A=[d*1.205,y1,z1],B=[d*1.205,y2,z2];
     beam(cream,A,B,.158,.183,0);
     beam(sea,add(A,[d*.092,0,0]),add(B,[d*.092,0,0]),.066,.091,0);
     glassSide(d*1.219,[y1,3.741],[y1,z1],[y2,z2]);
     box(cream,d*1.22,2.53,3.853,.254,.341,.228);
     box(blue,d*1.204,2.643,4.086,.181,.141,.663)
   }
   box(0x4aafd4,0,3.289,4.087,2.322,1.364,.041,-29,0,0,6);
   // A separate exterior mullion keeps the pilot's central sightline clear.
   box(cream,0,3.289,4.087,.136,1.44,.143,-29,0,0,7);
   box(blue,0,2.709,4.414,2.41,.105,.15);
   box(blue,0,3.838,3.766,2.41,.101,.205);
   strip(cream,2.809,3.875,4.048,-.875,4.06);
   strip(sea,2.521,4.048,4.162,-.75,3.935);
   for(const d of sides){
     metal(mint,d*1.124,4.171,1.627,.124,.04,4.386);
     metal(green,0,4.171,1.568+1.331*d,2.254,.04,.124)
   }
   insignia(0,4.174,1.608,1.746,cream,green)
 }
}
function transport(){
 activeStyle=0;
 strip(blue,2,1,1.25,-2.8125,4.5);
 strip(green,2.5,1.25,1.5,-2.8125,4.5);
 strip(sea,2.625,1.5,1.789,-2.8125,4.125);
 strip(sea,2.492,1.749,3.35,-2.8125,-.747);
 strip(cream,2.545,3.317,3.614,-2.834,-.746);
 strip(cream,2.516,3.614,3.844,-2.334,-.746);
 strip(green,2.025,3.82,3.918,-2.183,-.762);
 for(const s of sides){
   metal(tin,s*.895,3.93,-1.481,.125,.071,1.338);
   transportWing(s);
   enginePod(s);
   hatch(s)
 }
 cabin();
 const hullStep=(a,b,r,base,line,top)=>{
   strip(blue,2*r-.25,base,base+.25,a,b);
   strip(sea,2*r,base+.247,line-.0625,a,b);
   strip(honey,2*r+.025,line-.0625,line+.094,a,b);
   strip(cream,2*r,line+.094,top-.125,a,b);
   strip(cream,2*r-.25,top-.125,top,a,b)
 };
 hullStep(3.955,4.5,1.25,1.259,2.1875,2.688);
 hullStep(4.5,5.0625,1.063,1.313,2.125,2.563);
 hullStep(5.0625,5.5,.813,1.438,2.04,2.44);
 hub(orange,0,1.973,5.557,.516,.1875,2,.155,0);
 hub(honey,0,1.973,5.706,.42,.159,2,.18,0);
 metal(blue,0,1.933,5.807,.472,.193,.075);
 metal(coal,0,1.945,5.852,.307,.097,.037);
 for(const s of sides){
   metal(blue,s*.887,1.982,5.077,.295,.338,.129);
   metal(brass,s*.89,1.982,5.159,.229,.252,.09);
   metal(0xffedac,s*.89,1.982,5.224,.164,.186,.0625);
   metal(0xfffaf0,s*.862,2.015,5.261,.082,.089,.021);
   metal(tin,s*.625,2.702,4.239,.093,.044,.399);
   for(let i=0;i<4;i++)metal(green,s*1.076,1.88,4.564+i*.13,.075,.259,.072);
   metal(sea,s*.51,2.584,4.755,.126,.045,.379)
 }
 hullStep(-3.626,-2.812,1.125,1.0625,2.1875,3.275);
 hullStep(-4.375,-3.625,1,1.0625,2.064,2.951);
 hullStep(-5.122,-4.375,.8125,1.015,1.9375,2.625);
 hullStep(-5.484,-5.122,.688,1.013,1.8125,2.375);
 strip(orange,1.402,1.06,2.36,-5.69,-5.482);
 hullStep(-6.375,-5.687,.563,.985,1.687,2.125);
 hullStep(-7.375,-6.375,.375,.9,1.5,1.818);
 for(const d of sides){
   const sidePanel=(col,a,b,c,w,h,l)=>box(col,d*a,b,c,w,h,l);
   sidePanel(blue,1.125,2.588,-3.247,.125,.482,.49);
   sidePanel(deep,1.2,2.588,-3.247,.0625,.355,.355);
   sidePanel(glass,1.24,2.664,-3.247,.038,.162,.344);
   sidePanel(green,.277,1.295,-6.625,.305,.412,1.254);
   sidePanel(green,1.406,1.791,-6.25,2.813,.246,1.637);
   sidePanel(sea,1.407,1.91,-6.25,2.814,.16,1.637);
   sidePanel(honey,2.54,1.842,-6.25,.243,.312,1.644);
   sidePanel(orange,2.949,1.842,-6.25,.277,.312,1.266);
   sidePanel(blue,1.515,2.004,-6.749,1.781,.028,.076);
   beam(iron,[d*.21,.988,-6.422],[d*.16,.31,-6.875],.137);
   beam(steel,[d*.35,1.204,-6.569],[d*1.77,1.732,-6.569],.097)
 }
 landWheel(0,.313,-6.875,.313,green);
 const fin=(a,b,top,col)=>strip(col,.375,1.807,top,a,b);
 fin(-5.625,-5.1875,2.381,sea);
 fin(-6,-5.625,2.944,sea);
 fin(-6.375,-6,3.63,sea);
 fin(-7.375,-6.375,4.125,sea);
 fin(-7.625,-7.375,4.125,orange);
 fin(-7.875,-7.625,3.81,honey);
 box(honey,0,4.111,-6.879,.396,.173,1.004);
 for(const s of sides){
   box(blue,.202*s,2.952,-7.307,.043,2.152,.089);
   box(cream,.207*s,2.632,-6.648,.044,.152,1.19);
   box(brass,.207*s,2.494,-6.648,.044,.085,1.19);
   serial("32",cream,[s*.208,3.238,-6.651],[0,0,-s],Y,.151)
 }
}

function noise(x,y,z){
 let h=Math.imul(x,73856093)^Math.imul(y,19349663)^Math.imul(z,83492791);
 h=Math.imul(h^h>>>15,0x45d9f3b);return ((h^h>>>16)&1023)/512-1
}
const maps=(()=>{
 const tables=Array.from({length:8},()=>new Float32Array(32*32));
 const patches=[[1,4,3,1,-.082],[3,5,2,1,-.071],[4,6,1,1,-.065],[9,1,3,1,.13],[12,3,1,1,.085],[8,10,2,1,.097],[6,11,3,1,.11],[1,13,1,2,.065],[12,13,3,1,-.089],[14,12,1,1,-.083]];
 for(let v=0;v<32;v++)for(let u=0;u<32;u++){
    const q=v*32+u,r=noise(u,v,2),co=noise(u>>1,v>>1,13),n=noise(u>>2,v>>1,3),bar=noise(u>>2,v,8);
    const a=u&15,b=v&15;
    let fleck=0;
    for(const [x,y,w,h,val] of patches)if(a>=x&&a<x+w&&b>=y&&b<y+h)fleck=val;
    const stitch=(u+v*3)%4===0?.038:0;
    tables[0][q]=Math.round((r*.073+co*.053+bar*.031+fleck+stitch-.025)*26)/26;
    tables[1][q]=Math.round((r*.079+bar*.057+fleck*.86+n*.041+((a+b)%15===0?.078:0))*21)/21;
    let grain=(v&3)===0?-.166:(v&3)===3?.067:.014;
    if(((u+((v>>2)&1)*8)&15)===0)grain-=.124;
    tables[2][q]=Math.round((grain+r*.073+bar*.091+noise(u>>1,v,25)*.082)*22)/22;
    tables[3][q]=0;
    tables[4][q]=((a-b)&7)===1?.19:((a-b)&7)===2?.093:-.013;
    tables[5][q]=Math.round((r*.08+co*.088+n*.041+stitch)*26)/26;
    const edge=(a===0||b===0)?-.122:(a===1||b===1)?.071:0;
    const tack=(a===2||a===14)&&(b===2||b===14);
    tables[6][q]=Math.round((r*.075+co*.081+n*.062+fleck*1.14+edge+(tack?.23:0))*25)/25;
    tables[7][q]=Math.round((r*.072+co*.068+bar*.032+fleck*.81-.006)*24)/24
 }
 return tables
})();

module.exports={paint,maps,model(economy){
 faces=[];solids=[];activeRotor=null;activeStyle=0;
 if(economy==="savoia")savoia();else if(economy)transport();else scarlet();
 return {faces,solids}
}};
