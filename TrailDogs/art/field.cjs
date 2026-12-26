// Additional breeds use the same 17 joints. Pattern pieces are part of their mesh.
const {I,joint,pos}=require('./rig.cjs');
const profiles={
  // Body measurements use the same axes as sculpt.cjs. Hinge is relative to the skull.
  shiba:{cut:[3.71,9.84,10.57,6.68,4.18,16.93,6.79,1.84,2.23,11.51],
    hinge:[2.92,2.34,-.56], stance:2.29, hipZ:-5.45, collar:1, eye:2.39,
    base:'ac4922 de782f f6a84d', tail:[.90,1.43,2.01,2.52,2.96,3.42,3.92,4.49,5.13,5.59], brush:2.69, stride:1.24},
  borzoi:{cut:[2.91,12.4,13.32,8.31,2.94,20.47,10.88,1.29,1.64,12.08],
    hinge:[2.24,1.67,-1.45], stance:1.85, hipZ:-7.82, collar:.811, eye:1.73,
    base:'986336 ce9b61 f2cd95', tail:[-.72,-.99,-1.14,-1.19,-1.18,-1.09,-.84,-.49,-.19,.13,.31,.47], brush:1.78, stride:1.36},
  beagle:{cut:[3.78,9.61,10.03,7.36,4.06,16.08,7.43,2.04,2.31,10.82],
    hinge:[3.64,1.17,-.27], stance:2.35, hipZ:-6.42, collar:1.01, eye:2.35,
    base:'141219 292831 424045',tail:[.52,.83,1.09,1.31,1.42,1.52,1.66,1.81,1.92],brush:1.61,stride:1.07},
  border_collie:{cut:[3.39,10.18,11.13,6.76,3.73,16.96,7.81,1.68,1.99,10.84],
    hinge:[2.87,2.30,-.62],stance:2.17,hipZ:-6.81,collar:.976,eye:2.18,
    base:'100f15 22222a 403e48',tail:[-.51,-.68,-.78,-.83,-.79,-.72,-.57,-.4,-.19,.14,.48],brush:2.39,stride:1.32},
  husky:{cut:[3.71,10.31,11.46,7.21,3.98,17.59,7.64,1.79,2.16,11.45],
    hinge:[2.78,2.41,-.71],stance:2.39,hipZ:-6.34,collar:1.035,eye:2.27,
    base:'272831 596372 89929e',tail:[.25,.49,.78,1.01,1.23,1.44,1.69,1.89,2.07,2.22,2.36],brush:3.12,stride:1.17}
};
function markings(id,palette){
  const def=profiles[id];
  if(!def)return null;
  const [shadow,main,gloss]=palette?palette.map(n=>n.toString(16).padStart(6,'0')):def.base.split(' ');
  const shiba=id==='shiba',borzoi=id==='borzoi',beagle=id==='beagle',collie=id==='border_collie',husky=id==='husky';
  const tan=shiba&&main==='28262c', lemon=beagle&&main==='eab764', merle=main==='959dab', stripe=main==='9199a5';
  const white=shiba?'fff0d0':borzoi?'fffaf0':'fdfdf8', bib=shiba?'ffe3b2':borzoi?'f4eada':'e6e7e9';
  const mask=beagle&&!lemon?(main==='667c96'?'bf8658':'be6529'):main;
  const edge=beagle&&!lemon?'e49444':gloss;
  const low=beagle&&!lemon?'743519':shadow;
  const body=borzoi?bib:mask, light=borzoi?white:edge;
  return {def,shiba,borzoi,beagle,collie,husky,tan,lemon,merle,stripe,shadow,main,gloss,white,bib,mask,edge,low,
    pigments:[body,light,body,borzoi?'d4cbba':low,bib,white,shadow,shiba&&!tan?edge:white,white,low].join(' ')};
}
const sides=[-1,1];
// Saddle blankets, uneven patches and the narrow white ring around the herding dog's neck.
function saddle(f,B,w,h,L){
  const {borzoi,beagle,collie,husky,main,shadow,gloss,white,bib,merle,stripe}=f;
  if(beagle||borzoi||husky||merle){
    const z=borzoi?-L*.17:-.72,depth=borzoi?L*.51:L*.84;
    B(main,0,h*.64,z,w*1.83,h*1.16,depth+.73);
    B(borzoi?gloss:shadow,0,1.098*h,z,w*1.46,h*.44,depth+.39);
    for(const s of sides){
      const dz=z+(s>0?.66:-.37);
      B(main,s*(w-.39),1.18,dz,1.11,3.95,depth,.045*s);
      B(husky?shadow:main,s*(w-.05),1.26,dz+.23,.64,3.11,depth*.88,.078*s);
      for(let j=0;j<8;j++){
        const u=j/7;
        B(stripe&&j%3===1?shadow:j%2?gloss:main,s*(w+.184),1.04+.41*Math.sin(j*2+s),dz+depth*(u-.5),
          .36,1.46+.57*Math.cos(j*1.75),depth*.155,.31);
      }
    }
    if(borzoi){
      B(main,w-.36,2.62,L*.31,1.4,2.21,4.31,-.07);
      B(gloss,w*.55,3.73,L*.33,2.54,1.23,3.49,-.08);
      B(main,-w+.15,1.3,L*.23,1,2.36,1.97,.29);
    }
  }
  if(merle||stripe)for(let k=0;k<12;k++){
    const s=k%2?1:-1,z=L*(.32*Math.sin(k*3.7)-.08);
    B(shadow,s*(w+.31),.72+Math.sin(k)*1.1,z,.39,1.82+Math.cos(k*2.7),stripe?.54:1.33,.38*s);
    B(k%3?shadow:gloss,s*(.7+.6*Math.sin(k)),h*1.28,z,1.08,.51,1.52,.07,s*.38);
  }
  if(collie){
    B(bib,0,1.83,L*.425,w*2.12,4.55,2.96,-.41);
    B(white,0,3.59,L*.422,w*1.48,2.42,2.38,-.42);
  }
}
function tail(f,tailBase,sit,group,on,lock){
  const {def,shiba,borzoi,beagle,collie,husky,main,shadow,gloss,white,bib,mask,edge}=f;
  let v=tailBase;
  for(let j=0;j<def.tail.length;j++){
    const u=j/(def.tail.length-1), len=(sit?1.16:def.stride)*(1.08-.16*u);
    const yaw=sit?.85+2.35*Math.sin(u*1.55):shiba?.26+.34*u:borzoi?-.11+.35*u:.08*Math.cos(3*u);
    const seg=joint(I,...v,sit?-.18+.34*u:def.tail[j],yaw),T=on(seg);
    group('plume-'+j);
    const width=def.brush*(1-(beagle?.51:.68)*u*u);
    const tip=beagle?u>.62:collie?u>.76:borzoi?u>.44:shiba?u>.87:u>.78;
    const tone=tip?white:beagle?mask:main;
    T(tone,0,0,-len*.47,width,width*.94,len+.62);
    T(tip?white:beagle?edge:shiba?gloss:shadow,0,width*.32,-len*.43,width*.79,width*.53,len+.54);
    if(!beagle){
      const fringe=(borzoi?2.39:collie?2.24:1.31)*(.52+.48*Math.sin(u*Math.PI))*(sit?.52:1);
      const under=collie&&!tip?gloss:shiba||husky?white:bib;
      T(under,0,-width*.32-fringe*.21,-len*.58,width*.86,fringe+.26,len+.56,.16);
      for(const s of sides)lock(seg,j%2?tone:under,under,s*width*.34,-.06,-len*.84,
        width*.45,fringe+.45,1.16,.55,0,s*.11);
    }
    v=pos(seg,0,0,-len);
  }
}
function ears(f,head,group,on,lock){
  const {def,shiba,borzoi,beagle,collie,husky,main,shadow,gloss,mask,edge,low,white,merle}=f;
  const [x,y,z]=def.hinge;
  for(const s of sides){
    group('ear'+s);
    if(beagle){
      // Low-set, rounded, heavy ear leathers. Two folds end below the jaw.
      const base=joint(head,s*x,y,z,.04,s*.21,s*.22),E=on(base);
      E(mask,0,0,0,2.21,2.51,4.42);
      E(edge,s*.46,-.32,.55,1.79,2.29,3.32,.12);
      E(low,s*.85,-1.22,.29,1.55,3.33,4.93,.19);
      E(mask,s*.88,-1.69,1.48,1.63,3.67,3.32,.21);
      const tip=joint(base,s*.94,-2.61,.69,-.18,-s*.14,-s*.35),T=on(tip);
      T(low,0,-1.07,.24,1.65,4.14,4.81);
      T(mask,s*.18,-1.25,.66,1.53,4.51,4.08);
      T(low,0,-3.22,.69,1.53,1.93,3.25);
      T(mask,s*.22,-3.5,.79,1.15,1.81,2.47);
      T(edge,s*.78,-1.57,1.28,.48,3.85,1.67,.18);
      T(low,-s*.16,-1.79,2.63,1.19,3.71,.53,.08);
      T(mask,s*.25,-1.58,2.9,1.02,3.26,.54,.12);
    }else if(borzoi){
      // The small rose ear folds tightly along the nape.
      const base=joint(head,s*x,y,z,.47,s*-.31,s*.16),E=on(base);
      E(main,0,.08,-.61,1.79,2.01,3.87);
      E(gloss,s*.14,.82,-1.06,1.58,.83,4.11,.15);
      E(shadow,s*.69,-.37,-1.77,.93,1.97,3.99,-.36);
      E('b5786c',s*.95,.17,-.97,.53,.79,2.36,-.26);
      for(let i=0;i<3;i++)lock(base,i%2?main:gloss,i===1?white:main,s*(.41+i*.31),.14,-1.48-i*.32,
        .79,3.47-i*.37,1.54,.81,.06*s,s*.19);
    }else{
      const a=shiba?3.34:collie?3.25:3.37,ht=shiba?3.52:collie?3.66:4.35;
      const base=joint(head,s*x,y,z,shiba?.12:-.06,s*.29,-s*(shiba?.265:collie?.33:.115)),E=on(base);
      const shade=merle&&s<0?shadow:mask;
      const pink=shiba?'b76247':husky?'d09b92':'a87874';
      for(let j=0;j<6;j++){
        const t=j/5,xx=s*t*.10,yy=t*ht,ww=a*(1-.81*t**1.22),depth=2.19-1.21*t;
        E(shade,xx,yy,-.26,ww,ht/5+.54,depth,.03);
        E(collie?shadow:edge,xx,yy,-depth*.52,ww*.77,ht/5+.27,depth*.48,.12);
        if(j===5)break;
        E(j===4?low:pink,xx,yy,depth*.44,ww*.71,ht/5+.17,.52);
        E(shiba?'edb486':husky?'f6d9c8':'6e5555',xx-s*ww*.14,yy,depth*.56,ww*.27,ht/5+.10,.24);
        for(const k of sides)E(k<0&&husky?white:shade,xx+k*ww*.41,yy,depth*.42,ww*.24,ht/5+.39,.82,0,0,k*.12);
      }
      for(let j=0;j<3;j++)E(husky?white:edge,s*(.14-.42*j),.28+.19*j,1.29,.57,1.31,.61,.034,0,-s*.21);
      if(collie){
        // A tipped ear with a triangular fold facing the viewer.
        const fold=on(joint(base,0,2.81,.43,-.72,0,-s*.14));
        for(let j=0;j<4;j++)fold(j===0?low:shade,0,-.59*j,.54,2.36-j*.52,.96,1.55-j*.19,-.18);
        lock(base,shade,gloss,s*1.01,.88,-.71,1.02,2.86,2.44,.11,0,s*.56);
      }
    }
  }
}

// Center the stepped outline at the blink pivot. The iris peeks out under
// the pupil; both catchlights stay on the same side relative to the light.
function huskyEye(E,s){
  E('20252c',0,0,0,.948,.516,.156);
  E('17202a',0,.004,.021,.851,.733,.157);
  E('151b23',0,.008,.039,.675,.898,.158);
  E('14181e',0,.011,.056,.431,.988,.159);
  E('347da7',0,-.162,.121,.754,.263,.065);
  E('68b8dd',0,-.262,.135,.566,.205,.064);
  E('a5e5fc',0,-.345,.151,.358,.101,.049);
  const x=-s*.013;
  E('0d121a',x,.052,.16,.761,.512,.066);
  E('0b1018',x,.059,.173,.612,.672,.064);
  E('0a0f17',x,.054,.179,.391,.751,.069);
  E('fffefc',x-.144,.179,.216,.188,.187,.047);
  E('b2eaff',x+.187,-.184,.214,.072,.072,.039);
}

function face(f,head,group,on,lock,hull,wide){
  const {def,shiba,borzoi,beagle,collie,husky,tan,stripe,merle,shadow,gloss,mask,edge,low,white,bib}=f;
  const H=on(head), sk=borzoi?4.89:beagle?6.37:shiba?5.85:5.65;
  const ex=def.eye,ey=borzoi?.47:beagle?.51:husky?.666:.61;
  const blaze=borzoi?1.26:collie?1.44:beagle?.93:husky?.65:0;
  group('head');
  hull(head,mask,0,.05,-.49,wide*1.98,sk,6.55,.69,mask);
  H(mask,0,1.46,-.63,wide*1.88,sk*.43,5.93,.07);
  H(edge,0,sk*.463,-.78,wide*1.59,1.32,5.11,.065);
  H(edge,0,sk*.562,-.73,wide*1.17,.57,3.76);
  H(mask,0,1.91,1.81,wide*1.56,1.83,2.21,.22);
  H(mask,0,.38,1.59,wide*1.72,sk*.73,3.42,.026);
  H(mask,0,.61,2.76,wide*1.27,3.21,1.26,.15);
  H(bib,0,-2.11,.04,wide*1.82,2.14,5.83,.04);
  H(white,0,-2.29,1.65,wide*1.59,1.87,4.33,.05);
  if(blaze){
    H(white,0,.68,3.334,blaze,2.03,.69,.085);
    H(white,0,1.94,3.035,blaze*.8,1.47,1.14,.25);
    H(white,0,2.54,2.11,blaze*.63,1.21,2.11,.21);
    H(white,0,sk*.536,.58,blaze*.55,.92,2.73,.11);
  }
  for(const s of sides){
    const patch=merle&&s<0?shadow:mask;
    H(patch,s*(wide-.47),.24,.61,1.29,sk*.68,4.19,.05,-s*.18,-s*.10);
    H(bib,s*(wide-.71),-1.29,1.35,1.69,2.29,3.23,.07,-s*.29,-s*.15);
    H(white,s*(wide-.92),-1.43,2.62,1.86,2.43,1.97,.08,s*.21,-s*.19);
    const cheek=beagle||collie?patch:shiba&&tan?'d08647':white;
    H(cheek,s*(wide-1.12),-.39,2.96,borzoi?1.17:1.83,1.76,1.24,.064,s*.23,s*.12);
    H(white,s*(ex-.18),-1.16,3.33,1.58,1.49,1.02,.007,s*.18,-s*.15);
    if(!beagle){
      const plume=collie?3.93:borzoi?2.72:husky?3.18:2.45;
      for(let j=0;j<4;j++){
        lock(head,j%2?patch:edge,collie?patch:bib,s*(wide-.43+.11*j),.67-.19*j,1.61-j*.73,
          1.26,plume+.31*Math.cos(j*3.26),1.73,.34+.07*j,-s*.07,s*(borzoi?.08:.27));
        if(shiba||husky)lock(head,white,bib,s*(wide-.61+.12*j),-.4-.19*j,2.22-j*.84,1.53,2.18,.95,.34,0,s*.32);
      }
    }
    if(shiba){
      H(white,s*2.99,-.53,3.232,1.73,.87,.61,.02,s*.34,.44*s);
      H(white,s*2.05,-.69,3.48,1.81,.64,.61,.04,s*.11,.32*s);
      H(tan?'e19a52':edge,s*1.24,.42,3.37,.93,1.47,.48,.14,s*.074,s*.25);
    }
    if(husky){
      H(white,s*2.55,.84,3.18,2.12,1.82,.72,.08,s*.21,s*.32);
      H(patch,s*1.09,1.63,3.25,.89,2.63,.69,.11,s*.07,-s*.48);
      H(patch,s*1.43,.51,3.48,.86,.34,.31,.025,0,s*.14);
      H(patch,s*3.03,1.86,2.82,1.62,1.01,.91,.31,s*.19,-s*.35);
    }
    if(merle||stripe){
      H(shadow,s*1.72,2.24,2.74,stripe?.44:.92,1.16,1.21,.24,s*.07,s*.32);
      if(s>0){
        H(shadow,s*2.68,.06,3.27,1.13,.94,.75,.11,.14,.29);
        H(gloss,s*2.22,1.92,3.22,.59,.71,.41,.24);
      }
    }
    // Narrow eye rims and moving eyebrow tufts. The eye itself keeps a dark pupil at every coat value.
    if(husky){
      // Light fur instead of a fixed dark bar behind the moving eye.
      H(bib,s*ex,ey,3.47,1.61,1.10,.49,0,s*.052,s*.091);
      H(white,s*ex,ey+.50,3.389,1.83,.96,.53,.02,s*.14,s*.07);
    }else{
      H(patch,s*ex,ey,3.47,1.74,1.34,.51,0,s*.052,s*.10);
      H(patch,s*ex,ey+.62,3.389,1.83,.83,.53,.02,s*.14,s*.13);
    }
    group('brow'+s);
    const brow=shiba?(tan?'f5be79':'ffe7b1'):husky?white:beagle?edge:merle&&s<0?gloss:edge;
    H(brow,s*(ex+.07),ey+.94,3.551,shiba?1.21:1.56,shiba?.55:.46,.44,.05,s*.081,s*(beagle?-.17:husky?.032:.092));
    H(shiba?white:brow,s*(ex-.07),ey+1.05,3.718,.82,.27,.19,0,0,s*(husky?.025:.11));
    group('eye'+s);
    if(husky){
      huskyEye(on(joint(head,s*ex,ey,3.78,0,s*.046,s*.018)),s);
      group('head');
      continue;
    }
    const blue=merle&&s>0,e=joint(head,s*ex,ey,3.78,0,s*.046,s*(shiba?.17:.054)),E=on(e);
    const a=beagle?1.11:borzoi?.89:shiba?.95:1;
    E('2b201f',0,0,0,1.04*a,.59*a,.191);
    E('201a1a',0,0,.02,.84*a,.83*a,.19);
    E('20191b',0,0,.035,.55*a,.934*a,.20);
    E(blue?'74c9f7':'704729',0,-.02,.116,.72*a,.65*a,.081);
    E(blue?'b2edff':'976548',0,-.29,.15,.47*a,.124,.057);
    E('120f12',0,.062,.158,(blue?.43:.66)*a,.61*a,.093);
    E('171217',0,.015,.166,.46*a,.64*a,.11);
    E('fffef5',-.16,.164,.228,.165,.163,.048);
    group('head');
  }
  ears(f,head,group,on,lock);
}
module.exports={profiles,markings,saddle,tail,face};
