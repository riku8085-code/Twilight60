// Breed study. Local Y is up, +Z is forward, all distances in 0.057-block sculpting units.
const {I,vec,pos,joint,state,neckwear}=require('./rig.cjs');
const field=require('./field.cjs');
const pigments={
 // guard hair, highlight, soft midtone, deep tone, breast, light point, shadow, bridge, cheek, ear
 golden:   'e9a64f f7c46f f0b25c c67930 ffdc9c ffeabf d48736 f7c879 ffd996 b9662b',
 shepherd: 'bc7539 e4ab5b da9447 874628 eec689 f5d498 382c28 403639 6a4631 282733',
 schnauzer:'64676f 969ba1 767980 41434b dadbd7 f3f0e6 303139 a7abad e2e0d9 363742',
 samoyed:  'f3f2eb fffdf5 faf9f2 d3d7e0 fffcf4 fffffc e0e3e9 fffbf1 fffef8 eedfc9',
 tosa:     'b46239 d78950 c07142 89402d f3ca9b ffe1b0 663128 593936 422d30 84402c',
 doberman: '292931 42414c 34363e 19191e be6430 ed9a51 1d1b21 352b2a b35a2b 1e1e25'
};
// Half width, hip level, shoulder, rib depth, cheek, head height, snout length, half snout, forearm, tail base.
const cut={
 golden:    [3.78,9.90,10.94,7.24,4.05,17.05,7.87,2.03,2.30,10.92],
 shepherd:  [3.47,9.23,11.48,7.17,3.73,17.38,8.23,1.68,2.11,9.96],
 schnauzer: [3.32,10.1,10.76,6.54,3.52,16.93,7.85,1.91,2.12,11.73],
 giant_schnauzer:[3.62,10.18,11.19,7.22,3.54,17.53,8.11,1.98,2.31,11.8],
 samoyed:   [4.04,10.0,10.86,7.17,4.17,16.93,6.96,2.02,2.39,11.24],
 tosa:      [4.51,9.87,10.92,8.12,4.62,16.99,7.27,2.99,2.76,10.70],
 doberman:  [3.12,11.1,12.14,7.88,3.23,18.64,8.43,1.51,1.80,12.24]
};
function sculpt(id,sit=false,gray=false,rest=false,palette=null){
 const f=field.markings(id,palette), long=f?.borzoi, soft=f?.collie||long||f?.husky||f?.wolf;
 const low=f?.dach;
 const select=name=>{group=name};
 const giant=id==='giant_schnauzer', kind=giant?'schnauzer':id;
 const go=id==='golden',sh=id==='shepherd',sn=kind==='schnauzer',sa=id==='samoyed',to=id==='tosa',db=id==='doberman';
 const silver='80868b a8adb1 93999c 555c62 d2d5d4 eaece8 41464d a5abad e4e3dd 454a50';
 const [coat,lit,mid,deep,bib,pale,shade,bridge,cream,ear]=(f?f.pigments:gray?silver:pigments[kind]).split(' ');
 const [w,hip,withers,rib,wide,level,nz,nw,fore,baseY]=f?f.def.cut:cut[id];
 const hairy=sa||go||sn||soft, sleek=db||to, sides=[-1,1], out=[];
 const zf=sit?2.62:6.08,zb=sit?(low?-8.45:-3.82):f?f.def.hipZ:sh?-6.84:giant?-5.93:sn?-5.37:-6.18;
 const yb=sit?3.79:hip,yf=withers-(sit?(f?.wolf?1.03:.23):0);
 const hy=level-(sit?(f?.wolf?1.27:.47):0), hz=zf+(sit?1.17:2.63)+(long?.62:f?.wolf?(rest?2.21:sit?.88:1.49):low?.46:db?.08:sh?.51:sa?-.28:0);
 const tailBase=[sit?-1.51:0,sit?3.91:baseY,sit?(low?zb-1.12:-4.94):zb-.95];
 const spineLen=Math.hypot(zf-zb,yf-yb);
 const axis=joint(I,0,(yb+yf)*.5,(zf+zb)*.5,-Math.atan2(yf-yb,zf-zb));
 let group='trunk';
 const box=(p,c,x,y,z,a,b,d,rx=0,ry=0,rz=0)=>{
   const o={b:joint(p,x,y,z,rx,ry,rz),size:[a,b,d],color:parseInt(c,16),group};
   out.push(o);return o;
 };
 const on=p=>(...a)=>box(p,...a);
 const F=on(I),B=on(axis),h=rib*.5,L=spineLen;
 // Three overlapping, graduated planes for a broad bevel. Never smooth the outside edges.
 function hull(p,c,x,y,z,a,b,d,r,top=c){
   const H=on(p);
   H(c,x,y,z,a,b-r*1.68,d-r*1.55);
   H(c,x,y,z,a-r*1.56,b-r*.39,d);
   H(top,x,y+r*.4,z-.07,a-r*1.70,b-r*.64,d-r*1.12);
   for(const s of sides)H(c,x+s*(a*.5-r*.62),y,z,a*.18+r*.29,b-r,d-r*.80);
 }
 // A lock has a short broad base and a finer tip. The overlap points with the guard hairs.
 function lock(p,c,c2,x,y,z,a,b,d,rx,ry,rz){
   const q=joint(p,x,y,z,rx,ry,rz);
   box(q,c,0,-b*.37,0,a,b*.79,d);
   box(q,c2,0,-b*.8,-.025,a*.65,b*.51,d*.77,.042);
 }
 function beam(p,c,a,b,width,depth,extend=.3) {
   const [x,y,z]=b.map((v,i)=>v-a[i]);
   box(p,c,a[0]+x/2,a[1]+y/2,a[2]+z/2,width,depth,Math.hypot(x,y,z)+extend,
       -Math.atan2(y,Math.hypot(x,z)),Math.atan2(x,z));
 }
 // High withers, separate rib basket, narrowed loin and round croup.
 B(coat,0,h*.37,0,w*1.72,h*1.16,L+2.27);
 B(mid,0,h*.8,.11,w*1.53,1.6,L+1.67);
 B(lit,0,h+.05,.27,w*1.03,.56,L+.63);
 B(mid,0,h-.03,L*.29,w*1.3,1.24,L*.38,-.14);
 B(coat,0,db?.34:-.08,L*.248,w*1.97,rib*(db?.71:.81),L*(db?.51:.63),db?.156:0);
 B(mid,0,h*.33,L*.282,2*w,rib*.58,L*.56);
 B(deep,0,-h*(db?.379:.54),L*.26,w*1.66,h*.95,L*(db?.45:.53),db?.36:.04);
 B(coat,0,-h*.53,L*.33,w*1.73,h*.86,L*.44);
 B(hairy?bib:deep,0,-h*.89,L*.32,w*1.32,h*.47,L*.36);
 B(coat,0,-.24,-L*.41,w*1.8,h*1.57,L*.41,.06);
 B(mid,0,h*.53,-L*.43,w*1.62,h*.86,L*.38,.11);
 B(coat,0,0,-L*.548,w*1.41,rib*.68,2.10);
 const tuck=long?2.79:f?.wolf?1.55:db?2.12:sh?1.19:to?1.06:.61;
 B(coat,0,-h*.38+tuck*.59,-L*.175,w*1.61,h*1.32,L*.55,.18*tuck);
 B(hairy?bib:deep,0,-h*.81+tuck,-L*.115,w*1.31,1.53,L*.59,.23*tuck);
 if(f)field.saddle(f,B,w,h,L);
 if(sh||sn){
   const saddle=sh?'302b2b':'41434b',shimmer=sh?'433b38':'555960';
   B(saddle,0,h*.69,-.57,w*1.82,h*.96,L+.43);
   B(shimmer,0,h*1.1,-.66,w*1.27,.65,L+.18);
   B(sh?'554139':'696c73',0,h*1.188,-.73,w*.72,.27,L*.87);
   for(const s of sides){
     B(saddle,s*w*.865,1.27,0,1.04,3.63,L*.76,.032,0,-s*.093);
     B(saddle,s*(w-.16),.58,L*.18,.68,3.36,L*.38,.14);
     B(shimmer,s*w,1.64,L*.25,.26,1.97,L*.37,.06);
     B(shimmer,s*(w-.12),1.49,-L*.22,.48,1.82,L*.41);
     for(let j=0;j<7;j++){
       const t=j/6;
       B(j%2?shimmer:sh?'71513a':'8f9496',s*(w+.03),.6-.83*t,-L*.32+t*L*.62,.135,.85-.17*(j%2),.61,.38,0,-s*.03);
       if(sn)B(j%2?'7d8089':'888e94',s*(w+.133),1.82-.21*(j%3),-L*.29+t*L*.62,.126,.38,.61,.29);
     }
   }
 }
 for(const s of sides){
    // Modelling the plane change at the scapula leaves the loin visibly tucked in profile.
    B(sh?shade:mid,s*(w-.47),.13,L*.362,1.36,rib*.63,3.03,-.23,0,s*.053);
    B(sh?shade:lit,s*(w-.04),1.26,L*.36,.52,rib*.31,1.37,-.35,0,-s*.07);
    B(sh?shade:coat,s*(w-.69),-.32,L*.232,1.51,rib*.65,3.06,-.26,0,-s*.05);
    if(sleek){
      B(coat,s*(w-.19),-.73,L*.319,.63,rib*.43,1.35,-.26);
      B(mid,s*(w+.06),1.12,L*.27,.16,1.57,.69,-.26);
      B(coat,s*(w-.67),.45,-L*.44,1.55,3.37,3.95,.15,0,-s*.09);
      B(lit,s*(w-.42),1.49,-L*.4,.99,1.61,2.31,.23,0,-s*.13);
    }
    if(f&&soft){
       for(let j=0;j<7;j++){
          const z=L*(-.36+j*.108), depth=long?1.92:f.collie?3.21:2.16;
          lock(axis,j%2?coat:lit,j%2?bib:pale,s*(w-.03),-.93-.06*j,z,1.04,depth+.31*Math.cos(j*2),2.23,.48,0,s*.13);
       }
    }else if(!sleek&&!f){
       const fl=sa?3.71:go?3.29:sn?2.52:1.57;
       for(let j=0;j<7;j++){
         const t=j/6, z=L*(-.371+t*.682), le=fl*(.77+.19*t+.16*Math.sin(j*2.26));
         const c=sa?(j%2?mid:lit):go?(j%2?'f8c677':'f6bc68'):sh?mid:j%2?lit:'b6bbc0';
         lock(axis,c,sa?bib:go?(j%2?'ffdd98':'ffe5ad'):sh?lit:'d3d5d2',s*(w-.21+.24*t),-1.19-.45*t,z,1.03,le,2.11,.56-.28*t,.09*s,s*(.083+.041*Math.sin(j)));
         if(sa||go){
           lock(axis,sa?(j%2?coat:lit):mid,sa?lit:'f8c575',s*(w-.48+.34*t),1.71-.37*t,z+.41,.94,le*.99,2.58,.53-.04*t,.061*s,s*.109);
           B(sa?'f0eee7':'ffda89',s*(w+.245),-1.42-.83*t,z+.2,.22,1.41,.81,.38,0,s*.115);
           B(sa?'fffefc':'ffd083',s*(w+.271),-.8-.56*t,z-.31+.23*Math.sin(j*4),.197,1.62+.63*Math.sin(j*2.17),.45,.53,0,s*.092);
           B(sa?'e3e6ed':'f5bb65',s*(w+.24),-2.3-.8*t,z-.45,.183,.98+.54*Math.sin(j*2),.61,.41,0,s*.065);
         }
       }
    }
 }
 // Breast and neck. The collar is set into the ruff.
 group='ruff';
 const neckZ=zf+(sit?.33:1.10), ny=yf+.03;
 const chest=joint(I,0,ny,neckZ-.85,sit?-.21:db?-.182:-.14);
 const C=on(chest);
 C(coat,0,1.95,-.38,w*1.85,6.91+(long?2.42:db?1.34:0),6.52,-.22);
 C(mid,0,3.71,.44,w*1.73,5.13,5.89,-.22);
 C(mid,0,2.12,-1.99,w*1.55,4.94,4.6,-.49);
 C(coat,0,-.53,.33,w*1.84,rib*.86,6.18,-.07);
 C(hairy?bib:mid,0,-1.83,1.89,w*1.71,rib*.8,4.04,-.18);
 C(hairy?pale:coat,0,-2.21,2.63,w*1.38,rib*.65,2.32,-.156);
 C(hairy?bib:deep,0,-3.98,1.72,w*.97,rib*.35,2.47,-.13);
 if(to){
    C(deep,0,-1.16,3.92,3.4,3.46,1.1,-.12);
    C(bib,0,-3.35,3.9,2.84,2.12,.68,-.12);
    C(pale,0,-3.96,3.97,1.41,2.32,.43,-.12);
 }
 for(const s of sides){
    if(f){
       const chestLength=long?4.88:f.collie?5.55:f.wolf?5.10:4.11;
       if(s===1)C(bib,0,-1.92,3.67,w*1.66,4.87,1.27,-.14);
       if(s===1)C(pale,0,-2.56,4.13,w*1.25,4.06,.86,-.15);
       if(soft)for(let j=0;j<5;j++){
          const u=j/4;
          lock(chest,j%2?bib:pale,pale,s*w*(.14+.71*u),-.98+.48*u,4.67-1.07*u*u,
               1.45,chestLength-1.38*u+.24*Math.cos(j*2),.78,-.031+.18*u,0,-s*(.11+.21*u));
          lock(chest,f.collie?pale:j%2?bib:lit,bib,s*(w-.42+.12*j),1.21+.24*j,2.36-j*.92,
               1.58,4.36-j*.21,1.74,-.06+.18*j,0,s*.19);
       }
    }else if(sleek){
       C(mid,s*w*.70,-1.36,1.18,w*.53,4.86,4.32,-.085,0,-s*.11);
       C(coat,s*(w*.58),-2.28,2.32,w*.67,4.79,3.17,-.21,0,-s*.21);
       C(mid,s*(w*.694),-1.82,3.59,.58,3.17,1.11,-.154,0,-s*.24);
       if(db){
         C(bib,s*1.46,-2.52,4.04,1.65,1.54,.60,-.13,-s*.19,s*.31);
         C(pale,s*1.65,-2.37,4.32,1.02,.71,.14,-.12,0,s*.24);
         C(shade,s*1.42,2.58,2.06,1.74,4.56,1.91,-.136,0,-s*.18);
       }else{
         C(deep,s*1.13,-1.59,4.11,1.96,2.07,.82,-.28,0,s*.15);
         C(coat,s*1.41,-1.38,4.29,1.18,2.24,.63,-.26,0,s*.22);
       }
    }else{
       const r=sa?1.13:go?1:sh?.89:.87;
       for(let j=0;j<5;j++){
         const t=j/4,x=(.46+t*3.05)*r;
         const zz=4.0-t*t*.93;
         lock(chest,j%2?bib:pale,j%2?pale:bib,s*x,-1.44+t*.69,zz,1.43,r*(4.27-1.66*t+.27*Math.cos(j*3.86)),1.07,-.094+.078*t,0,-s*(.06+t*.18));
         lock(chest,sa?lit:sh?lit:sn?lit:j%2?'ffd28b':'ffd895',bib,s*(x+.09),-.83+.86*t,zz+.23,1.21,r*(3.33-1.18*t),.84,-.194+.15*t,0,-s*(.06+.148*t));
       }
       for(let k=0;k<4;k++){
         const x=r*(3.25+.13*k);
         lock(chest,k%2?mid:lit,sa?pale:lit,s*x,1.98-.28*k,2.01-1.02*k,1.37,r*(4.5+.37*Math.sin(k*2)),1.68,-.08+.17*k,0,s*.217);
         if(sa)lock(chest,lit,pale,s*(x-.11),3.85,.67-k*1.16,1.76,3.92,2.37,.27,0,s*.32);
       }
       if(sh)C('2f2929',s*2.32,1.61,-3.25,2.85,4.05,3.03,-.29,0,-s*.22);
    }
 }
 group='collar';
 const scarf=joint(I,0,ny+(sleek?1.81:1.37),neckZ+.32,sleek?.283:.211);
 const sx=f?f.def.collar:db?.887:to?1.116:giant?1.018:sn?.924:sh?.973:sa?1.085:1.018,sz=f?long?.91:1:db?.946:to?1.094:giant?1.016:sn?.932:1.018;
 // Rescale the finished collar in the horizontal plane; stitching, clasp and medal stay attached.
 const start=out.length;
 neckwear('golden',scarf,box,0);
 for(const o of out.slice(start)){
    o.b[9]*=sx;o.b[11]=scarf[11]+(o.b[11]-scarf[11])*sz;
    o.size[0]*=sx;o.size[2]*=sz;
 }
 // Articulated stifle, hock, distinct carpal pads and the four slightly staggered toes.
 function foot(p,back) {
   const P=on(p), width=fore*(back?1.12:1.19), len=(to?3.45:db?2.94:3.17)*(back?.96:1);
   const tone=f?bib:db?bib:sn?bib:go?'facb82':sa?mid:sh?lit:mid;
   const toe=f?pale:db?'c87437':sn?'efece5':go?'ffe5af':sa?lit:sh?'edbc78':'d88759';
   P(tone,0,-.13,.28,width*.92,1.67,len*.79);
   P(sa?bib:sn?'9fa1a1':db?'8e4123':deep,0,-.66,.22,width,.71,len*.84);
   P(tone,0,.26,-.14,width*.82,1.17,len*.62,.13);
   for(let k=0;k<4;k++){
      const t=k-1.5,side=Math.abs(t)>1;
      P(side?tone:toe,t*width*.239,-.41,1.14-(side?.18:0),width*.254,side?1.1:1.27,1.73,.09,-t*.029);
      P(toe,t*width*.242,-.56,1.82-(side?.18:0),width*.219,.87,.63,.14,-t*.023);
      P(db||to||sh?'48342b':sa?'93816f':'9d7158',t*width*.242,-.854,2.107-(side?.18:0),.231,.249,.276,-.11);
      P('6c4845',t*width*.221,-1.078,1.39-(side?.17:0),width*.194,.1,.73);
   }
   P('80514a',0,-1.078,.01,width*.59,.095,1.1);
   if(sn||sa)for(const s of sides)P(bib,s*width*.34,-.12,.81,.81,1.03,1.72,.41,0,.104*s);
 }
 const xx=f?f.def.stance:to?2.75:db?2.06:giant?2.38:sn?2.18:2.37, hh=f?f.def.stance:to?2.76:db?2.05:giant?2.42:sn?2.22:2.38;
 const sy=yf-(low?1.31:1.92),hyb=sit?3.48:yb-(low?1.57:2.29), hzb=sit?(low?zb+.84:-2.72):zb+.38;
 for(const s of sides){
   group='haunch'+s;
   const x=s*(sit?hh+.54:hh),thick=fore*(db?1.56:sh?1.61:1.55);
   const seat=joint(I,x,hyb,hzb,sit?-.42:-.29),R=on(seat);
   const hu=sit?5.04:low?5.15:f?.wolf?7.01:6.51;
   R(coat,0,.43,.05,thick,hu,4.62);
   R(mid,s*.24,1.28,.45,thick*.91,hu*.84,3.92,-.04);
   R(lit,s*.43,1.99,.23,thick*.80,hu*.55,3.67,.12);
   R(deep,-s*.12,.06,-1.19,thick*.89,hu*.82,3.48,.21);
   R(coat,s*.47,.15,-.97,thick*.76,hu*.87,2.87,.29);
   R(mid,s*thick*.46,.26,.66,.51,hu*.58,2.76,-.125);
   R(lit,s*(thick*.47+.225),1.03,1.18,.17,hu*.34,1.31,-.215);
   R(coat,s*(thick*.47+.143),-.53,-.09,.29,hu*.5,1.7,-.11);
   if(!sleek&&(!f||soft)){
     for(let k=0;k<4;k++)lock(seat,k%2?lit:mid,hairy?bib:lit,s*(.19+.43*k),1.67-.22*k,-2.16+.32*k,
       1.53,(sit?3.53:sa?5.69:go?5.24:4.18)-.23*k,1.71,sit?.98-.04*k:.47-.055*k,0,s*(sit?.225:.086));
     if(sa||go)for(let k=0;k<3;k++)lock(seat,sa?mid:'f9c57c',bib,s*(.23+.46*k),1.18,-2.81+.25*k,1.11,(sit?3.02:4.61)-.56*k,1.47,sit?1.02:.37,0,s*(sit?.253:.051));
   }
   if(sit){
     const shift=low?hzb+2.72:0;
     F(coat,x,1.58,-2.42+shift,thick*.89,2.71,4.37);
     F(db||low?bib:hairy?bib:lit,x,1.19,-1.63+shift,thick*.73,2.09,3.66);
     foot(joint(I,x+.092*s,1.13,-.48+shift,0,s*.13),true);
   }else{
     const knee=zb+(sh?2.02:f?.wolf?1.85:db?1.62:1.29), hk=zb-(sh?1.84:f?.wolf?1.56:db?1.34:.86);
     const legY=hyb*.73, ankle=long?4.16:f?.wolf?4.71:low?2.41:sh?3.43:db?3.91:3.22;
     beam(I,coat,[x,hyb,zb],[x,legY,knee],fore*1.25,3.51,.76);
     beam(I,db?shade:mid,[x,legY,knee],[x,ankle,hk],fore*1.03,fore*1.17,.92);
     beam(I,db?bib:lit,[x-s*.097,legY-.72,knee+.33],[x,ankle-.21,hk+.57],fore*.91,fore*.76,.52);
     F(db?bib:hairy?lit:coat,x,ankle,hk,fore*1.01,1.99,2.12,.1);
     F(f?bib:db?cream:sn||sa?bib:lit,x,(ankle+1.18)/2,hk+.10,fore*.89,ankle+.25,1.91,-.09);
     if(sn||sa)for(let j=0;j<3;j++)lock(I,lit,bib,x+s*(j===1?.74:.29),ankle+.77,hk+.51-j*.64,.96,2.94,.89,.18,0,.12*s);
     foot(joint(I,x,1.13,hk+.21,0,-s*.032),true);
   }
   group='shoulder'+s;
   const P=on(joint(I,s*xx,sy,zf));
   if(low){
     P(coat,0,.27,0,fore*1.38,4.65,3.52,.157);
     P(lit,s*.65,.81,.12,fore*.85,3.22,2.72,.16);
     P(coat,s*.28,-.38,-.17,fore*1.23,3.8,3.14,.19);
     group='foreleg'+s;
     P(bib,0,-2.29,.08,fore*1.12,2.67,2.38,-.13);
     P(pale,s*.19,-2.97,.54,fore*.79,2.09,1.87,-.21);
     group='paw'+s;
     foot(joint(I,s*(xx+.13),1.13,zf+.64,0,s*.17),false);
     continue;
   }
   P(coat,0,.13,0,fore*1.37,5.44,3.55,.204);
   P(mid,s*.35,.31,.07,fore*1.16,4.86,3.04,.148);
   P(lit,s*.71,.95,.18,fore*.83,3.45,2.63,.183);
   P(coat,s*.36,-.87,-.59,fore*1.21,3.31,2.62,.226);
   P(deep,0,-2.23,-.57,fore*.99,2.49,2.51,.26);
   group='foreleg'+s;
   const x2=s*xx,shin=sy-2.56,tint=f?bib:db?bib:sn||sa?bib:lit;
   F(coat,x2,shin-.14,zf-.37,fore*1.12,2.71,2.52,-.19);
   beam(I,db?shade:mid,[x2,shin,zf-.26],[x2,1.81,zf+.22],fore*.96,fore*1.04,.7);
   F(tint,x2,(shin+1.89)*.5,zf+.041,fore*.97,shin-1.18,fore*.96,-.106);
   F(f?bib:db?cream:hairy?bib:mid,x2,1.95,zf+.13,fore,1.91,fore*.99,.055);
   F(f?pale:db?'df803c':sn||sa?lit:go?'ffdd9d':lit,x2,3.01,zf+fore*.49,fore*.67,2.74,.36,.005);
   if(db||sh)F(coat,x2,shin-.35,zf+.63,fore*.95,1.45,.71,.015,0,-.17*s);
   if(hairy&&!f)for(let j=0;j<(sn?5:3);j++){
     const a=j*(sn?1.25:1.01);
     lock(I,j%2?sn?'c5c9c9':lit:go?'ffdc9c':bib,sa||sn?pale:'ffe4ad',x2+s*.78*Math.sin(a),shin+.46,
          zf-(sn?.89:1.42)*Math.cos(a*(sn?1:.64)),1.08,shin-1.47+.28*Math.cos(j*2),1.17,sn?.036:.20,0,s*.076);
   }
   group='paw'+s;
   foot(joint(I,x2,1.13,zf+.23,0,s*.049),false);
 }
 // Overlapping, swept segments. A Samoyed curls over one hip; the shepherd's brush drops to the hock.
 if(f)field.tail(f,tailBase,sit,select,on,lock);
 else {
 let v=tailBase;
 const paths={
   golden:   [-.08,-.27,-.38,-.34,-.26,-.12,.01,.13,.24,.42],
   shepherd: [-.53,-.66,-.73,-.81,-.74,-.61,-.46,-.22,.00,.18],
   tosa:     [-.34,-.54,-.71,-.88,-1.04,-1.08,-.91,-.7,-.44,-.21],
   samoyed:  [.71,1.34,1.88,2.28,2.59,2.89,3.04,3.33,3.56,3.91,4.19,4.53],
   schnauzer:[.67,.89,1.12,1.36,1.60,1.87,2.14,2.38],
   doberman: [.14,.34,.54,.69,.84,1.04,1.25,1.45,1.63,1.79]
 };
 const segments=paths[kind];
 for(let j=0;j<segments.length;j++){
   const u=j/(segments.length-1);
   const len=(sit?1.24:sh?1.43:to?1.21:go?1.49:sa?1.15:db?1.18:1.08)*(1.09-.18*u);
   const pitch=sit?-.19+.30*u:segments[j];
   const yaw=sit?.83+2.56*Math.sin(u*1.53):sa?.19+.56*u:sh?.12-.37*u:.115*Math.cos(3.7*u);
   const seg=joint(I,...v,pitch,yaw),T=on(seg);
   group='plume-'+j;
   const width=(go?2.93:sa?3.61:sh?2.62:sn?1.83:db?1.14:1.56)*(1-.78*u*u);
   const c=sh?(u>.71?'282429':'493c35'):db?shade:to?coat:sn?deep:go?mid:lit;
   T(c,0,0,-len*.48,width,width*.79,len+.51);
   T(sh?'30292c':db?coat:to?mid:sn?coat:lit,0,width*.31,-len*.45,width*.79,width*.44,len+.46);
   if(sa&&!sit){
      const size=width*.90+.16;
      T(lit,0,-.27,-len*.47,width*1.10,size*1.15,len+1.05,.18);
      T(mid,0,-.77,-len*.46,width*.97,size*.98,len+1.26,.21);
      T(pale,0,-.86,-len*.77,width*.72,size*1.035,len+.73,.33);
      for(const side of sides){
        const step=1.98+.42*Math.cos(j*2.91)-u*.73;
        lock(seg,j%3===2?lit:mid,j%2?pale:lit,side*width*.412,.08,-len*.74,.977,step,1.71,.99,-.104*side,side*.114);
        T(j%3===0?shade:lit,side*width*.48,.66,-len*.57,.88,size*.46,len+.91,.152);
      }
   }else if(!sleek){
      const plume=(go?3.68:sh?1.89:sa?2.91:1.13)*(.23+.77*Math.sin(Math.PI*u))*(sit?.41:1);
      T(sh?mid:sn?lit:go?'f9c477':mid,0,-width*.32-plume*.26,-len*.52,width*.94,plume*.79+.49,len+.71,.20);
      T(sh?(j>6?shade:lit):sn?bib:sa?bib:'ffdc9a',0,-width*.29-plume*.65,-len*.72,width*.74,plume*.74+.37,len+.52,.36);
      if((go||sa)&&j>0&&j<segments.length-1)for(const s of sides)
        T(j%2?sa?pale:'ffe3a2':sa?coat:'fdd486',s*width*.303,-width*.27-plume*.49,-len*.88,width*.36,plume*(j%2?.995:1.13),len*1.03,.59,0,-s*.13);
   }
   v=pos(seg,0,0,-len);
 }
 }
 // Skull, cheek and stop. The small glassy eyes stay on the eyelid plane during head movement.
 const head=joint(I,0,hy,hz,go?.073:sh?.041:to?.097:.056,0,go?-.053:gray?.008:sn?.047:sa?-.042:0);
 const H=on(head);
 group='head';
 if(f)field.face(f,head,select,on,lock,hull,wide);
 else {
 const skull=to?6.62:db?5.33:sa?6.39:5.91;
 const cap=go?mid:sh?'644330':sn?deep:sa?mid:coat;
 const rootColor=sh?'b26933':db?coat:sa?lit:mid;
 hull(head,rootColor,0,.04,-.41,wide*1.97,skull,6.85,.79,cap);
 H(cap,0,1.78,-.49,wide*1.82,2.16,6.11,.072);
 H(sh?shade:sn?'565962':lit,0,skull*.478,-.73,wide*1.53,1.33,5.01,.045);
 H(sh?'493a32':sn?'777981':lit,0,skull*.56,-.84,wide*1.05,.52,3.81,-.023);
 H(to?mid:sa?pale:sh?'775034':sn?'63666c':lit,0,2.31,1.97,wide*1.49,1.52,2.15,.24);
 H(cap,0,.54,1.56,wide*1.71,4.17,3.49,.013);
 H(rootColor,0,-.52,2.32,wide*1.63,3.69,1.95,-.046);
 H(to?deep:db?shade:sh?mid:cream,0,-2.07,-.31,wide*1.77,2.51,5.69,-.073);
 H(cream,0,-2.57,1.12,wide*1.53,1.62,4.05,.053);
 H(sn?lit:sh?maskColor():db?coat:sa?pale:mid,0,.79,2.82,wide*.88,2.82,1.28,.13);
 function maskColor(){return sh?'393033':db?'29242a':to?'583331':sn?'585759':mid}
 const ex=go?2.41:sh?2.15:sa?2.35:sn?2.07:db?1.95:2.77;
 const ey=to?.61:sa?.47:sn?.49:go?.68:.62;
 const ez=3.568;
 for(const s of sides){
    H(rootColor,s*(wide-.51),.14,1.21,1.26,skull*.68,3.34,-.02,-s*.21,-s*.059);
    H(sa?lit:db?coat:sh?lit:mid,s*(wide-.51),-.61,1.84,1.31,skull*.542,2.81,.06,-s*.36,-s*.12);
    H(sh?bib:db?cream:to?deep:cream,s*(wide-.99),-1.43,2.47,1.86,2.63,1.82,.06,s*.23,-s*.24);
    H(sh?mid:db?shade:to?deep:sn?bib:cream,s*(wide-1.37),-1.83,2.97,1.33,2.38,1.19,.09,s*.22,-s*.21);
    H(sh?'e1a05c':db?coat:to?mid:sn?lit:sa?lit:'f9c574',s*(wide-1.18),-.29,2.93,1.75,1.53,1.23,.063,s*.17,-s*.07);
    if(sh){
       H('49352b',s*1.71,2.34,1.15,2.16,1.47,3.96,.19,s*.12,s*.28);
       H('714e35',s*1.36,1.76,2.73,1.39,2.31,1.19,.13,s*.06,-s*.51);
       H('443333',s*1.35,.87,3.19,1.15,2.08,.94,-.027,0,-s*.51);
       H('efae65',s*2.91,1.23,2.86,.86,1.81,1.07,.08,s*.39,-s*.19);
       H('453537',s*2.15,.57,3.43,1.83,.91,.48,.025,-s*.035,s*.152);
       H('393135',s*1.61,.02,3.64,1.36,.82,.43,.021,s*.08,s*.29);
       H('e6a757',s*2.69,-.66,3.391,.77,.66,.64,.093,s*.13,.22*s);
       H('efbf76',s*2.66,-1.21,3.547,1.22,.64,.41,.05,s*.19,.16*s);
    }
    if(sa||sh||go){
       const thickness=sa?1.14:sh?.69:.49;
       for(let j=0;j<(sa?5:3);j++){
         const f=j*.21;
         lock(head,j%2?lit:sa?mid:go?'f6b668':bib,sa?pale:go?'ffdc99':bib,
              s*(wide-.42+j*.057),.59-.31*j,1.72-j*.82,1.29*thickness+.35,
              (2.91+.31*Math.cos(j*3))*thickness+.66,1.78,.34+f*.36,-s*.12,-(go?.08:-.24)*s);
       }
    }
    if(sa){
       for(let j=0;j<4;j++){
         lock(head,j%2?pale:lit,j%2?'f6f2e8':'fffdf7',s*(3.02+.22*j),1.68-.31*j,2.01-.57*j,1.67,2.24+.37*j,1.62,.31,-s*.03,s*.39);
       }
       H('f0e2d4',s*2.61,-.13,3.466,1.46,.48,.32,.05,0,s*.12);
       H('fffdf7',s*2.66,-.43,3.551,1.71,.52,.17,.05,0,s*.149);
    }
    if(to){
       H('93432c',s*2.44,2.33,2.85,2.27,.6,.95,.2,s*.11,s*.134);
       H('d8894c',s*2.32,2.19,3.02,2.22,.39,.86,.2,s*.16,s*.138);
       H('9e4f2f',s*3.78,.98,2.7,1.29,.84,1.11,-.13,s*.46,-s*.51);
       H('8d432b',s*1.37,2.2,3.15,.31,1.39,.41,.32,-s*.29,-s*.26);
       H('bc6840',s*1.11,2.16,3.19,.36,1.37,.55,.34,-s*.28,-s*.24);
       H('88412e',s*3.64,-.84,3.26,.93,1.72,.79,-.024,.09*s,.14*s);
    }
    const dark=sh||db||to;
    const skin=sh?'4a3530':db?'25222a':sa?'fffaf1':sn?'737579':go?'f8c275':'9f5033';
    H(skin,s*ex,ey,3.314,1.78,1.41,.542,0,s*.038,0);
    H(go?'edac5e':sa?'ede4d2':sh?'905530':db?'19191e':sn?'494850':'954327',s*ex,ey+.646,3.409,1.88,.76,.48,0,s*.093,s*.154);
    group='brow'+s;
    if(gray){
       // A rounded silver crest and fine white tufts that fall past the outside of the eye.
       for(let j=0;j<6;j++){
          const t=j/5, x=.98+2.4*t, y=1.61+.13*Math.sin(t*3.14)-.69*t*t;
          H(j%2?'d6d8d5':'e7e8e2',s*x,y,3.86-.42*t,.82,1.02-.18*t,1.39,-.11,s*.09,-s*(.06+.25*t));
          H(j%2?'f8f6ed':'ebeee9',s*(x+.06),y+.03,4.35-.50*t,.65,.54,1.08,.04,s*.09,-s*(.05+.33*t));
          if(j>=4)lock(head,'e2e3de','f2f2eb',s*x,y,4.18-.43*t,.69,j===5?1.13:.72,.7,-.04,s*.08,s*.13);
       }
       group='head';
       H('a4a6a5',s*2.39,-.17,3.55,1.23,.27,.29,0,.11*s,-.12*s);
    }else if(sn){
       // Hard arched brows, longer on the inside; room left for the catchlight.
       for(let j=0;j<5;j++){
         H(j%2?'e1e2d9':'f2f1e9',s*(1.09+j*.487),1.41+.14*Math.sin(j*.81),3.87-.07*j,
             .81,1.09-.082*j,1.42,-.23,s*.068,s*(.235-j*.078));
         H(j%2?'f5f4ec':'c9cdcb',s*(1.13+j*.49),1.55+.12*Math.sin(j*.81),4.31-.09*j,
             .52,.44,1.01,-.26,s*.058,s*.14);
       }
    }else{
       const c=db?bib:sh?'f5b867':go?'ffda88':sa?'fffdf8':to?mid:lit;
       const cy=db?1.74:to?1.41:sa?1.45:1.58;
       H(c,s*(ex+.045),cy,3.414,db?1.19:1.66,db?.70:.57,.51,.019,s*.14,s*(to?.21:sh?.174:-.065));
       H(db?pale:go?'ffdf94':sh?'f5cb81':sa?'f5efe5':'d87b4a',s*(ex-.12),cy+.13,3.605,
         db?.7:1.13,db?.41:.28,.19,0,s*.085,s*(to?.21:sh?.174:-.065));
       if(go)H('f9ce77',s*2.13,2.01,3.24,1.54,.48,.51,.07,s*.13,-s*.068);
    }
    group='head';
    if(db){
       H('b4552b',s*2.71,-1.22,2.87,1.17,1.42,1.51,-.016,s*.23,-s*.13);
       H('df823d',s*2.47,-1.15,3.393,1.13,.74,.63,.14,s*.32,-s*.21);
       H('29232a',s*2.44,-.43,3.14,1.01,.64,.94,0,s*.24,.16*s);
    }
    group='eye'+s;
    const e=joint(head,s*ex,ey,sh?3.678:ez,0,s*.041,s*(dark?.121:.046)),E=on(e);
    const f=go?1:sa?1.018:sh?.983:db?.954:to?.97:1.0;
    // The first block center is the blink pivot, as in the approved retriever.
    E(dark?'251a19':'3e291e',0,0,.067,.829*f,.59*f,.136);
    E('271b19',0,.011,.075,.703*f,.817*f,.149);
    E('201717',0,.016,.078,.415*f,.932*f,.148);
    E('171213',0,.026,.138,.766*f,.60*f,.095);
    E('161313',0,.036,.146,.589*f,.80*f,.094);
    E('100e10',-.021*s,.035,.164,.54*f,.64*f,.103);
    E(dark?'77402a':'5f3623',.019,-.295*f,.197,.356*f,.106,.047);
    E('fff8db',-.123*f,.157*f,.231,.151,.154,.054);
    E('fffbf8',-.143*f,.184*f,.247,.083,.088,.025);
    if(dark)E('d9945c',.179,-.193,.212,.10,.058,.03);
    group='head';
 }
 // Ear roots remain separated from the skull so that the DTN ear channel can rotate them.
 for(const s of sides){
   group='ear'+s;
   if(go||to||sn){
     const hinge=joint(head,s*(wide-.37),go?2.21:to?2.06:2.57,go?-.19:sn?.76:-.34,
       go?-.13:sn?-.38:-.081,s*(go?.088:.18),s*(go?.209:sn?.39:.343));
     const E=on(hinge);
     if(sn){
        E(ear,s*.28,-.03,-.21,3.57,1.93,3.94,0,s*.13,-s*.26);
        E('575962',s*.34,.59,-.16,2.85,.86,3.04,-.15,s*.03,-s*.21);
        E('797b81',s*.39,1.01,.06,1.97,.33,2.23,-.18,0,-s*.21);
        E('303138',s*.68,-1.12,1.08,3.02,2.83,2.13,.01,s*.33,-s*.32);
        E('444750',s*.61,-.91,1.89,2.87,1.91,1.12,.05,s*.31,-s*.24);
        E('3e4249',s*.62,-2.13,1.52,2.03,1.67,1.43,-.095,s*.31,-s*.18);
        E('303039',s*.34,-2.84,1.65,1.11,1.25,.93,.03,s*.27,-s*.21);
        E('63666d',s*.29,-.52,2.47,1.08,.31,.21,.03,s*.24,-s*.16);
     }else{
        E(go?'dc903b':'904127',s*.44,-1.37,-.36,1.92,3.88,4.23);
        E(go?'e79d41':'a95531',s*.19,-.35,-.29,2.06,2.06,3.97,.066,0,-s*.07);
        E(mid,s*.03,.44,-.43,1.71,.86,3.16,.05,0,s*.07);
        E(go?'db8937':'733225',s*.63,-1.99,-.45,1.75,3.63,4.63,-.057);
        E(go?'e29340':'88402b',s*.56,-1.72,1.44,1.62,2.86,1.44,.15,-s*.078,-s*.04);
        E(go?'efaa53':'9c4c30',s*.49,-.64,1.76,1.28,1.62,.94,.17,0,-s*.145);
        E(go?'efaa53':'a95a39',s*1.34,-1.17,.67,.57,2.39,1.71,.16);
        E(go?'d68a33':'743324',s*1.36,-1.86,-1.01,.56,2.65,1.54,.18);
        E(ear,s*1.18,-2.16,-1.84,.81,2.98,1.47,.16);
        group='ear-tip'+s;
        const tip=joint(hinge,s*.83,-2.78,-.094,-.081,0,s*(go?-.421:-.478)); const T=on(tip);
        T(ear,0,-.65,.25,1.82,2.38,4.36);
        T(go?'c4792b':'753027',s*.072,-1.68,.42,1.67,2.36,3.64);
        T(go?'d8873b':'8e3c27',s*.052,-1.18,1.28,1.68,2.45,2.52);
        T(ear,s*.084,go?-2.91:-2.53,.97,1.39,1.51,2.21);
        if(go){
           for(let j=0;j<5;j++){
              lock(tip,['e89b41','d68632','db8e36','c6782c','bc7028'][j],
                 j%2?'d18834':'c4772a',s*(.86+.073*Math.sin(j)),.26-j*.04,1.93-j*.864,
                 .54,3.36+.73*Math.sin(j*.99)+.21*(j%2),1.09,-.12+.11*j,0,-s*.113);
           }
           T('d98530',s*.02,-3.46,.92,1.13,1.35,1.83,-.15);
           T('c9772b',s*.04,-4.09,.98,.81,.77,1.27,-.087);
           T('e19a43',s*.36,-.79,2.28,.78,1.84,.73,.12);
        }else{
           T('622c25',s*.78,-1.82,.52,.32,1.95,2.87,-.04);
           T('8c432d',s*.31,-2.83,1.09,.91,1.11,1.14,-.09);
        }
     }
   }else{
     // Stepped, inward cupped ears. The Samoyed's are shorter and lined in pale fur.
     const earY=sa?2.31:sh?2.09:1.94;
     const E=on(joint(head,s*(wide-(sa?1.13:.96)),earY,-.62,-.076,s*(sh?.286:db?.218:.22),-s*(sa?.282:sh?.177:.13)));
     const a=sa?3.39:sh?3.23:2.25,ht=sa?3.68:sh?5.48:5.73;
     const lining=sa?'edc7af':db?'7f544f':'b77459',skin=sa?'ebbba3':db?'573b38':'905540';
     const n=sa?5:6;
     for(let j=0;j<n;j++){
       const t=j/(n-1),x=(db?.27:.11)*s*t*t, ww=a*(1-.77*Math.pow(t,1.24)),y=t*ht,deep=2.22-t*.96;
       E(sa?mid:ear,x,y,-.17,ww,ht/(n-1)+.51,deep,.061);
       E(sa?bib:db?mid:'544038',x+.03*s,y-.08,-deep*.45,ww*.89,ht/(n-1)+.20,deep*.46,.02);
       if(j<n-1){
         E(j===0||j===n-2?skin:lining,x,y,deep*.442,ww*.67,ht/(n-1)+.26,.29);
         E(sa?'fae3ca':db?'413036':'75402f',x-s*ww*.149,y,deep*.51,ww*.25,ht/(n-1)+.1,.17);
         for(const sign of sides)
            E(sa?lit:sign>0?ear:sh?'574238':'33323a',x+s*sign*ww*.413,y,deep*.451,
               ww*.234,ht/(n-1)+.32,.64,0,0,s*sign*.087);
       }
     }
     E(sa?lit:db?shade:'30282a',-.16*s,.12,.74,a*.93,1.39,1.51,.11);
     for(let j=0;j<3;j++)E(sa?pale:sh?(j===0?mid:lit):coat,s*(.07-.36*j),.64+.21*j,1.09,
        .49,1.37+.12*j,.56,.031,.12*s,-s*(.28-.073*j));
   }
 }
 }
 // The canines share a nose construction, not a muzzle length or profile.
 group='head';
 const noseY=long?-.91:go?-.70:sa?-.62:to?-.73:db?-.91:sh?-.77:-.68;
 const upper=f?bridge:go?'f9c772':sa?'fffdfa':sh?'3c3536':to?'603d37':db?'26252c':'a1a4a6';
 const lip=f?.wolf?'211a20':f?'362328':gray?'363338':to?'2b2024':db||sh?'201c20':'4d2923';
 const length=nz-3.1;
 // Graduated bridge with distinct stop, covered smile corners and lip pigment.
 if(long){
   H(pale,0,.13,4.98,2.31,1.33,4.88,.19);
   H(cream,0,-.43,7.12,2.01,1.06,5.42,.11);
 }
 H(upper,0,-.114,3.88,nw*1.34,1.37,2.11,.36);
 H(bridge,0,noseY-.13,3.2+length*.5,nw*1.57,1.39,length+.44,.079);
 H(upper,0,noseY+.27,3.45+length*.454,nw*1.32,.74,length*.93,.052);
 H(bridge,0,noseY-.54,nz-length*.405,nw*1.85,1.43,length*.91,.034);
 H(cream,0,noseY-1.07,nz-length*.351,nw*1.89,1.11,length*.797,.018);
 if(!gray)H(lip,0,-2.13,3.26+length*.5,nw*1.96,1.19,length-.13,.07);
 const smiling=go||sa||f?.shiba||f?.husky||f?.collie, gap=smiling?.098:sh?.075:db?.055:.012;
 if(!gray)H('3f2124',0,-2.53,3.85+length*.42,nw*1.77,.98+gap*1.5,length*.85,gap*.47);
 if(gray){
    // End the closed mouth inside the whiskers. The sides of the muzzle have no raised lip.
    H('c6c8c7',0,-2.25,5.96,3.68,.77,4.22);
    group='jaw';
    H('e6e7e3',0,-2.69,nz+.19,2.45,.55,.57);
    group='head';
    H(lip,0,-2.43,nz+.46,1.34,.16,.15);
    for(const s of sides)H(lip,s*.83,-2.49,nz+.435,.55,.16,.15,0,0,-s*.23);
 }
 for(const s of sides){
   const cheek=sa?'fffdf2':go?'ffe2a0':sh?'463938':sn?bib:to?'573936':cream;
   const tipColor=f?pale:sh?'54403b':go?'ffe8b8':sa?'fffcf7':sn?pale:db?'cb6b34':'4c3332';
   if(!gray){
     H(lip,s*(nw+.19),f?.wolf?-2.23:-1.73,4.24,.58,.64,2.51,f?.wolf?.015:.337,s*-.19);
     H(lip,s*(nw+.011),-2.22,nz-length*.414,.44,.67,length*.74,f?.wolf?.014:.118,-s*.044);
   }
   H(sh?'53403a':go?'fac87a':to?bridge:sa?lit:cream,s*(nw-.094),-1.13,4.19,1.07,1.24,2.28,.216,-s*.235);
   H(cheek,s*nw*.729,noseY-.73,nz-length*.5,nw*.82,1.48,length*.77,.126,-s*.095,-s*.073);
   H(tipColor,s*nw*.568,noseY-1.03,nz-.69,nw*1.07,1.21,1.97,.032,-s*.03,.134*s);
   H(tipColor,s*nw*.419,noseY-1.28,nz+.12,nw*.72,.82,.66,.021,0,s*.155);
   if(!gray)H(lip,s*nw*.56,-2.41,nz-.218,nw*.86,.24,.83,.063,0,s*.14);
   if(f?.wolf){
      H(shade,s*.61,-.17,5.16,1.35,1.04,3.43,.16,-s*.065);
      H(coat,s*.89,-.49,6.94,1.33,.93,2.72,.084,-s*.097);
      H(cream,s*1.83,-1.34,4.64,1.11,1.39,2.95,.12,-s*.16);
      H(cream,s*1.87,-1.66,5.82,.69,.83,2.12,-.08,-s*.054);
      H('393033',s*1.69,-1.55,7.51,.56,.79,1.61,-.17,-s*.098);
      // Upper canine stays fixed as the lower jaw opens.
      H('d3bda0',s*1.73,-2.31,nz-.27,.58,.49,.72,.08,0,-s*.12);
      H('f3e1c2',s*1.69,-2.64,nz-.29,.48,.37,.56,.09,0,-s*.12);
      H('fff2d7',s*1.63,-2.93,nz-.34,.32,.32,.39,.17,0,-s*.15);
      H('fff6df',s*1.57,-3.17,nz-.42,.16,.23,.21,.24,0,-s*.16);
   }
   if(gray){
      // A low, parted moustache. Its longest ends overlap the sides of the chin.
      for(let j=0;j<6;j++){
         const x=[.56,1.02,1.51,1.97,2.24,2.48][j], z=[8.23,8.09,7.84,7.29,6.49,5.62][j];
         const len=[1.12,2.17,3.26,3.44,3.13,2.84][j];
         lock(head,j%2?'e6e6df':'f0eee7',j%2?'d2d4d0':'dfe2dd',s*x,-1.43+j*.066,z,
              .92,rest?len*.78:len,1.08,.025+j*.016,s*.09,s*(.27-.031*j));
         lock(head,j%2?'c4c8c8':'d0d4d2',j%2?'edece5':'e3e5e0',s*x,-2.16, z-.54,
              1.08,(rest?2.28:3.41)-.20*j,1.55,.12,0,s*.078);
      }
   }else if(!sn){
      const c=f?'a18f83':sa?'dac8bc':go?'dfa764':sh?'241d22':to?'2a2022':'803d25';
      for(const [x,y,r] of [[.816,-.85,.157],[.66,-1.14,.126],[.9,-1.24,.117]]){
         H(c,s*nw*x,noseY+y,nz+.311,r,r,.069,.01);
      }
      if(db||sh)H(db?'504650':'675451',s*nw*.63,noseY+.42,nz-2.61,.38,.27,2.11,.09);
   }else{
      // Wiry pepper-and-salt beard, with a parted moustache that clears the nose.
      for(let j=0;j<5;j++){
         const t=j/4;
         const b=joint(head,s*(.34+2.18*t),-1.18+.18*t,7.84-2.83*t,.127,s*.262,s*(.14+.18*t));
         lock(b,j%2?'dce0df':'f0efe7',j%2?'eaece8':'c1c5c8',0,0,0,1.095,3.23-1.24*t+.37*Math.sin(j*2.24),1.49,.074,0,.087*s);
         lock(head,j%2?'b5b9bb':'cbcece','e1e2df',s*(.29+2.13*t),-2.38+.32*t,6.91-2.38*t,1.03,3.38-1.29*t+.19*Math.cos(j*2.9),1.57,.138,0,s*.13);
      }
   }
   if(to){
      H('6c4032',s*2.73,-1.41,4.78,1.58,2.17,3.46,.126,-s*.11,-s*.21);
      H('513332',s*2.38,-2.09,5.79,1.97,2.39,3.31,.11,-s*.055,-s*.17);
      H('3d2a2a',s*2.22,-2.92,5.74,1.79,1.43,2.83,-.019,0,-s*.051);
      H('322229',s*2.13,-3.57,5.57,1.24,.67,1.93,.057);
      H('8c4a34',s*2.79,-.82,4.42,1.24,1.05,1.86,.17,-.136*s,.24*s);
   }
 }
 const noseWidth=f?long?1.99:f.beagle?2.69:f.shiba?2.24:f.wolf?2.93:2.36:to?3.34:db?2.34:sh?2.47:sn?2.83:sa?2.53:2.76;
 const noseBox=on(joint(head,0,noseY,nz+.19));
 const N=(...args)=>{noseBox(...args).nose=true};
 N('34282a',0,.02,0,noseWidth,1.27,1.13);
 N('211c20',0,-.17,.07,noseWidth*.9,1.49,1.13);
 N('30292a',0,.3,.092,noseWidth*.84,.87,1.14);
 N('241c1d',0,-.66,.18,noseWidth*.68,.72,.8);
 N('251b1e',0,-.94,.18,noseWidth*.4,.53,.64);
 N(lip,0,-1.32,.344,.127,.78,.127);
 N('514445',-.12,.525,.667,noseWidth*.67,.147,.088);
 N('776662',-noseWidth*.213,.57,.708,noseWidth*.21,.097,.062);
 for(const s of sides){
    N('120f13',s*noseWidth*.313,-.197,.652,noseWidth*.19,.344,.132,0,0,.249*s);
    N('191618',s*noseWidth*.347,-.056,.655,noseWidth*.13,.32,.092);
 }
 group='jaw';
 const jaw=joint(head,0,-2.479,3.57,gap);
 const J=on(jaw);
 J(sh?shade:to?deep:db?shade:sn?bib:cream,0,-.44,length*.336,nw*1.802,1.17,length*.874);
 J(f?pale:sa?pale:go?'ffdf9c':sh?'69534a':to?'603931':db?cream:sn?bib:lit,0,-.52,length*.562,nw*1.63,.93,length*.704);
 J(smiling||low||f?.wolf?pale:sh?'9c7152':to?'543636':db?'d4773b':'eeeeea',0,-.65,length*.76,nw*1.29,.659,length*.424);
 if(!gray){
   J(lip,0,-.12,length*.58,nw*1.82,.492,length*.721);
   J('352225',0,-.182,length*.822,nw*1.52,.38,length*.315);
 }
 if(sn)J('d5d5ca',0,-.99,3.63,2.58,1.37,.91,.18);
 if(gray){
   for(let j=-3;j<=3;j++){
      const t=Math.abs(j)/3, length=(rest?2.05:3.95)-t*t*.89;
      lock(jaw,j%2?'cccfcf':'d4d7d6','e8e9e4',j*.576,-.49,3.24-.34*t,.94,length,1.59,.13,0,-j*.03);
      lock(jaw,j%2?'e7e8e2':'f0f1eb',j%2?'f3f1e9':'dbdeda',j*.49,-.37,4.33-.61*t*t,
           .76,length-.27+.14*(j%2===0),.97,rest?.25:.082,0,-j*.022);
   }
   // The tongue retracts behind the moustache as the jaw shuts.
   group='tongue';
   H('38252c',0,-2.91,nz+.39,1.76,1.04,.24);
   H('b55561',0,-2.89,nz+.61,1.19,.34,.54);
   H('dd737b',0,-3.16,nz+.9,1.17,.89,.39,.18);
   H('ea8a8e',0,-3.68,nz+1.01,1.07,.54,.32,.12);
   H('ed9596',0,-3.97,nz+1.04,.81,.18,.28);
   H('bf5666',0,-3.21,nz+1.13,.077,.71,.074,.15);
 }else if(sn)for(let j=-2;j<=2;j++)lock(jaw,j%2?'eef0eb':'dadcdb',j%2?'dddeda':'eff1ea',j*.529,-.59,2.78-.092*Math.abs(j),.89,3.26-.27*Math.abs(j),1.43,.079,0,j*.023);
 if(!gray){
    group='tongue';
    const tw=long?1.27:go?1.86:sa?1.65:to?2.04:sn?1.28:db?1.24:1.49;
    const tz=nz+(sn?1.07:.87), y=sn?-2.93:to?-3.02:-2.86;
    const hang=go||sa?1.35:sn?1.02:1.13;
    H('39212a',0,y,tz-.59,tw*1.3,1.04,.54);
    H('b64656',0,y,tz-.32,tw,.39,.93);
    H('e36e79',0,y-.28*hang,tz,tw*.99,.88*hang,.53,.17);
    H('f48b91',0,y-.82*hang,tz+.113,tw*.91,.53*hang,.47,.1);
    H('f89897',0,y-1.13*hang,tz+.14,tw*.71,.21*hang,.37);
    H('c64d62',0,y-.32*hang,tz+.302,.092,.78*hang,.069,.13);
    H('ffb7a9',-.29*tw,y-.63*hang,tz+.352,.115,.23,.056);
 }
 // The giant has more forechest, a wider stance and a dark iron coat. Leave
 // the tiny eyes, nose, tongue, and DTN's dyeable neckwear alone.
 if(giant&&!gray)for(const o of out){
   const r=o.color>>16,g=o.color>>8&255,b=o.color&255;
   if(o.group==='collar'||o.group.startsWith('eye')||r<36||Math.max(r,g,b)-Math.min(r,g,b)>23)continue;
   const l=Math.round(r<110?10+r*.32:45+(r-110)*.57);
   o.color=(l<<16)|((l+4)<<8)|(l+11);
 }
 out.rig={hy,hz,jaw:jaw.slice(9),sy,xx,hh,hyb,hzb,yf,zf,tailBase};
 return out;
}
module.exports={sculpt};
