"""Generate the train blocks, their workbench recipes, data and localization."""
import json
from pathlib import Path
base=Path(__file__).resolve().parent/'main/resources'
def put(path,data):
    path=base/(path+'.json')
    path.parent.mkdir(parents=True,exist_ok=True)
    path.write_bytes((json.dumps(data,ensure_ascii=False,indent=2)+'\n').encode())
assets='assets/twilightrail/'
data='data/twilightrail/'
def mc(s):return s if ':' in s else 'minecraft:'+s
def craft(name,item,count,pattern,**key):
    ingredients={k:({'tag':mc(v[1:])} if v.startswith('#') else {'item':mc(v)}) for k,v in key.items()}
    assert set(''.join(pattern).replace(' ',''))==set(ingredients)
    put(data+'recipe/'+name,dict(type='minecraft:crafting_shaped',category='misc',pattern=pattern,
        key=ingredients,result={'id':mc(item),'count':count}))

# The standard station recipe (railway casing + compass) and seat recipes are already hand-craftable.
craft('track','create:track',24,['IPI','ISI','IPI'],I='iron_ingot',P='#planks',S='stone_slab')
craft('casing','create:railway_casing',4,['PIP','COC','PIP'],P='#planks',I='iron_ingot',C='copper_ingot',O='obsidian')
craft('controls','create:controls',1,[' L ','RCR',' G '],L='lever',C='create:railway_casing',R='redstone',G='gold_ingot')
craft('glue','create:super_glue',1,['SI','NS'],S='slime_ball',I='iron_ingot',N='iron_nugget')
craft('wrench','create:wrench',1,['GG ','GS ','  I'],G='gold_ingot',S='stick',I='iron_ingot')
craft('signal','create:track_signal',4,[' T ','GCG',' R '],T='redstone_torch',G='glass',C='create:railway_casing',R='redstone')
craft('schedule','create:schedule',4,[' P ','PIP',' R '],P='paper',I='ink_sac',R='redstone')
craft('observer','create:track_observer',2,[' O ','RCR'],O='observer',C='create:railway_casing',R='redstone')
craft('whistle','create:steam_whistle',1,[' G ',' C ',' I '],G='gold_ingot',C='copper_block',I='iron_ingot')
craft('steam','twilightrail:steam',1,['ICI','PFP','IRI'],I='iron_ingot',C='copper_block',P='piston',F='blast_furnace',R='create:railway_casing')
craft('diesel','twilightrail:diesel',1,['IBI','PSP','IRI'],I='iron_ingot',B='buildcraftenergy:engine_iron',
      P='piston',S='twilightrail:steam',R='redstone_block')
craft('electric','twilightrail:electric',1,['GAG','MDM','GRG'],G='gold_ingot',A='ic2:advanced_circuit',
      M='ic2:electric_motor',D='twilightrail:diesel',R='redstone_block')
jp={'tooltip.twilightrail.limit':'直線最高速度  %s km/h',
    'tooltip.twilightrail.mount':'車体に接着してから駅で組み立てる',
    'tooltip.twilightrail.rule':'編成内で最速の動力を採用。燃料は加速用。'}
en={'tooltip.twilightrail.limit':'Maximum line speed  %s km/h',
    'tooltip.twilightrail.mount':'Glue to the train before assembling it at the station.',
    'tooltip.twilightrail.rule':'Fastest engine wins. Fuel improves acceleration.'}
textures={k:'minecraft:block/'+v for k,v in dict(steel='polished_deepslate',iron='iron_block',
  copper='cut_copper',trim='gold_block',hot='magma',vent='netherite_block',blue='oxidized_copper',
  light='sea_lantern',red='red_terracotta',ceramic='smooth_stone',olive='green_terracotta').items()}
textures['particle']=textures['steel']
def box(lo,hi,texture):
    elements.append({'from':lo,'to':hi,'faces':{d:{'texture':'#'+texture} for d in ['west','east','north','south','up','down']}})
def ring(bottom,top,inset,material):
    box([inset,bottom,inset],[16-inset,top,16-inset],material)
for name,ja,english,color in [('steam','蒸気機関ユニット','Steam Engine Unit','copper'),
        ('diesel','ディーゼル機関ユニット','Diesel Engine Unit','olive'),
        ('electric','電気機関ユニット','Electric Traction Unit','blue')]:
    id='twilightrail:'+name
    key='block.twilightrail.'+name
    jp[key]=ja;en[key]=english
    elements=[]
    ring(0,2,0,'steel')
    ring(2,3,0.25,'trim' if name=='steam' else 'iron')
    ring(3,12,0.5,color)
    ring(12,13,0,'steel')
    for x in (0,14):
        for z in (0,14):box([x,3,z],[x+2,12,z+2],'steel')
    for i in range(4):
        def face(x,y,x2,y2,depth,texture):
            pts=[]
            for u,v in [(x,depth),(x2,0.5)]:
                for _ in range(i):u,v=16-v,u
                pts.append((u,v))
            box([min(p[0] for p in pts),y,min(p[1] for p in pts)],[max(p[0] for p in pts),y2,max(p[1] for p in pts)],texture)
        face(3,4,13,11,0.30,'vent')
        if name=='steam':
            face(5,5,11,9,0.15,'hot')
            for x in (6,9):face(x,5,x+1,9,0.03,'steel')
            face(6,10,10,11,0.1,'trim')
        elif name=='diesel':
            for y in (5,7,9):face(4,y,12,y+1,0.1,'iron')
        else:
            for x in (4,11):face(x,5,x+1,10,0.15,'copper')
            face(6,6,10,9,0.15,'light')
    if name=='steam':
        ring(13,14,1,'copper');ring(14,15,4,'steel');ring(15,16,3,'trim')
    elif name=='diesel':
        ring(13,15,1,'olive')
        for x in (2,5,8,11):box([x,15,2],[x+2,16,14],'steel')
    else:
        ring(13,14,1,'blue')
        for x in (2,11):
            for z in (2,11):
                box([x,14,z],[x+3,15,z+3],'ceramic')
                box([x+.5,15,z+.5],[x+2.5,16,z+2.5],'copper')
        box([6,14,2],[10,15,14],'steel')
    model='twilightrail:block/'+name
    put(assets+'blockstates/'+name,{'variants':{'':{'model':model}}})
    put(assets+'models/block/'+name,dict(parent='minecraft:block/block',textures=textures,elements=elements))
    put(assets+'models/item/'+name,dict(parent=model))
    put(data+'loot_table/blocks/'+name,{'type':'minecraft:block','pools':[{'rolls':1,
        'entries':[{'type':'minecraft:item','name':id}], 'conditions':[{'condition':'minecraft:survives_explosion'}]}]})
jp['tab.twilightrail.workshop']='鉄道工房'
en['tab.twilightrail.workshop']='Railway Workshop'
for lang,table in [('ja_jp',jp),('en_us',en)]:put(assets+'lang/'+lang,table)
for tag in ['mineable/pickaxe','needs_stone_tool']:
    put('data/minecraft/tags/block/'+tag,{'replace':False,'values':['twilightrail:'+k for k in ['steam','diesel','electric']]})

# Create's IC2 compat targets different registry names. Only smelt the metals
# that Nostalgia itself smelts. Preserve the centrifuge route and never let a
# washing recipe consume a stack if its output nugget does not exist.
def with_output(output,**recipe):
    return {'neoforge:conditions':[{'type':'neoforge:item_exists','item':output}],**recipe}
for metal in ('tin','silver','aluminium','uranium'):
    crushed='crushed_raw_'+('aluminum' if metal=='aluminium' else metal)
    source={'item':'create:'+crushed}
    target='ic2:'+ (metal+'_ingot' if metal in ('tin','silver') else 'ingot_'+metal)
    for method,ticks in [('smelting',200),('blasting',100)]:
        put('data/create/recipe/'+method+'/ingot_'+metal+'_compat_ic2',
            with_output(target,type='minecraft:'+method,category='blocks',cookingtime=ticks,
                        experience=0.1,ingredient=source,result={'id':target}))
    nugget='ic2:nugget_'+metal
    put('data/create/recipe/splashing/ic2/'+crushed,with_output(nugget,type='create:splashing',
        ingredients=[source],results=[{'id':nugget,'count':9}]))
