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
    base:'272831 596372 89929e',tail:[.25,.49,.78,1.01,1.23,1.44,1.69,1.89,2.07,2.22,2.36],brush:3.12,stride:1.17},
  dachshund:{cut:[3.15,6.52,6.85,6.14,3.56,12.68,8.58,1.52,2.07,7.48],
    hinge:[3.11,1.72,-.72],stance:1.94,hipZ:-11.14,collar:.898,eye:2.06,
    base:'160f13 282224 473b37',tail:[-.26,-.33,-.34,-.29,-.15,.04,.21,.38,.57,.69],brush:1.59,stride:1.03},
  wolfdog:{cut:[3.56,13.59,14.84,7.44,4.06,20.57,8.77,1.85,2.18,13.78],
    hinge:[2.76,2.13,-1.11],stance:2.23,hipZ:-7.52,collar:1.032,eye:2.28,
    base:'383536 807971 b3a692',tail:[-.51,-.68,-.84,-.93,-1.07,-1.15,-1.17,-1.12,-1,-.80,-.56,-.30,-.06],brush:3.13,stride:1.18}
};
function markings(id,palette){
  const def=profiles[id];
  if(!def)return null;
  const [shadow,main,gloss]=palette?palette.map(n=>n.toString(16).padStart(6,'0')):def.base.split(' ');
  if(id==='dachshund'||id==='wolfdog'){
    const dach=id==='dachshund', dapple=main==='88838b', black=main==='292a33';
    const bib=dach?'b05b29':black?'535259':main==='ab7846'?'d5ac79':'c5b9a6';
    const white=dach?'df914c':black?'726e71':main==='ab7846'?'ffebc8':'efe3cb';
    return {def,dach,wolf:!dach,dapple,black,shadow,main,gloss,bib,white,mask:main,edge:gloss,low:shadow,
      pigments:[main,gloss,main,shadow,bib,white,shadow,dach?main:gloss,bib,shadow].join(' ')};
  }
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
  if(f.dach){
    // A long, near-level topline and a low, continuous keel.
    B(main,0,.42,-.15,w*1.94,4.5,L+.88);
    B(main,0,-1.22,.18,w*1.73,2.71,L*.98);
    B(shadow,0,-1.89,0,w*1.36,1.49,L*.81);
    B(gloss,0,2.67,0,w*1.54,1.04,L*.96);
    for(const s of sides){
      B(main,s*(w-.34),.03,0,.92,3.89,L*.79);
      B(gloss,s*(w-.29),1.83,-.04,.79,.5,L*.71);
      if(f.dapple)for(let k=0;k<10;k++){
        const z=L*(k*.078-.35+s*.018), y=.59+1.17*Math.sin(k*2.4+s);
        B(k%4?shadow:gloss,s*(w+.09),y,z,.32,1.2+.41*Math.cos(k),k%3?.96:1.62,.23*s);
        B(shadow,s*(w+.08),y-.65,z+.45,.31,.89,.76);
        B(k%3?shadow:main,s*(1.01+.75*Math.cos(k*1.5)),3.12,z,1.26,.46,1.17,.04,s*.27);
      }
    }
    return;
  }
  if(f.wolf){
    // Dark guard hairs break up the shoulder mantle, fading towards the flanks.
    B(shadow,0,h*.85,0,w*1.71,h*.54,L+1.18);
    B(shadow,0,h*1.09,-.27,w,1.08,L*.98);
    for(const s of sides){
      B(main,s*(w-.51),.91,.03,1.56,4.8,L*.9);
      B(bib,s*(w-.52),-1.53,.41,1.23,1.42,L*.73,-.052);
      for(let j=0;j<11;j++){
        const z=L*(j*.081-.41),low=.74+.67*Math.sin(1.71*j+s);
        B(j%3?shadow:main,s*(w-.46),2.48,z,1.52,2.24-low*.57,1.74,.42);
        B(j%3===0?gloss:main,s*(w+.22),low,z,.52,2.26,1.13,.4);
        B(j%2?bib:gloss,s*(w+.24),low-1.35,z+.15,.44,1.66,.78,.49);
        B(j%3?main:shadow,s*1.42,3.79,z,.88,.8,1.65,.23,-s*.11);
      }
    }
    return;
  }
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
    if(f.dach||f.wolf){
      const width=def.brush*(1+.13*Math.sin(u*Math.PI)-(f.dach?.76:.63)*u*u);
      const ink=f.wolf&&u>.77?shadow:main;
      T(ink,0,0,-len*.46,width,width,len+.66);
      T(f.dach?gloss:shadow,0,width*.36,-len*.53,width*.64,width*.51,len+.53);
      if(f.dach)T(bib,0,-width*.36,-len*.55,width*.58,width*.38,len+.36);
      else {
        const c=u>.73?shadow:j%2?bib:gloss;
        for(const s of sides)lock(seg,ink,c,s*width*.31,.16,-len*.37,width*.5,width*.82,1.72,.67,0,s*.12);
        T(c,0,-width*.38,-len*.45,width*.77,width*.62,len+.6,.17);
      }
      v=pos(seg,0,0,-len);
      continue;
    }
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
    if(f.dach){
      // High fold and a narrow, soft-edged bell below the cheek.
      const root=joint(head,s*x,y,z,.08,s*.12,s*.29),E=on(root);
      E(main,0,0,.01,2.26,1.99,3.9);
      E(gloss,s*.31,.58,.12,1.89,1.01,3.33);
      E(main,s*.75,-.82,.19,1.74,3.31,4.42,.11);
      const tip=joint(root,s*.75,-1.9,.46,-.12,-s*.2,-s*.43),T=on(tip);
      T(shadow,0,-1.92,.11,1.69,5.91,4.06);
      T(main,s*.32,-1.95,.31,1.46,5.88,3.87);
      T(main,s*.16,-4.45,.25,1.39,2.21,3.12);
      T(shadow,s*.02,-5.33,.08,1.17,1.1,2.13);
      T(gloss,s*1.02,-1.54,1.42,.27,4.64,1.01,.07);
      T(shadow,s*.98,-2.55,-1.09,.31,3.97,.83,.12);
      T(main,s*.35,-1.66,2.09,.96,4.19,.73,.07);
      if(f.dapple)for(let i=0;i<4;i++)
        T(shadow,s*1.03,-.47-i*1.17,Math.sin(i*2+s),.36,1.59,.92,.23);
    }else if(beagle){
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
      const a=f.wolf?3.76:shiba?3.34:collie?3.25:3.37,ht=f.wolf?4.16:shiba?3.52:collie?3.66:4.35;
      const base=joint(head,s*x,y,z,f.wolf?-.27:shiba?.12:-.06,s*(f.wolf?.43:.29),-s*(shiba?.265:collie?.33:f.wolf?.325:.115)),E=on(base);
      const shade=f.wolf||merle&&s<0?shadow:mask;
      const pink=f.wolf?'925f55':shiba?'b76247':husky?'d09b92':'a87874';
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
  const ex=def.eye,ey=borzoi?.47:beagle?.51:husky?.666:f.wolf?.46:.61;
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
    if(!beagle&&!f.dach){
      const plume=f.wolf?3.72:collie?3.93:borzoi?2.72:husky?3.18:2.45;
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
    if(f.wolf){
      // A broken dark mantle narrows into the central ridge of the muzzle.
      H(shadow,s*.68,1.54,3.06,1.36,2.75,1.31,.25,s*.15,-.34*s);
      H(mask,s*.56,1.22,3.46,1.14,1.79,.93,.26,s*.04,-s*.23);
      H(shadow,s*1.37,.34,3.56,.97,1.79,.66,.14,s*.12,-.36*s);
      H(shadow,s*3.19,.63,3.05,1.78,1.29,1.47,.02,s*.28,s*.37);
      H(shadow,s*2.41,.31,3.63,2.46,1.13,.54,.04,s*.14,.27*s);
      H(edge,s*2.74,-.27,3.52,1.72,.54,.56,.02,s*.11,.29*s);
      for(let i=0;i<4;i++){
        lock(head,i%2?edge:bib,white,s*(2.96+.29*i),-.23+.19*i,3.09-i*.79,1.61,2.47+.33*i,1.11,.63,.04,s*.56);
        lock(head,i%2?shadow:mask,edge,s*(3.44+.17*i),1.38-.08*i,2.08-i*.91,1.46,2.83+i*.31,1.36,.84,-s*.17,s*.77);
        H(i%2?mask:shadow,s*(.55+.46*i),3.08,1.81-.63*i,.72,.64,2.41,.16,-s*.14);
      }
    }
    if(f.dach){
      H(bib,s*2.69,-.94,3.14,1.35,.89,.91,.02,s*.22,.27*s);
      H(mask,s*1.28,.21,3.48,.89,1.95,.65,.17,s*.18,-s*.09);
      if(f.dapple){
        H(shadow,s*2.39,1.79,2.91,1.69,1.9,1.3,.22,s*.22,s*.11);
        H(shadow,s*1.54,2.89,.68,1.22,1.29,2.84,.05,s*.26);
        if(s>0)H(shadow,s*1.11,.79,3.46,.78,1.32,.74,.14);
      }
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
    if(f.wolf){
      // Low medial brow, charcoal rim and a narrow amber eye. The lids follow the blink joint.
      group('brow'+s);
      H(shadow,s*(ex+.03),ey+.58,3.94,2.45,.64,.64,.06,s*.116,s*.34);
      H(mask,s*(ex+.17),ey+.93,3.73,2.57,.64,.86,.24,s*.12,s*.29);
      H(edge,s*(ex+.39),ey+1.18,3.75,1.52,.29,.79,.25,s*.18,s*.27);
      H(shadow,s*(ex-.81),ey+.29,3.96,.87,.44,.57,.12,0,s*.26);
      group('eye'+s);
      const E=on(joint(head,s*ex,ey,3.97,0,s*.082,s*.257));
      E('100e11',0,0,0,1.72,.54,.19);
      E('171213',0,0,.035,1.35,.79,.18);
      E('a65912',0,-.03,.11,1.17,.57,.12);
      E('ef981d',-.06*s,-.066,.15,.99,.52,.09);
      E('ffce56',-.06*s,-.225,.183,.73,.22,.062);
      E('121012',-.068*s,.045,.215,.41,.61,.078);
      E('100e13',-.068*s,.057,.221,.53,.45,.082);
      E('fffee2',-.18,.147,.277,.147,.125,.052);
      group('head');
      continue;
    }
    group('brow'+s);
    const brow=f.dach?white:shiba?(tan?'f5be79':'ffe7b1'):husky?white:beagle?edge:merle&&s<0?gloss:edge;
    H(brow,s*(ex+.07),ey+.94,3.551,shiba?1.21:1.56,shiba?.55:.46,.44,.05,s*.081,s*(beagle?-.17:husky?.032:.092));
    H(shiba?white:brow,s*(ex-.07),ey+1.05,3.718,.82,.27,.19,0,0,s*(husky?.025:.11));
    group('eye'+s);
    if(f.dach){
      const E=on(joint(head,s*ex,ey,3.8,0,s*.065,s*.022));
      const iris='854320',light='d48c4b';
      E('19151a',0,0,0,1.13,.61,.18);
      E('161216',0,0,.04,.93,.89,.18);
      E('130f13',0,0,.07,.61,1.08,.18);
      E(iris,0,-.06,.153,.9,.57,.09);
      E(light,0,-.298,.174,.54,.18,.084);
      E('100e12',0,.063,.211,.79,.61,.11);
      E('0d0c11',0,.077,.217,.48,.77,.12);
      E('fffefa',-.165,.207,.29,.206,.202,.06);
      E('ffe4c2',.19,-.134,.294,.085,.081,.049);
      group('head');
      continue;
    }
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
