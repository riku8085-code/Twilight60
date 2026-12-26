"""Generate block geometry, vanilla material references and the two paired crafts."""
from pathlib import Path
import json
root=Path(__file__).resolve().parent/'main/resources'
def write(path,content):
    p=root/(path+'.json')
    p.parent.mkdir(parents=True,exist_ok=True)
    p.write_bytes((json.dumps(content,ensure_ascii=False,indent=2)+'\n').encode())

for name,pipe,power in [('item_warp_pipe','diamond_item',False),('mj_warp_pipe','diamond_power',True)]:
    rid='warppipes:'+name
    model='warppipes:block/'+name
    textures=dict(frame='polished_blackstone',band='polished_deepslate',rim='gold_block' if power else 'diamond_block',
                  light='glowstone' if power else 'sea_lantern',core='redstone_block' if power else 'crying_obsidian',
                  trim='cut_copper' if power else 'oxidized_copper',particle='gold_block' if power else 'diamond_block')
    parts=[]
    def box(lo,hi,key):
        faces={k:{'texture':'#'+key} for k in ('north','south','east','west','up','down')}
        parts.append({'from':lo,'to':hi,'faces':faces})
    box([2,2,2],[14,14,14],'frame')
    for axis in range(3):
        for sign in (0,1):
            def local(u,v,r):
                pos=[u,v]
                pos.insert(axis,16-r if sign else r)
                return pos
            def cap(r0,r1,a,b,key):
                box(local(a,a,r1 if sign else r0),local(b,b,r0 if sign else r1),key)
            cap(1.5,2,3,13,'trim')
            cap(1,1.5,3.5,12.5,'rim')
            cap(.5,1,4,12,'band')
            cap(.2,.5,4.5,11.5,'frame')
            cap(.1,.46,5.25,10.75,'core')
            for a in (5,10):
                for b in (5,10):
                    box(local(a,b,.42 if sign else 0),local(a+1,b+1,0 if sign else .42),'light')
    write('assets/warppipes/models/block/'+name,{'parent':'minecraft:block/block','textures':{k:'minecraft:block/'+v for k,v in textures.items()},'elements':parts})
    write('assets/warppipes/models/item/'+name,{'parent':model})
    write('assets/warppipes/blockstates/'+name,{'variants':{'':{'model':model}}})
    write('data/warppipes/loot_table/blocks/'+name,{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':rid}],'conditions':[{'condition':'minecraft:survives_explosion'}]}]})
    write('data/warppipes/recipe/'+name,{'type':'minecraft:crafting_shaped','category':'redstone','pattern':[' R ','PEP',' R '],
        'key':{'R':{'item':'minecraft:redstone'},'E':{'item':'minecraft:ender_pearl'},'P':{'item':'buildcrafttransport:'+pipe}},
        'result':{'id':rid,'count':2}})
for lang,items in [('ja_jp',['輸送ワープパイプ','MJワープパイプ']),('en_us',['Item Warp Pipe','MJ Warp Pipe'])]:
    write('assets/warppipes/lang/'+lang,dict(zip(['block.warppipes.item_warp_pipe','block.warppipes.mj_warp_pipe'],items)))
write('data/minecraft/tags/block/mineable/pickaxe',{'replace':False,'values':['warppipes:item_warp_pipe','warppipes:mj_warp_pipe']})
