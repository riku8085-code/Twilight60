package dev.trailprobe;

import dev.traildogs.*;
import doggytalents.DoggyEntityTypes;
import doggytalents.DoggyItems;
import doggytalents.common.entity.Dog;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.living.BabyEntitySpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import doggytalents.common.storage.DogRespawnStorage;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import java.util.*;
import java.nio.file.Files;

@Mod("trailprobe")
public final class Probe {
    private volatile boolean started, ready, failed, moved;
    private volatile int change;
    private BlockPos mid;
    private int serverTicks, ticks;
    private static final boolean PORTRAITS=Boolean.getBoolean("traildogs.portraits");

    private volatile int offer;
    private Dog black;
    private volatile int posed=-1;
    private int frameIndex=-1,settle;
    private final UUID[] ids=new UUID[Breed.values().length];
    private double offset(int i){return (i-(ids.length-1)*.5)*(ids.length==7?1.50:1.68);}
    public Probe(){
        if(!Boolean.getBoolean("traildogs.demo"))return;
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class,this::client);
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class,this::server);
    }
    private static void check(boolean b,String msg){if(!b)throw new AssertionError(msg);}
    private static void log(Object o){System.out.println("TRAIL_TEST "+o);}
    private void fail(Throwable e){log("FAIL "+e); e.printStackTrace();failed=true;}

    private void server(ServerTickEvent.Post e) {
        var server=e.getServer();
        if(!server.isDemo()||!started||failed||server.getPlayerList().getPlayers().isEmpty())return;
        var l=server.overworld();
        var player=server.getPlayerList().getPlayers().getFirst();
        try{
            if(++serverTicks==34)stage(l,player);
            if(!ready)return;
            if(offer!=0){
                player.setItemInHand(InteractionHand.MAIN_HAND,offer>0?new ItemStack(Items.BONE):ItemStack.EMPTY);
                offer=0;
            }
            if(harvest==1)prepareHarvest(l,player,true);
            if(harvest==3||harvest==6)verifyHarvest(l,player);
            if(change!=0){
                int view=change; change=0;
                if(PORTRAITS && view>=10){
                    pose(l,player,view-10);
                    return;
                }
                if(view==5){
                    for(int x=-8;x<=8;x++)for(int z=-4;z<=1;z++)
                        l.setBlockAndUpdate(mid.offset(x,0,z),Blocks.GRASS_BLOCK.defaultBlockState());
                    l.setBlockAndUpdate(mid.above(),Blocks.OAK_PLANKS.defaultBlockState());
                }
                for(int i=0;i<ids.length;i++)if(l.getEntity(ids[i]) instanceof Dog d){
                    d.setOrderedToSit(view==2||view==3);
                    d.setInSittingPose(view==2||view==3);
                    if(view==3)d.setDogRestingState(Dog.RestingState.LYING);
                    float rot=view==1?32:view==4?(float)Math.toDegrees(Math.atan2(offset(i),5.1))+32:0;
                    if(view==5 || view==6){
                        boolean mini=i==2;
                        boolean pair=mini||i==3;
                        double x=pair?(mini?-1:1)*(view==5?1.42:.70):(i<2?i-5:i);
                        if(view==6) l.setBlockAndUpdate(mid.above(),Blocks.AIR.defaultBlockState());
                        d.teleportTo(mid.getX()+.5+x,mid.getY()+1,mid.getZ()+.5);
                        rot=pair?(mini?-1:1)*(view==5?57:56):0;
                    }
                    d.setYRot(rot);d.setYHeadRot(rot);d.setYBodyRot(rot);
                }
                camera(l,player,view);
                moved=true;
            }
        }catch(Throwable t){fail(t);}
    }

    private static final int[][] PAIRS={{0,4},{1,6},{5,2},{3,7}};
    private final int[] seen=new int[8];
    private void pose(ServerLevel l,ServerPlayer p,int frame){
        int group=frame%4;
        boolean sit=frame>=4;
        for(int i=0;i<8;i++){
            Dog d=i==7?black:(Dog)l.getEntity(ids[i]);
            int side=i==PAIRS[group][0]?-1:i==PAIRS[group][1]?1:0;
            double x=side==0?7+i:side*.67;
            float rot=side*15;
            d.setOrderedToSit(sit);d.setInSittingPose(sit);
            d.setDogRestingState(frame>=8?Dog.RestingState.LYING:Dog.RestingState.values()[0]);
            d.teleportTo(mid.getX()+.5+x,mid.getY(),mid.getZ()+.5+(i==2?.39:0));
            d.setYRot(rot);d.setYBodyRot(rot);d.setYHeadRot(rot);
        }
        p.teleportTo(l,mid.getX()+.5,mid.getY(),mid.getZ()+3.63,180,frame>=8?26:group==2?20:18);
        posed=frame;
    }
    private static Object field(Object o,String name)throws Exception{
        var f=o.getClass().getDeclaredField(name); f.setAccessible(true);return f.get(o);
    }
    private void measure(Minecraft mc,int group,int sample)throws Exception{
        for(var entity:mc.level.entitiesForRendering())if(entity instanceof Dog d){
            int i=d.getUUID().equals(black.getUUID())?7:Arrays.asList(ids).indexOf(d.getUUID());
            if(i!=PAIRS[group][0]&&i!=PAIRS[group][1])continue;
            if(sample>=68&&sample<92)d.walkAnimation.update(.79f,1);
            Object model=d.getClientSkin().getCustomModel().getValue();
            Object face=((Map<?,?>)field(model,"expressions")).get(d);
            if(face==null)continue;
            if(sample==37)check(d.getOwner()==mc.player && mc.player.getMainHandItem().is(Items.BONE),"owner bone "+i);
            float tilt=(float)field(face,"tilt"),pant=(float)field(face,"pant"),eyes=(float)field(face,"eyes");
            float brow=Math.max((float)field(face,"left"),(float)field(face,"right"));
            float ear=Math.max((float)field(face,"earL"),(float)field(face,"earR"));
            if(sample>=20&&sample<47&&Math.abs(tilt)>.16f&&brow>.018f&&ear>.14f)seen[i]|=1;
            if(sample>=80&&sample<108&&pant>.65f)seen[i]|=2;
            if(sample>=141&&sample<150&&pant==0)seen[i]|=4;
            if(sample<150&&eyes<.5f)seen[i]|=8;
            if(sample==151&&(int)field(model,"mode")==1)seen[i]|=16;
            if(sample==152&&(int)field(model,"mode")==2&&eyes<.1f&&pant==0&&tilt==0)seen[i]|=32;
        }
    }
    private void camera(ServerLevel l,ServerPlayer p,int view){
        if(view>=5){
            p.teleportTo(l,mid.getX()+.5,mid.getY(),mid.getZ()+.5+(view==5?3.25:2.35),180,view==5?2:4);
            return;
        }
        boolean single=view==1||view==2;
        p.teleportTo(l,mid.getX()+.5+(single?offset(0)-.16:0),mid.getY(),mid.getZ()+.5+(single?(ids.length==7?1.99:2.18):5.26),180,single?(ids.length==7?32:24):12);
    }

    // Temporarily put each habitat into one isolated demo section. Exercise the real spawn path
    // and restore every cell even if an assertion fails. No pre-existing save can reach here.
    private void stage(ServerLevel l, ServerPlayer player){
        var origin=player.blockPosition();
        mid=new BlockPos((origin.getX()&~15)+8,((origin.getY()+24)&~15)+8,(origin.getZ()&~15)+8);
        l.setDayTime(2200);l.setWeatherParameters(10000,0,false,false);
        for(int i=-16;i<=16;i++)for(int k=-12;k<=11;k++)
            l.setBlockAndUpdate(mid.offset(i,-1,k),Blocks.GRASS_BLOCK.defaultBlockState());
        for(int i=-16;i<=16;i++)for(int z=-12;z<=-3;z++){
            int up=z<=-8?2:z<=-5?1:0;
            if((i+z)%7==0&&z<=-6)up++;
            for(int j=0;j<up;j++)l.setBlockAndUpdate(mid.offset(i,j,z),Blocks.GRASS_BLOCK.defaultBlockState());
            if((3*i+z)%5==0 && z<-3)l.setBlockAndUpdate(mid.offset(i,up,z),
                (i%2==0?Blocks.OXEYE_DAISY:Blocks.CORNFLOWER).defaultBlockState());
            else if((i+z)%3==0)l.setBlockAndUpdate(mid.offset(i,up,z),Blocks.SHORT_GRASS.defaultBlockState());
        }
        for(int x:new int[]{-15,-10,-6,-1,5,9,14}){
            int z=x%2==0?-7:-9;
            for(int y=0;y<=6;y++)l.setBlockAndUpdate(mid.offset(x,y,z),
                (x%2==0?Blocks.OAK_LOG:Blocks.BIRCH_LOG).defaultBlockState());
            for(int y=5;y<=8;y++)for(int a=-3;a<=3;a++)for(int k=-2;k<=2;k++)
                if((a!=0||k!=0||y>6) && a*a+k*k<=13-(y-5)*3)
                    l.setBlockAndUpdate(mid.offset(x+a,y,z+k),Blocks.OAK_LEAVES.defaultBlockState()
                        .setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT,true));
        }
        camera(l,player,0);
        var type=DoggyEntityTypes.DOG.get();
        check(SpawnPlacements.getPlacementType(type)==SpawnPlacementTypes.ON_GROUND,"wrong placement");
        var sec=l.getChunkAt(mid).getSection(l.getSectionIndex(mid.getY()));
        var pal=(PalettedContainer<Holder<Biome>>)sec.getBiomes();
        var picked=new EnumMap<Breed,Dog>(Breed.class);
        var old=new ArrayList<Holder<Biome>>();
        for(int k=0;k<64;k++)old.add(pal.get(k&3,k>>4,(k>>2)&3));
        int tested=0;
        try{
            for(var b:l.registryAccess().registryOrThrow(Registries.BIOME).holders().toList()){
                var breed=Breed.forBiome(b);
                if(breed==null)continue;
                var entries=b.value().getMobSettings().getMobs(MobCategory.CREATURE).unwrap();
                check(entries.stream().anyMatch(s->s.type==type),"spawn list "+b.key());
                for(int k=0;k<64;k++)pal.getAndSet(k&3,k>>4,(k>>2)&3,b);
                check(l.getBiome(mid).is(b.key()),"biome swap");
                check(SpawnPlacements.checkSpawnRules(type,l,MobSpawnType.NATURAL,mid,l.random),"spawn rule "+b.key());
                Dog d=type.create(l);
                d.moveTo(mid.getX()+.5,mid.getY(),mid.getZ()+.5,0,0);
                EventHooks.finalizeMobSpawn(d,l,l.getCurrentDifficultyAt(mid),tested%2==0?MobSpawnType.NATURAL:MobSpawnType.CHUNK_GENERATION,null);
                check(Breed.of(d)==breed && Breed.forSkin(d)==breed && !d.isTame(),"wild breed "+b.key());
                if(breed==Breed.GIANT_SCHNAUZER){
                    Dog gray=null, dark=null;
                    for(int attempt=0;attempt<64&&(gray==null||dark==null);attempt++){
                        Dog animal=type.create(l);
                        animal.moveTo(mid.getX()+.5,mid.getY(),mid.getZ()+.5,0,0);
                        EventHooks.finalizeMobSpawn(animal,l,l.getCurrentDifficultyAt(mid),MobSpawnType.NATURAL,null);
                        check(Breed.of(animal)==breed&&Breed.forSkin(animal)==breed,"giant coat identity");
                        if(Breed.isGrayGiant(animal))gray=animal;else dark=animal;
                    }
                    check(gray!=null&&dark!=null,"both natural coats");
                    log("gray and black giants "+b.key());
                    black=dark;d=gray;
                }
                picked.putIfAbsent(breed,d);
                tested++;
            }
        } finally{
            for(int k=0;k<64;k++)pal.getAndSet(k&3,k>>4,(k>>2)&3,old.get(k));
        }
        check(tested==24&&picked.size()==ids.length,"biomes "+tested);
        log("habitats="+tested+" breeds="+picked.size()+"; spawn tables, ground check and natural/chunk spawn events OK");
        player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(DoggyItems.TRAINING_TREAT.get(),16));
        for(Breed b:Breed.values()){
            Dog d=picked.get(b);
            int i=b.ordinal();
            d.mobInteract(player,InteractionHand.MAIN_HAND);
            check(d.isTame()&&Breed.forSkin(d)==b,"tame "+b);
            d.setHealth(d.getMaxHealth());
            d.setPersistenceRequired();
            d.setNoAi(true);
            if(ids.length==7){
                d.setAge(0);
                d.setGender(doggytalents.api.feature.DogGender.MALE);
                log("model "+b+" age="+d.getAge()+" gender="+d.getGender()+" size="+d.getDogSize()+" scale="+d.getScale());
            }
            d.setOrderedToSit(false);d.setInSittingPose(false);
            float angle=(float)Math.toDegrees(Math.atan2(offset(i),5.1));
            d.moveTo(mid.getX()+.5+offset(i),mid.getY()+.02,mid.getZ()+.5,angle,0);
            d.setYHeadRot(angle);d.setYBodyRot(angle);
            ids[i]=d.getUUID();
            check(l.addFreshEntity(d),"add "+b);
            var n=d.saveWithoutId(new CompoundTag());
            Dog copy=type.create(l);
            copy.load(n);
            NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.EntityJoinLevelEvent(copy,l,true));
            check(Breed.of(copy)==b && Breed.forSkin(copy)==b,"NBT identity "+b);
            if(b==Breed.GIANT_SCHNAUZER)check(Breed.isGrayGiant(copy),"gray persisted");
            check(copy.getMaxHealth()==d.getMaxHealth() && copy.getHealth()==d.getHealth(),"NBT HP "+b);
            check(Math.abs(copy.getAttributeValue(Attributes.ATTACK_DAMAGE)-(4+b.attack))<.01,"attack "+b);
            log(b+" HP="+copy.getMaxHealth()+" atk="+copy.getAttributeValue(Attributes.ATTACK_DAMAGE)
                +" def="+copy.getArmorValue()+" speed="+copy.getAttributeValue(Attributes.MOVEMENT_SPEED));
        }
        Dog golden=picked.get(Breed.GOLDEN),tosa=picked.get(Breed.TOSA);
        Dog older=type.create(l);older.tame(player);
        older.setDogSkinData(golden.getSkinData().copy());
        player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.PAPER));
        NeoForge.EVENT_BUS.post(new PlayerInteractEvent.EntityInteract(player,InteractionHand.MAIN_HAND,older));
        check(Breed.of(older)==null,"automatic registration");
        player.setShiftKeyDown(true);
        NeoForge.EVENT_BUS.post(new PlayerInteractEvent.EntityInteract(player,InteractionHand.MAIN_HAND,older));
        check(Breed.of(older)==Breed.GOLDEN,"paper");
        older.setDogSkinData(tosa.getSkinData().copy());
        NeoForge.EVENT_BUS.post(new PlayerInteractEvent.EntityInteract(player,InteractionHand.MAIN_HAND,older));
        check(Breed.of(older)==Breed.GOLDEN && Breed.forSkin(older)==Breed.TOSA,"cosmetic independence");
        player.setShiftKeyDown(false);player.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        var child=(Dog)golden.getBreedOffspring(l,tosa);
        NeoForge.EVENT_BUS.post(new BabyEntitySpawnEvent(golden,tosa,child));
        check((Breed.of(child)==Breed.GOLDEN||Breed.of(child)==Breed.TOSA)&&Breed.forSkin(child)==Breed.of(child),"pup");
        log("taming, NBT reload, paper registration, reskin independence and pup inheritance OK");
        var record=DogRespawnStorage.get(l).putData(older);
        Dog revived=record.respawn(l,player,mid.offset(10,0,-2));
        check(Breed.of(revived)==Breed.GOLDEN&&Breed.forSkin(revived)==Breed.TOSA,"DTN revival");
        check(revived.getMaxHealth()==golden.getMaxHealth(),"revival stats");
        revived.discard();
        Dog snow=picked.get(Breed.SAMOYED);
        check(hit(snow,l.damageSources().freeze())==0,"freeze");
        for(Breed b:Breed.values())if(b.id.endsWith("schnauzer"))
            check(hit(picked.get(b),l.damageSources().fall())==2,"fall "+b);
        var zombie=EntityType.ZOMBIE.create(l);
        check(hit(zombie,l.damageSources().mobAttack(picked.get(Breed.SHEPHERD)))==10,"shepherd");
        check(hit(zombie,l.damageSources().mobAttack(picked.get(Breed.DOBERMAN)))==12,"doberman");
        zombie.setHealth(4);
        check(hit(zombie,l.damageSources().mobAttack(picked.get(Breed.DOBERMAN)))==8,"second strike");
        check(tosa.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE)>=.5,"tosa resistance");
        var floor=snow.blockPosition().below();
        int ticks0=snow.tickCount;
        snow.tickCount=1000-(snow.getId()%10);
        l.setBlockAndUpdate(floor,Blocks.SNOW_BLOCK.defaultBlockState());
        NeoForge.EVENT_BUS.post(new EntityTickEvent.Post(snow));
        check(snow.getAttributeValue(Attributes.MOVEMENT_SPEED)>.37,"snow acceleration");
        l.setBlockAndUpdate(floor,Blocks.GRASS_BLOCK.defaultBlockState());
        NeoForge.EVENT_BUS.post(new EntityTickEvent.Post(snow));
        check(snow.getAttributeValue(Attributes.MOVEMENT_SPEED)<.32,"snow speed reset");
        snow.tickCount=ticks0;
        ticks0=golden.tickCount;golden.tickCount=1200-(golden.getId()%120);
        golden.setHealth(golden.getMaxHealth()-2);
        NeoForge.EVENT_BUS.post(new EntityTickEvent.Post(golden));
        check(golden.getHealth()==golden.getMaxHealth()-1,"heal");
        golden.setHealth(golden.getMaxHealth());golden.tickCount=ticks0;
        log("DTN respawn and all breed traits OK");
        black.tame(player);black.setNoAi(true);black.setAge(0);
        black.setGender(doggytalents.api.feature.DogGender.MALE);
        black.moveTo(mid.getX()-8,mid.getY(),mid.getZ()+.5,0,0);
        check(l.addFreshEntity(black),"black spawn");
        Dog gray=picked.get(Breed.GIANT_SCHNAUZER);
        check(!Breed.isGrayGiant(black)&&Breed.isGrayGiant(gray)&&black.getMaxHealth()==gray.getMaxHealth(),"compare coats");
        var g2=type.create(l);g2.tame(player);g2.setDogSkinData(gray.getSkinData().copy());
        player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.PAPER));player.setShiftKeyDown(true);
        NeoForge.EVENT_BUS.post(new PlayerInteractEvent.EntityInteract(player,InteractionHand.MAIN_HAND,g2));
        player.setShiftKeyDown(false);player.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        check(Breed.of(g2)==Breed.GIANT_SCHNAUZER&&Breed.isGrayGiant(g2),"register gray");
        Dog gc=type.create(l);
        NeoForge.EVENT_BUS.post(new BabyEntitySpawnEvent(gray,g2,gc));
        check(Breed.of(gc)==Breed.GIANT_SCHNAUZER&&Breed.isGrayGiant(gc),"gray pup");
        log("gray skin registration, NBT, gray pup and identical HP OK");
        snowEncounter(l);
        ready=true;
    }
    private void snowEncounter(ServerLevel l) {
        var base=mid.offset(32,0,0);
        var cp=new net.minecraft.world.level.ChunkPos(base);
        var sky=l.registryAccess().registryOrThrow(Registries.BIOME)
            .getHolderOrThrow(net.minecraft.world.level.biome.Biomes.SNOWY_PLAINS);
        var sec=l.getChunkAt(base).getSection(l.getSectionIndex(base.getY()));
        var pal=(PalettedContainer<Holder<Biome>>)sec.getBiomes();
        var prev=new ArrayList<Holder<Biome>>();
        for(int k=0;k<64;k++)prev.add(pal.getAndSet(k&3,k>>4,(k>>2)&3,sky));
        try {
            for(int x=-8;x<8;x++)for(int z=-8;z<8;z++)
                l.setBlockAndUpdate(base.offset(x,-1,z),Blocks.SNOW_BLOCK.defaultBlockState());
            var rng=net.minecraft.util.RandomSource.create(170121L);
            int attempts=0;
            for(;attempts<400;attempts++){
                net.minecraft.world.level.NaturalSpawner.spawnMobsForChunkGeneration(l,sky,cp,rng);
                var list=l.getEntitiesOfClass(Dog.class,new net.minecraft.world.phys.AABB(base).inflate(9));
                for(Dog d:list)if(l.getBiome(d.blockPosition()).is(sky.key())){
                    check(!d.isTame() && Breed.of(d)==Breed.SAMOYED && Breed.forSkin(d)==Breed.SAMOYED,
                        "natural spawner identity "+Breed.of(d));
                    log("NaturalSpawner spawned a wild Samoyed on snow after "+(attempts+1)+" chunk rolls");
                    return;
                }
            }
            throw new AssertionError("no natural snow encounter, light="+l.getRawBrightness(base,0)+" sky="+l.canSeeSky(base));
        }finally{
            for(int k=0;k<64;k++)pal.getAndSet(k&3,k>>4,(k>>2)&3,prev.get(k));
        }
    }
    private float hit(LivingEntity d,net.minecraft.world.damagesource.DamageSource src) {
        var e=new LivingIncomingDamageEvent(d,new DamageContainer(src,8f));
        NeoForge.EVENT_BUS.post(e);
        return e.isCanceled()?0:e.getAmount();
    }
    // In the disposable demo only, drive the normal client mining path. Both
    // mods listen to BreakSpeed and then send their own requests to the server.
    private volatile int harvest;
    private boolean enabled;
    private int elapsed;
    private BlockPos target;
    private void prepareHarvest(ServerLevel l, ServerPlayer p, boolean tree){
        target=mid.offset(tree?-1:1,0,8);
        p.teleportTo(l,mid.getX()+.5,mid.getY(),mid.getZ()+5.5,0,14);
        p.getInventory().selected=0;
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(tree?Items.DIAMOND_AXE:Items.DIAMOND_PICKAXE));
        p.inventoryMenu.broadcastChanges();
        for(int i=0;i<3;i++)l.setBlockAndUpdate(target.above(i),
            (tree?Blocks.OAK_LOG:Blocks.COAL_ORE).defaultBlockState());
        l.setBlockAndUpdate(target.above(3),(tree?Blocks.OAK_LEAVES:Blocks.STONE).defaultBlockState());
        l.setBlockAndUpdate(target.east(),Blocks.COBBLESTONE.defaultBlockState());
        log("prepared "+target+" "+p.gameMode.getGameModeForPlayer());
        harvest=tree?2:5;
    }
    private void verifyHarvest(ServerLevel l,ServerPlayer p){
        boolean tree=harvest==3;
        for(int i=0;i<3;i++)check(l.getBlockState(target.above(i)).isAir()==(enabled||i==0),
            "harvest failed "+target.above(i)+" "+l.getBlockState(target.above(i)));
        check(l.getBlockState(target.east()).is(Blocks.COBBLESTONE),"side block broken");
        if(!tree)check(l.getBlockState(target.above(3)).is(Blocks.STONE),"cap broken");
        if(!enabled){
            log((tree?"CutAllSMP":"MineAllSMP")+" off: only the target broke");
            enabled=true;prepareHarvest(l,p,tree);return;
        }
        log((tree?"CutAllSMP oak":"MineAllSMP coal")+" 3/3 from one target, neighboring stone intact");
        enabled=false;
        if(tree)prepareHarvest(l,p,false);else harvest=7;
    }
    private void tryHarvest(Minecraft mc){
        if(harvest==0){
            log("starting harvest demo");harvest=1;return;
        }
        if(harvest==7){log("PASS");mc.stop();return;}
        if(harvest!=2&&harvest!=5)return;
        boolean tree=harvest==2;
        elapsed++;
        if(enabled && (elapsed==7||elapsed==9)){
            String toggle=tree?"key.cutall.toggle":"key.mineall.toggle";
            String expected=tree?"key.keyboard.f6":"key.keyboard.f7";
            var key=Arrays.stream(mc.options.keyMappings).filter(k->toggle.equals(k.getName())).findFirst().orElseThrow();
            check(expected.equals(key.getKey().getName()),toggle+" mapped to "+key.getKey().getName());
            check(Arrays.stream(mc.options.keyMappings).filter(k->k.getKey().equals(key.getKey())).count()==1,"duplicate "+expected);
            net.minecraft.client.KeyMapping.set(key.getKey(),elapsed==7);
            if(elapsed==7)log(toggle+" "+expected);
        }
        if(elapsed<15)return;
        check(elapsed<125,"timeout "+target+" "+mc.player.getMainHandItem()+" "+mc.level.getBlockState(target));
        if(elapsed==15){
            check(mc.player.getMainHandItem().is(tree?Items.DIAMOND_AXE:Items.DIAMOND_PICKAXE),"tool sync");
            check(mc.level.getBlockState(target).is(tree?Blocks.OAK_LOG:Blocks.COAL_ORE),"block sync");
            mc.gameMode.startDestroyBlock(target,Direction.NORTH);
        }else if(!mc.level.getBlockState(target).isAir()){
            mc.gameMode.continueDestroyBlock(target,Direction.NORTH);
        }else if(elapsed>50){
            mc.gameMode.stopDestroyBlock();elapsed=0;harvest=tree?3:6;
        }
    }
    private void client(ClientTickEvent.Post e){
        var mc=Minecraft.getInstance();
        if(!mc.isDemo()||!Files.isRegularFile(mc.gameDirectory.toPath().resolve("demo-probe-only.flag")))return;
        if(failed){mc.stop();return;}
        try{
            if(!started && mc.screen instanceof TitleScreen title && mc.getOverlay()==null){
                var save=mc.gameDirectory.toPath().resolve("saves/Demo_World");
                if(Files.exists(save))try(var a=Files.list(save)){
                    check(!Files.isSymbolicLink(save)&&a.allMatch(p->p.getFileName().toString().equals("session.lock")&&!Files.isSymbolicLink(p)),"must be a new demo world");
                }
                started=true;log("starting demo");
                mc.createWorldOpenFlows().createFreshLevel("Demo_World",MinecraftServer.DEMO_SETTINGS,
                    WorldOptions.DEMO_OPTIONS,WorldPresets::createNormalWorldDimensions,title);
                return;
            }
            if(mc.screen instanceof DemoIntroScreen)mc.setScreen(null);
            if(!ready||mc.level==null||mc.player==null||mc.getOverlay()!=null)return;
            mc.options.hideGui=true;
            ticks++;
            if(ticks==44){
                int n=0;
                for(var entity:mc.level.entitiesForRendering())if(entity instanceof Dog d){
                    int i=Arrays.asList(ids).indexOf(d.getUUID());
                    if(i<0)continue;
                    var skin=d.getClientSkin();
                    check(skin.useCustomModel()&&skin.getCustomModel().getValue() instanceof TrailModel,
                        "model "+i+" "+skin.getName()+" "+d.getSkinData().getHash());
                    check(Breed.forSkin(d)==Breed.values()[i],"skin order");
                    if(i==Breed.GIANT_SCHNAUZER.ordinal())check(Breed.isGrayGiant(d)&&skin.getName().contains("グレー"),"gray client "+skin.getName());
                    if(ids.length==7){
                        var model=skin.getCustomModel().getValue();
                        check(model.hasDefaultScale() && model.getDefaultScale()>0 && model.getDefaultScale()<1,"scale "+i);
                        check(d.getScale()==1f, "expected standard adult for measurement");
                        log("client "+Breed.values()[i]+" body/shadow scale="+model.getDefaultScale());
                    }
                    n++;
                }
                check(n==ids.length,"render count "+n);
                log(n+" synchronized client models OK");
                if(PORTRAITS){
                    check(n==7,"portrait roster");
                    log("demo player "+mc.player.getSkin().texture());
                    mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
                    mc.options.fov().set(32);
                    frameIndex=0;change=10;return;
                }
                snap(mc,n==7?"seven":"six");
            }
            if(PORTRAITS){
                if(frameIndex<0||posed!=frameIndex||++settle<24)return;
                int group=frameIndex%4;
                if(frameIndex<4){
                    int sample=settle-24;
                    if(sample==15)offer=1;
                    if(sample==52)offer=-1;
                    if(sample<150){
                        measure(mc,group,sample);
                        snap(mc,"clip"+group+"-"+sample);
                        return;
                    }
                    frameIndex+=4;
                }else if(frameIndex<8){
                    measure(mc,group,151);
                    snap(mc,"sit-"+group);
                    frameIndex+=4;
                }else{
                    measure(mc,group,152);
                    snap(mc,"rest-"+group);
                    log("pair "+group+" reactions "+Arrays.toString(seen));
                    frameIndex=group+1;
                    if(frameIndex==4){
                        for(int i=0;i<8;i++)check(seen[i]==63,"expression "+i+" mask "+seen[i]);
                        log("8 skins bone blink ears pant sit rest OK");log("PASS");mc.stop();return;
                    }
                }
                change=10+frameIndex;settle=0;return;
            }
            if(ticks==49)change=1;
            if(ticks==78)snap(mc,"golden");
            if(ticks==83)change=2;
            if(ticks==118)snap(mc,"sit");
            if(ticks==123)change=3;
            if(ticks==159)snap(mc,"rest");
            if(ticks==165)change=4;
            if(ticks==199)snap(mc,"side");
            if(ids.length==7){
                if(ticks==205){mc.options.fov().set(45);change=5;}
                if(ticks==242)snap(mc,"block");
                if(ticks==247){mc.options.fov().set(41);change=6;}
                if(ticks==286)snap(mc,"pair");
            }
            if(ticks>=(ids.length==7?303:216)){
                var loaded=net.neoforged.fml.ModList.get();
                if(loaded.isLoaded("cutallsmp")||loaded.isLoaded("mineallsmp")){
                    check(loaded.isLoaded("cutallsmp")&&loaded.isLoaded("mineallsmp")&&!loaded.isLoaded("oreexcavation"),"harvest mod set");
                    tryHarvest(mc);
                }else{log("PASS");mc.stop();}
            }
        }catch(Throwable t){fail(t);}
    }
    private static void snap(Minecraft mc,String name){Screenshot.grab(mc.gameDirectory,name+".png",mc.getMainRenderTarget(),msg->{});}
}
