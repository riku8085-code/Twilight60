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
    private final WolfdogProbe hunt=new WolfdogProbe();
    private Dog black;
    private volatile int posed=-1;
    private int frameIndex=-1,settle;
    private int paperLines, passiveLines;
    private String natureLine="", behaviorLine="";
    private int breedWidth;
    private final UUID[] ids=new UUID[Breed.values().length];
    private double offset(int i){return (i-(ids.length-1)*.5)*(ids.length>=12?1.32:1.68);}
    public Probe(){
        if(!Boolean.getBoolean("traildogs.demo"))return;
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class,this::client);
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class,this::server);
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.RenderGuiEvent.Pre.class,e->{
            if(PORTRAITS && ready && frameIndex>=12 && (frameIndex<30 || frameIndex>=34))e.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.RenderHandEvent.class,e->{
            if(PORTRAITS && ready && frameIndex>=12 && (frameIndex<30 || frameIndex>=34))e.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.ClientChatReceivedEvent.class,e->{
            var msg=e.getMessage().getString();
            if(msg.startsWith("性格  "))natureLine=msg;
            if(msg.startsWith("行動  "))behaviorLine=msg;
            if(msg.startsWith("犬種補正  "))breedWidth=Minecraft.getInstance().font.width(e.getMessage());
            if(msg.contains("隠れ特性  吹雪") && msg.contains("移動速度低下Ⅱ") && msg.contains("10秒"))passiveLines++;
            if(msg.contains("レア補正") && msg.contains("最大HP +6") && msg.contains("攻撃 +1") && msg.contains("防御 +1"))paperLines++;
        });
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
            hunt.observe(player);
            if(offer!=0){
                player.setItemInHand(InteractionHand.MAIN_HAND,offer>0?new ItemStack(Items.BONE):ItemStack.EMPTY);
                offer=0;
            }
            if(harvest==1)prepareHarvest(l,player,true);
            if(harvest==3||harvest==6)verifyHarvest(l,player);
            if(change!=0){
                int view=change; change=0;
                if(PORTRAITS && view>=10){
                    if(view==52){
                        for(var row:gallery)for(var photoDog:row)photoDog.discard();
                        hunt.prepare(l,player,mid);posed=42;
                    }else if(view==53){hunt.release(l,player,mid);posed=43;}
                    else if(view>=47)newBreeds(l,player,view-10);
                    else if(view>=44)huskyView(l,player,view-10);
                    else if(view>=40)inspectRare(l,player,view-10);
                    else if(view>=34)extraPose(l,player,view-10);
                    else if(view>=22)galleryPose(l,player,view-22);else pose(l,player,view-10);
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
    private final Dog[][] gallery=new Dog[Breed.values().length][3];
    // Park the 42 models on a grid behind the camera, away from the staging area.
    private void park(Dog d,int i,int k){
        d.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
        d.teleportTo(mid.getX()-8+i*1.5,mid.getY(),mid.getZ()+7.5+k*1.55);
    }
    private void extraPose(ServerLevel l,ServerPlayer p,int frame){
        boolean pack=frame==24;
        double[] x={-2.31,-1.10,.08,1.18,2.34};
        for(int i=0;i<gallery.length;i++)for(int k=0;k<3;k++){
            var d=gallery[i][k];
            boolean visible=pack?i>=7&&i<12&&k==0:i==frame-18;
            if(!visible){park(d,i,k);continue;}
            double dx=pack?x[i-7]:(k-1)*(i==8?2.27:1.75);
            double dz=pack?(i==7||i==9?.53:i==8?-.42:0):i==8?-.54:0;
            boolean sit=visible&&!pack&&k==1,rest=visible&&!pack&&k==2;
            d.setOrderedToSit(sit);d.setInSittingPose(sit);
            d.setDogRestingState(rest?Dog.RestingState.LYING:Dog.RestingState.values()[0]);
            d.teleportTo(mid.getX()+.5+dx,mid.getY(),mid.getZ()+.5+dz);
            float rot=pack?(float)(dx*9.1+(i==7?-23:i==8?-31:i==9?29:i==10?19:12)):k==0?-83:k==1?23:48;
            d.setYRot(rot);d.setYBodyRot(rot);d.setYHeadRot(rot);
        }
        p.teleportTo(l,mid.getX()+.5,mid.getY(),mid.getZ()+(pack?5.89:6.43),180,pack?11:12);
        posed=frame;
    }
    private void newBreeds(ServerLevel l,ServerPlayer p,int frame){
        boolean pair=frame==41,small=frame==37||frame==39,poses=frame==39||frame==40;
        for(Breed breed:Breed.values())for(int k=0;k<3;k++){
            int row=breed.ordinal();
            Dog d=gallery[row][k];
            boolean mini=breed==Breed.DACHSHUND,large=breed==Breed.WOLFDOG;
            if(pair?(!mini&&!large)||k!=0:!(small?mini:large)){park(d,row,k);continue;}
            boolean sit=poses && k>=1,rest=poses && k==2;
            d.setOrderedToSit(sit);d.setInSittingPose(sit);
            d.setDogRestingState(rest?Dog.RestingState.LYING:Dog.RestingState.NONE);
            double dx=pair?(mini?-.70:.49):(k-1)*(mini?1.07:1.73);
            double dz=pair?(mini?.47:-.12):(k==1?.19:0);
            float yaw=pair?(mini?-54:36):poses?(k==0?-84:k==1?12:53):(k==0?-55:k==1?-8:42);
            d.teleportTo(mid.getX()+.5+dx,mid.getY(),mid.getZ()+.5+dz);
            d.setYRot(yaw);d.setYBodyRot(yaw);d.setYHeadRot(yaw);
        }
        p.teleportTo(l,mid.getX()+.5,mid.getY(),mid.getZ()+.5+(pair?3.91:small?3.92:6.15),180,pair?14:small?19:9);
        posed=frame;
    }
    private boolean posesReady(Minecraft mc,int frame)throws Exception {
        boolean pair=frame==41;
        for(Breed breed:List.of(Breed.DACHSHUND,Breed.WOLFDOG)){
            if(!pair && (frame%2==1)!=(breed==Breed.DACHSHUND))continue;
            for(int k=0;k<(pair?1:3);k++){
                var animal=gallery[breed.ordinal()][k];
                if(!(mc.level.getEntity(animal.getId()) instanceof Dog d))return false;
                Object model=d.getClientSkin().getCustomModel().getValue();
                int expected=frame==39||frame==40?k:0;
                if((int)field(model,"mode")!=expected)return false;
                var face=((Map<?,?>)field(model,"expressions")).get(d);
                if(face==null)return false;
                float eyes=(float)field(face,"eyes");
                if(expected==2?eyes>.10f:eyes<.97f)return false;
            }
        }
        return true;
    }
    private void huskyView(ServerLevel l,ServerPlayer p,int frame){
        p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        int row=Breed.HUSKY.ordinal();
        boolean sleep=frame==36,solo=frame==35;
        for(int k=0;k<3;k++){
            var d=gallery[row][k];
            if(solo && k!=0){park(d,row,k);continue;}
            float yaw=solo?0:(k-1)*14;
            d.setOrderedToSit(sleep);d.setInSittingPose(sleep);
            d.setDogRestingState(sleep?Dog.RestingState.LYING:Dog.RestingState.NONE);
            d.teleportTo(mid.getX()+.5+(solo?0:(k-1)*.86),mid.getY(),mid.getZ()+.5);
            d.setYRot(yaw);d.setYBodyRot(yaw);d.setYHeadRot(yaw);
        }
        p.teleportTo(l,mid.getX()+.5,mid.getY(),mid.getZ()+.5+(solo?2.65:3.57),180,solo?17:sleep?21:12);
        posed=frame;
    }
    private boolean huskyEyesReady(Minecraft mc,int frame)throws Exception{
        int row=Breed.HUSKY.ordinal();
        for(int k=0;k<(frame==35?1:3);k++){
            var d=(Dog)mc.level.getEntity(gallery[row][k].getId());
            if(d==null)return false;
            Object model=d.getClientSkin().getCustomModel().getValue();
            float blink=(float)field(model,"blink");
            if(frame==36?blink>.09f:blink<.98f)return false;
        }
        return true;
    }
    private void inspectRare(ServerLevel l,ServerPlayer p,int frame){
        var target=gallery[Breed.HUSKY.ordinal()][Math.min(2,frame-30)];
        if(frame<=32){
            for(int i=0;i<gallery.length;i++)for(int k=0;k<3;k++)park(gallery[i][k],i,k);
            target.setOrderedToSit(false);target.setInSittingPose(false);
            target.setDogRestingState(Dog.RestingState.values()[0]);
            target.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
            target.teleportTo(mid.getX()+.5,mid.getY(),mid.getZ()+.5);
            log("aim "+frame+" dead="+target.isRemoved()+" box="+target.getBoundingBox());
            target.setYRot(0);target.setYBodyRot(0);target.setYHeadRot(0);
            p.teleportTo(l,mid.getX()+.5,mid.getY(),mid.getZ()+3.06,180,23);
        }else{
            target.tame(p);
            target.setDogCustomName(net.minecraft.network.chat.Component.literal("コハク"));
            target.setHealth(target.getMaxHealth());
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.PAPER));
            var e=new PlayerInteractEvent.EntityInteract(p,InteractionHand.MAIN_HAND,target);
            NeoForge.EVENT_BUS.post(e);
            check(e.isCanceled()&&p.getMainHandItem().getCount()==1,"paper used");
            check(target.getCustomName()!=null&&"コハク".equals(target.getCustomName().getString()),"name");
            checkStats(target,Breed.HUSKY,2);
            for(var row:gallery)for(var model:row)check(!model.isRemoved()&&model.isAlive()&&!model.isDefeated(),"roster health "+model);
        }
        posed=frame;
    }

    private void checkStats(Dog d,Breed b,int tier){
        boolean rare=tier==2;
        check(RareBonus.active(d)==rare,"rare state "+b+" "+tier);
        boolean bond=b==Breed.WOLFDOG && d.isTame();
        double hp=d.getAttributeBaseValue(Attributes.MAX_HEALTH)+b.hp+Breed.hpOffset(d)+(rare?6:0)+(bond?4:0);
        double attack=d.getAttributeBaseValue(Attributes.ATTACK_DAMAGE)+b.attack+Breed.attackOffset(d)+(rare?1:0)+(bond?2:0);
        if(d.isTame())attack*=1+Nature.of(d).attack*.01;
        double armor=d.getAttributeBaseValue(Attributes.ARMOR)+b.armor+(rare?1:0)+(bond?1:0);
        check(Math.abs(d.getMaxHealth()-hp)<.01,"HP "+b+" "+d.getMaxHealth()+" expected "+hp);
        check(Math.abs(d.getAttributeValue(Attributes.ATTACK_DAMAGE)-attack)<.01,"attack "+b+" "+tier);
        check(Math.abs(d.getAttributeValue(Attributes.ARMOR)-armor)<.01,"armor "+b+" "+tier);
    }
    // Independent 1.4.0 reference scales in breed enum order.
    private static final double[] OLD={.79621274,.81707640,.64328110,.91034191,.83317852,.84561858,
        .86652292,.67165804,.82817565,.65045596,.71625070,.75145426};
    private static double ratio(int i) {
        return switch (Breed.values()[i]) {
            case SCHNAUZER,BEAGLE,SHIBA,BORDER_COLLIE,HUSKY,SAMOYED,DACHSHUND -> 1.25;
            default -> 1.10;
        };
    }
    private static void checkModel(int i,float scale){
        double expected=switch(Breed.values()[i]) {
            case DACHSHUND -> .60317774;
            case WOLFDOG -> .95397711;
            default -> OLD[i]*ratio(i);
        };
        check(Math.abs(scale-expected)<.000001,"scale "+Breed.values()[i]+" "+scale);
    }
    private void galleryPose(ServerLevel l,ServerPlayer p,int row){
        black.teleportTo(mid.getX()-10,mid.getY(),mid.getZ());
        for(var id:ids)l.getEntity(id).teleportTo(mid.getX()-10,mid.getY(),mid.getZ());
        for(int i=0;i<gallery.length;i++)for(int k=0;k<3;k++){
            var d=gallery[i][k];boolean mini=i==2||i==7||i==9;
            if(i!=row){park(d,i,k);continue;}
            double x=(k-1)*(mini?1.01:i==8?1.52:1.29)*ratio(i);
            float rot=(k-1)*18+(i>=7?(k==2?28:-26):0);
            d.teleportTo(mid.getX()+.5+x,mid.getY(),mid.getZ()+.5+(mini?.83:i==8?-.69:0)*ratio(i));
            d.setYRot(rot);d.setYBodyRot(rot);d.setYHeadRot(rot);
        }
        p.teleportTo(l,mid.getX()+.5,mid.getY(),mid.getZ()+.5+4.34*ratio(row),180,row==2||row==7||row==9?14:row==8?7:ratio(row)>1.2?8:10);
        posed=row+12;
    }
    private void galleryCheck(Minecraft mc,int row)throws Exception{
        int n=0;
        var tm=doggytalents.client.DogTextureManager.INSTANCE;
        var view=doggytalents.client.screen.DogNewInfoScreen.element.view.StyleView.view.SkinView.SkinView.class;
        var filter=view.getDeclaredMethod("filterValidDogSkin",List.class);filter.setAccessible(true);
        if(row==0){
            var plain=DoggyEntityTypes.DOG.get().create(mc.level);
            var ui=new doggytalents.client.screen.DogNewInfoScreen.element.view.StyleView.view.SkinView.SkinView(null,new TitleScreen(),plain);
            var options=(List<?>)filter.invoke(ui,tm.getAll());
            check(options.size()>1&&options.size()==tm.getAll().size()-3*ids.length,"ordinary skin menu "+options.size());
        }
        for(var e:mc.level.entitiesForRendering())if(e instanceof Dog d){
            for(int k=0;k<3;k++)if(d.getUUID().equals(gallery[row][k].getUUID())){
                var c=Coat.of(Breed.values()[row],k);
                check(Coat.current(d)==c&&d.getClientSkin().getCustomModel().getValue() instanceof TrailModel,"client skin "+c);
                checkModel(row,d.getClientSkin().getCustomModel().getValue().getDefaultScale());
                check(RareBonus.active(d)==(k==2),"synced rare modifier "+c);
                check(((Breed.Carrier)d).traildogs$traits()==((Breed.Carrier)gallery[row][k]).traildogs$traits(),"sync "+c);
                check(Ability.of(d)!=null && Ability.of(d)==Ability.of(gallery[row][k]),"ability sync "+c);
                var ui=new doggytalents.client.screen.DogNewInfoScreen.element.view.StyleView.view.SkinView.SkinView(null,new TitleScreen(),d);
                var options=(List<?>)filter.invoke(ui,tm.getAll());
                check(options.size()==1&&options.getFirst()==d.getClientSkin(),"menu "+c);
                n++;
            }
        }
        check(n==3,"gallery roster "+n);log("coats visible and picker locked "+Breed.values()[row]);
    }
    private void camera(ServerLevel l,ServerPlayer p,int view){
        if(view>=5){
            p.teleportTo(l,mid.getX()+.5,mid.getY(),mid.getZ()+.5+(view==5?3.25:2.35),180,view==5?2:4);
            return;
        }
        boolean single=view==1||view==2;
        p.teleportTo(l,mid.getX()+.5+(single?offset(0)-.16:0),mid.getY(),mid.getZ()+.5+(single?(ids.length>=12?1.99:2.18):5.26),180,single?(ids.length>=12?32:24):12);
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
                    for(int attempt=0;attempt<140&&(gray==null||dark==null);attempt++){
                        Dog animal=type.create(l);
                        animal.moveTo(mid.getX()+.5,mid.getY(),mid.getZ()+.5,0,0);
                        EventHooks.finalizeMobSpawn(animal,l,l.getCurrentDifficultyAt(mid),MobSpawnType.NATURAL,null);
                        check(Breed.of(animal)==breed&&Breed.forSkin(animal)==breed,"giant coat identity");
                        if(Breed.isGrayGiant(animal))gray=animal;else if(Coat.current(animal).tier()==0)dark=animal;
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
        check(tested==28&&picked.size()==ids.length,"biomes "+tested);
        log("habitats="+tested+" breeds="+picked.size()+"; spawn tables, ground check and natural/chunk spawn events OK");
        player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(DoggyItems.TRAINING_TREAT.get(),16));
        for(Breed b:Breed.values()){
            Dog d=picked.get(b);
            check(Ability.of(d)!=null && Ability.of(d).breed==b,"wild ability "+b);
            // Pin unrelated passives so the original breed-only damage checks stay deterministic.
            switch (b) {
                case GOLDEN -> AbilityProbe.give(d,Ability.SECOND_WIND);
                case SHIBA -> AbilityProbe.give(d,Ability.GRIT);
                case BORZOI -> AbilityProbe.give(d,Ability.LONG_STRIDE);
                case DOBERMAN -> AbilityProbe.give(d,Ability.AMBUSH);
                default -> {}
            }
            int i=b.ordinal();
            Ability wild=Ability.of(d);
            if(b==Breed.WOLFDOG) WolfdogProbe.tame(l,player,d);
            else d.mobInteract(player,InteractionHand.MAIN_HAND);
            check(wild==Ability.of(d),"tame reroll");
            check(d.isTame()&&Breed.forSkin(d)==b,"tame "+b);
            d.setHealth(d.getMaxHealth());
            d.setPersistenceRequired();
            d.setNoAi(true);
            if(ids.length>=12){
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
            check(Ability.of(copy)==wild,"save/load ability "+b);
            if(b==Breed.GIANT_SCHNAUZER)check(Breed.isGrayGiant(copy),"gray persisted");
            check(copy.getMaxHealth()==d.getMaxHealth() && copy.getHealth()==d.getHealth(),"NBT HP "+b+" "+d.getHealth()+"/"+d.getMaxHealth()+" reloaded "+copy.getHealth()+"/"+copy.getMaxHealth());
            checkStats(copy,b,Coat.current(d).tier());
            log(b+" HP="+copy.getMaxHealth()+" atk="+copy.getAttributeValue(Attributes.ATTACK_DAMAGE)
                +" def="+copy.getArmorValue()+" speed="+copy.getAttributeValue(Attributes.MOVEMENT_SPEED));
        }
        Dog golden=picked.get(Breed.GOLDEN),tosa=picked.get(Breed.TOSA);
        // A real DTN wolf conversion must never grant a Trail Dogs coat, including by paper.
        var wolf=EntityType.WOLF.create(l);
        wolf.moveTo(mid.getX()+.5,mid.getY(),mid.getZ()+4.5,0,0);wolf.tame(player);
        check(l.addFreshEntity(wolf),"wolf");
        player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(DoggyItems.TRAINING_TREAT.get(),2));
        var pen=wolf.getBoundingBox().inflate(1.5);
        check(l.getEntitiesOfClass(Dog.class,pen).isEmpty(),"wolf pen already occupied");
        doggytalents.common.event.EventHandler.checkAndTrainWolf(player,wolf,0,0);
        var converted=l.getEntitiesOfClass(Dog.class,pen);
        check(converted.size()==1,"converted dog count "+converted.size());
        var normal=converted.getFirst();
        check(normal.isTame()&&Breed.of(normal)==null&&Breed.forSkin(normal)==null&&!RareBonus.active(normal),"trained wolf");
        var hash=normal.getSkinData().getHash();
        for(Breed b:Breed.values())for(int k=0;k<3;k++){
            normal.setDogSkinData(Coat.of(b,k).skin());
            check(normal.getSkinData().getHash().equals(hash),"wolf reskin");
        }
        player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.PAPER));player.setShiftKeyDown(true);
        NeoForge.EVENT_BUS.post(new PlayerInteractEvent.EntityInteract(player,InteractionHand.MAIN_HAND,normal));
        player.setShiftKeyDown(false);player.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        check(Breed.of(normal)==null,"paper");
        var mixed=type.create(l);NeoForge.EVENT_BUS.post(new BabyEntitySpawnEvent(normal,golden,mixed));
        check(Breed.of(mixed)==null&&Coat.current(mixed)==null,"mixed wolf");
        check(Ability.of(normal)==null && Ability.of(mixed)==null,"wolf got passive");
        check(!normal.saveWithoutId(new CompoundTag()).contains(Ability.KEY),"wolf data");
        normal.discard();
        log("real DTN wolf conversion, 42 skin blocks, paper and mixed pup OK");
        int[] counts=new int[3];int mutations=0;
        for(int n=0;n<100;n++){counts[Coat.wildTier(n)]++;if(Coat.inherit(0,n)==2)mutations++;}
        check(Arrays.equals(counts,new int[]{85,14,1})&&mutations==1,"tier weights");
        var oldTag=golden.saveWithoutId(new CompoundTag());
        oldTag.remove("traildogs:traits");oldTag.remove("traildogs:coat");oldTag.remove(Ability.KEY);
        Coat.of(Breed.GOLDEN,0).skin().save(oldTag);
        var older=type.create(l);older.load(oldTag);
        check(Breed.of(older)==Breed.GOLDEN&&Coat.current(older)==Coat.of(Breed.GOLDEN,0)&&((Breed.Carrier)older).traildogs$traits()==0,"legacy");
        check(older.getMaxHealth()==48,"legacy HP");
        check(Ability.of(older)!=null && Ability.of(older).breed==Breed.GOLDEN,"legacy ability");
        var child=(Dog)golden.getBreedOffspring(l,tosa);
        NeoForge.EVENT_BUS.post(new BabyEntitySpawnEvent(golden,tosa,child));
        check((Breed.of(child)==Breed.GOLDEN||Breed.of(child)==Breed.TOSA)&&Breed.forSkin(child)==Breed.of(child),"pup");
        log("legacy, pup, 85/14/1 and mutation OK");
        var record=DogRespawnStorage.get(l).putData(golden);
        Dog revived=record.respawn(l,player,mid.offset(10,0,-2));
        check(Breed.of(revived)==Breed.GOLDEN&&Coat.current(revived)==Coat.current(golden),"DTN revival");
        check(Ability.of(revived)==Ability.of(golden),"DTN revival ability");
        check(((Breed.Carrier)revived).traildogs$traits()==((Breed.Carrier)golden).traildogs$traits(),"revival traits");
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
        double baseSnow=snow.getAttributeValue(Attributes.MOVEMENT_SPEED);
        var floor=snow.blockPosition().below();
        int ticks0=snow.tickCount;
        snow.tickCount=1000-(snow.getId()%10);
        l.setBlockAndUpdate(floor,Blocks.SNOW_BLOCK.defaultBlockState());
        NeoForge.EVENT_BUS.post(new EntityTickEvent.Post(snow));
        check(Math.abs(snow.getAttributeValue(Attributes.MOVEMENT_SPEED)-baseSnow-.2*snow.getAttributeBaseValue(Attributes.MOVEMENT_SPEED)*(1+Nature.of(snow).speed*.01))<.001,"snow acceleration");
        l.setBlockAndUpdate(floor,Blocks.GRASS_BLOCK.defaultBlockState());
        NeoForge.EVENT_BUS.post(new EntityTickEvent.Post(snow));
        check(Math.abs(snow.getAttributeValue(Attributes.MOVEMENT_SPEED)-baseSnow)<.001,"snow speed reset");
        snow.tickCount=ticks0;
        ticks0=golden.tickCount;golden.tickCount=1200-(golden.getId()%120);
        golden.setHealth(golden.getMaxHealth()-2);
        NeoForge.EVENT_BUS.post(new EntityTickEvent.Post(golden));
        check(golden.getHealth()==golden.getMaxHealth()-1,"heal");
        golden.setHealth(golden.getMaxHealth());golden.tickCount=ticks0;
        var husky=picked.get(Breed.HUSKY);
        check(hit(husky,l.damageSources().freeze())==0,"husky frost");
        var speed=husky.getAttributeValue(Attributes.MOVEMENT_SPEED);
        int saved=husky.tickCount;
        husky.tickCount=1000-husky.getId()%10;
        var ice=husky.blockPosition().below();
        l.setBlockAndUpdate(ice,Blocks.BLUE_ICE.defaultBlockState());
        NeoForge.EVENT_BUS.post(new EntityTickEvent.Post(husky));
        check(Math.abs(husky.getAttributeValue(Attributes.MOVEMENT_SPEED)-speed-.30*husky.getAttributeBaseValue(Attributes.MOVEMENT_SPEED)*(1+Nature.of(husky).speed*.01))<.001,"ice boost");
        l.setBlockAndUpdate(ice,Blocks.GRASS_BLOCK.defaultBlockState());
        NeoForge.EVENT_BUS.post(new EntityTickEvent.Post(husky));
        check(Math.abs(husky.getAttributeValue(Attributes.MOVEMENT_SPEED)-speed)<.001,"ice reset");
        husky.tickCount=saved;
        check(hit(zombie,l.damageSources().mobAttack(picked.get(Breed.BORZOI)))==10,"borzoi finish");
        zombie.setHealth(zombie.getMaxHealth());
        check(hit(zombie,l.damageSources().mobAttack(picked.get(Breed.BORZOI)))==8,"borzoi initial");
        var arrow=l.damageSources().arrow(EntityType.ARROW.create(l),EntityType.SKELETON.create(l));
        float baseArrow=hit(golden,arrow),shibaArrow=hit(picked.get(Breed.SHIBA),arrow);
        log("arrow "+baseArrow+" -> "+shibaArrow+" tag="+arrow.is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE));
        double shibaIncoming=1+Nature.of(picked.get(Breed.SHIBA)).taken*.01;
        check(baseArrow>0 && Math.abs(shibaArrow-8*shibaIncoming*.6)<.001,"shiba projectile "+shibaArrow);
        check(Math.abs(hit(picked.get(Breed.SHIBA),l.damageSources().mobAttack(zombie))-8*shibaIncoming)<.001,"shiba melee");
        for(var breed:List.of(Breed.BEAGLE,Breed.BORDER_COLLIE)){
            var effect=breed==Breed.BEAGLE?net.minecraft.world.effect.MobEffects.GLOWING:net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN;
            var enemy=EntityType.ZOMBIE.create(l);
            var attack=l.damageSources().mobAttack(picked.get(breed));
            check(enemy.hurt(attack,2f)&&enemy.hasEffect(effect),"hit "+breed);
            check(enemy.getEffect(effect).getDuration()==(breed==Breed.BEAGLE?100:60),"duration "+breed);
            var cow=EntityType.COW.create(l);cow.hurt(attack,2f);check(!cow.hasEffect(effect),"passive "+breed);
        }
        log("DTN respawn and all breed traits OK");
        AbilityProbe.test(l,player,mid);
        NatureProbe.test(l,player,mid,normal,mixed);
        WolfdogProbe.test(l,player);
        black.tame(player);black.setNoAi(true);black.setAge(0);
        black.setGender(doggytalents.api.feature.DogGender.MALE);
        black.moveTo(mid.getX()-11,mid.getY(),mid.getZ()+.5,0,0);
        check(l.addFreshEntity(black),"black spawn");
        Dog gray=picked.get(Breed.GIANT_SCHNAUZER);
        check(Breed.isGrayGiant(gray),"gray");
        for(Breed b:Breed.values())for(int k=0;k<3;k++){
            var a=type.create(l);
            a.setAge(0);if(b!=Breed.GOLDEN&&b!=Breed.SAMOYED&&b!=Breed.HUSKY)a.tame(player);
            a.setNoAi(true);a.setGender(doggytalents.api.feature.DogGender.MALE);
            b.assign(a,k);
            if (b==Breed.HUSKY && k==2) AbilityProbe.give(a,Ability.BLIZZARD);
            a.setHealth(a.getMaxHealth());
            b.applyStats(a);b.applyStats(a);
            checkStats(a,b,k);
            Coat c=Coat.of(b,k);
            int v=((Breed.Carrier)a).traildogs$traits();
            check(v>0&&v<=1125&&Math.abs(Breed.sizeOffset(a))<=4,"traits");
            a.setDogSkinData(Coat.of(b,(k+1)%3).skin());
            a.setDogSkinData(null);a.setDogSkinData(doggytalents.common.entity.texture.DogSkinData.NULL);
            check(Coat.current(a)==c,"locked "+c);
            var tag=a.saveWithoutId(new CompoundTag());
            tag.putFloat("Health",7f);
            Coat.of(b,(k+1)%3).skin().save(tag);
            Dog same=type.create(l);same.load(tag);
            check(Coat.current(same)==c&&((Breed.Carrier)same).traildogs$traits()==v,"saved "+c);
            check(Ability.of(same)!=null && Ability.of(same)==Ability.of(a),"saved ability "+c);
            b.applyStats(same);checkStats(same,b,k);
            check(same.getHealth()==7f,"wounds retained");
            if(k==2&&b==Breed.GIANT_SCHNAUZER){
                var r=DogRespawnStorage.get(l).putData(same).respawn(l,player,mid.offset(10,0,-2));
                check(Coat.current(r)==c,"rare revival coat");
                checkStats(r,b,2);r.discard();log("rare revival without stacking OK");
            }
            var puppy=type.create(l);NeoForge.EVENT_BUS.post(new BabyEntitySpawnEvent(a,same,puppy));
            check(Ability.of(puppy)!=null && Ability.of(puppy).breed==b,"puppy ability "+c);
            check(Breed.of(puppy)==b&&(Coat.current(puppy)==c||Coat.current(puppy).tier()==2),"inherit "+c);
            checkStats(puppy,b,Coat.current(puppy).tier());
            a.moveTo(mid.getX()-8+b.ordinal()*1.5,mid.getY(),mid.getZ()+7.5+k*1.55,0,0);
            check(l.addFreshEntity(a),"model "+c);
            gallery[b.ordinal()][k]=a;
        }
        log("42 coats locked, saved and inherited OK");
        log("14 breeds, 42 coats: rare HP +6, ATK +1, armor +1, wounds and pups OK");
        String[] habitats={"snowy_plains","cherry_grove","sunflower_plains","birch_forest","old_growth_birch_forest","meadow","snowy_taiga","swamp","dark_forest","stony_peaks"};
        Breed[] wanted={Breed.SAMOYED,Breed.SHIBA,Breed.BORZOI,Breed.BEAGLE,Breed.BEAGLE,Breed.BORDER_COLLIE,Breed.HUSKY,Breed.DACHSHUND,Breed.WOLFDOG,Breed.WOLFDOG};
        for(int n=0;n<habitats.length;n++)encounter(l,habitats[n],wanted[n]);
        log("NaturalSpawner 10 habitats OK");
        ready=true;
    }
    private void encounter(ServerLevel l,String habitat,Breed wanted) {
        var base=mid.offset(32,0,0);
        var cp=new net.minecraft.world.level.ChunkPos(base);
        var sky=l.registryAccess().registryOrThrow(Registries.BIOME)
            .getHolderOrThrow(net.minecraft.resources.ResourceKey.create(Registries.BIOME,net.minecraft.resources.ResourceLocation.withDefaultNamespace(habitat)));
        check(Breed.forBiome(sky)==wanted,"biome mapping "+habitat);
        var sec=l.getChunkAt(base).getSection(l.getSectionIndex(base.getY()));
        var pal=(PalettedContainer<Holder<Biome>>)sec.getBiomes();
        var prev=new ArrayList<Holder<Biome>>();
        for(int k=0;k<64;k++)prev.add(pal.getAndSet(k&3,k>>4,(k>>2)&3,sky));
        try {
            for(int x=-8;x<8;x++)for(int z=-8;z<8;z++)
                l.setBlockAndUpdate(base.offset(x,-1,z),(wanted==Breed.SAMOYED||wanted==Breed.HUSKY?Blocks.SNOW_BLOCK:habitat.equals("stony_peaks")?Blocks.STONE:Blocks.GRASS_BLOCK).defaultBlockState());
            var rng=net.minecraft.util.RandomSource.create(170121L);
            int attempts=0;
            for(;attempts<400;attempts++){
                net.minecraft.world.level.NaturalSpawner.spawnMobsForChunkGeneration(l,sky,cp,rng);
                var list=l.getEntitiesOfClass(Dog.class,new net.minecraft.world.phys.AABB(base).inflate(9));
                for(Dog d:list)if(l.getBiome(d.blockPosition()).is(sky.key())){
                    check(!d.isTame() && Breed.of(d)==wanted && Breed.forSkin(d)==wanted,
                        "natural spawner identity "+Breed.of(d));
                    log("NaturalSpawner "+habitat+" -> "+wanted+" after "+(attempts+1)+" chunk rolls");
                    for(Dog wild:list)wild.discard();
                    return;
                }
            }
            throw new AssertionError("no natural encounter in "+habitat+", light="+l.getRawBrightness(base,0)+" sky="+l.canSeeSky(base));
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
            mc.options.hideGui=false;
            if(PORTRAITS){
                mc.getToasts().clear();
                if(frameIndex<30)mc.gui.getChat().clearMessages(false);
                // Pin the demo viewpoint even if the window receives a mouse delta.
                if(frameIndex>=12 && frameIndex==posed){
                    mc.player.setYRot(180);
                    if(frameIndex>=30 && frameIndex<=33)mc.player.setXRot(23);
                    if(frameIndex>=37 && frameIndex<=41)mc.player.setXRot(frameIndex==41?14:frameIndex%2==1?19:9);
                    if(frameIndex>=42)mc.player.setXRot(frameIndex==42?11:10);
                }
            }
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
                    if(ids.length>=12){
                        var model=skin.getCustomModel().getValue();
                        check(model.hasDefaultScale(),"no scale "+i);
                        checkModel(i,model.getDefaultScale());
                        check(d.getScale()==1f, "expected standard adult for measurement");
                        log("client "+Breed.values()[i]+" body/shadow scale="+model.getDefaultScale());
                    }
                    n++;
                }
                check(n==ids.length,"render count "+n);
                log(n+" synchronized client models OK");
                if(PORTRAITS){
                    check(n==14,"portrait roster");
                    log("demo player "+mc.player.getSkin().texture());
                    mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
                    mc.options.fov().set(32);
                    frameIndex=12;change=22;return;
                }
                snap(mc,"fourteen");
            }
            if(PORTRAITS){
                if(frameIndex<0||posed!=frameIndex||++settle<(frameIndex>=12&&frameIndex<30?19:27))return;
                if(frameIndex>=12){
                    int row=frameIndex-12;
                    if(frameIndex==43){
                        if(hunt.done){log("PASS");mc.stop();}
                        return;
                    }
                    if(frameIndex==42){
                        var dog=(Dog)mc.level.getEntity(hunt.id());
                        if(dog==null || !dog.isAggressive()){
                            check(settle<90,"wolfdog hostile sync");
                            return;
                        }
                        snap(mc,"feral");
                        frameIndex=43;change=53;settle=0;return;
                    }
                    if(frameIndex>=37){
                        if(!posesReady(mc,frameIndex)){
                            check(settle<110,"model pose or eyes "+frameIndex);
                            return;
                        }
                        if(frameIndex==37||frameIndex==38)galleryCheck(mc,frameIndex==37?Breed.DACHSHUND.ordinal():Breed.WOLFDOG.ordinal());
                        snap(mc,new String[]{"dachshund","wolfdog","dachshund-poses","wolfdog-poses","pair"}[frameIndex-37]);
                        if(frameIndex==41){
                            log("DACHSHUND and WOLFDOG stand, sit, rest, eyes and paired scale OK");
                            log("42 client models, traits, picker OK");
                            log("42 scales verified, including 36 scale ratios vs 1.4.0 OK");
                        }
                        frameIndex++;change=frameIndex+10;settle=0;return;
                    }
                    if(frameIndex>=34){
                        if(!huskyEyesReady(mc,frameIndex)){
                            check(settle<100,"husky blink pose "+frameIndex);
                            return;
                        }
                        snap(mc,new String[]{"husky-three","husky-close","husky-rest"}[frameIndex-34]);
                        if(frameIndex==36){
                            log("Husky 3 coats, open and resting eyelids, close-up OK");
                        }
                        frameIndex++;change=frameIndex+10;settle=0;return;
                    }
                    if(frameIndex>=30){
                        var focus=mc.crosshairPickEntity;
                        int wanted=gallery[Breed.HUSKY.ordinal()][Math.min(2,frameIndex-30)].getId();
                        if(focus==null || focus.getId()!=wanted || JadeProbe.lastId!=wanted){
                            check(settle<100,"Jade focus frame "+frameIndex);
                            return;
                        }
                        snap(mc,new String[]{"normal","uncommon","wild-rare","paper-rare"}[frameIndex-30]);
                        log("Jade "+frameIndex+" "+JadeProbe.title+" target="+mc.hitResult+" aim="+mc.player.getXRot());
                        check(focus instanceof Dog,"dog focus "+focus);
                        var d=(Dog)focus;
                        boolean rare=frameIndex>=32;
                        check(RareBonus.active(d)==rare,"rare focus "+d);
                        check(JadeProbe.lastId==d.getId(),"Jade focus "+JadeProbe.lastId+" "+d.getId());
                        String suffix="（レア）";
                        check(JadeProbe.title.endsWith(suffix)==rare && !JadeProbe.title.contains("★") &&
                            !JadeProbe.title.contains(suffix+suffix),"Jade title "+JadeProbe.title);
                        if(frameIndex==32) check(JadeProbe.ability.contains("隠れ特性  吹雪"),"Jade details "+JadeProbe.ability);
                        else check(JadeProbe.ability.isEmpty(),"unexpected details "+JadeProbe.ability);
                        if(frameIndex<=32){
                            snownee.jade.JadeClient.showDetails.setDown(frameIndex==31);
                            check(paperLines==0,"paper initial");frameIndex++;change=frameIndex+10;settle=0;return;
                        }
                        check(JadeProbe.title.contains("コハク"+suffix),"named suffix "+JadeProbe.title);
                        check(paperLines==1,"paper bonus lines "+paperLines);
                        check(passiveLines==1,"paper passive "+passiveLines);
                        Nature mood=Nature.fromId(d.getUUID());
                        check(natureLine.equals("性格  "+mood.label+"  "+mood.stats) &&
                            behaviorLine.equals("行動  "+mood.behavior),"personality paper "+natureLine+" "+behaviorLine);
                        check(breedWidth>0 && breedWidth<=mc.gui.getChat().getWidth(),"breed line wraps "+breedWidth);
                        log("Personality, behavior and breed line fit in the client chat OK");
                        log("Ability sync, Jade details and paper description OK");
                        log("Jade ordinary, uncommon, wild rare and named rare OK");
                        log("rare client sync, wild focus, paper and custom name OK");
                        mc.options.fov().set(30);frameIndex=34;change=44;settle=0;return;
                    }
                    if(frameIndex>=24){
                        snap(mc,frameIndex==24?"new-five":"side-"+(frameIndex-18));
                        if(frameIndex==24)mc.options.fov().set(36);
                        if(frameIndex==29)mc.options.fov().set(54);
                        frameIndex++;change=frameIndex+10;settle=0;return;
                    }
                    galleryCheck(mc,row);
                    snap(mc,"coats-"+row);
                    if(row==11){log("36 client models, traits, picker OK");log("36 scale ratios vs 1.4.0 OK");mc.options.fov().set(41);}
                    frameIndex++;change=frameIndex+10;settle=0;return;
                }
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
            if(ids.length>=12){
                if(ticks==205){mc.options.fov().set(45);change=5;}
                if(ticks==242)snap(mc,"block");
                if(ticks==247){mc.options.fov().set(41);change=6;}
                if(ticks==286)snap(mc,"pair");
            }
            if(ticks>=(ids.length>=12?303:216)){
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
