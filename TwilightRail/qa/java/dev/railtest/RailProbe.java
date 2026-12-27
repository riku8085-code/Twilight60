package dev.railtest;

import java.nio.file.*;
import java.util.*;
import com.simibubi.create.Create;
import com.simibubi.create.content.trains.entity.*;
import com.simibubi.create.content.trains.graph.*;
import com.simibubi.create.content.trains.station.StationBlockEntity;
import com.simibubi.create.content.trains.schedule.*;
import com.simibubi.create.content.trains.schedule.destination.DestinationInstruction;
import com.simibubi.create.content.contraptions.actors.trainControls.ControlsHandler;
import com.simibubi.create.content.trains.track.*;
import com.simibubi.create.content.contraptions.actors.trainControls.ControlsBlock;
import com.simibubi.create.content.contraptions.glue.SuperGlueEntity;
import dev.twilightrail.*;
import net.minecraft.nbt.*;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.GameType;
import net.minecraft.client.Screenshot;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.InteractionHand;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import java.util.ArrayList;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.minecraft.world.level.GameRules;
@Mod("railprobe")
public final class RailProbe {
    static final String mode=System.getProperty("trial.mode","");
    static final String key=System.getProperty("trial.ticket","");
    static final boolean reload=mode.equals("load");
    static final Path record=Path.of("first.ok");
    volatile boolean started,done,models;
    int tick,wait,finish;
    boolean backup;
    BlockPos origin;
    int frames; volatile int snap;
    public RailProbe(){
        if(!Boolean.getBoolean("twilight.qa") || !(reload||mode.equals("test")))return;
        NeoForge.EVENT_BUS.addListener(RenderFrameEvent.Post.class,this::sample);
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class,this::client);
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class,this::server);
    }
    static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
    static void log(String msg){System.out.println("RAIL_QA "+msg);}
    void fail(Throwable e){System.out.println("RAIL_QA FAIL "+mode+" "+e);e.printStackTrace();done=true;}
    static Block block(String id){
        var b=BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id));
        check(b!=Blocks.AIR,id);return b;
    }
    void client(ClientTickEvent.Post event){
        var mc=Minecraft.getInstance();
        if(!mc.isDemo())return;
        if(done){mc.stop();return;}
        try{
            if(!started && mc.screen instanceof TitleScreen title && mc.getOverlay()==null){
                Path d=mc.gameDirectory.toPath().toRealPath();
                check(d.equals(Path.of("").toRealPath())&&d.getParent().endsWith("TwilightRail/.build"),"demo only");
                check(key.length()==32&&Files.readString(d.resolve("demo-probe-only.flag")).equals(key),"demo ticket");
                Path save=d.resolve("saves/Demo_World");
                if(Files.exists(save,LinkOption.NOFOLLOW_LINKS)){
                    check(save.toRealPath().equals(save),"linked demo");
                    if(!reload)try(var files=Files.list(save)){
                        check(files.allMatch(p->p.getFileName().toString().equals("session.lock")),"fresh demo required");
                    }
                }
                if(reload)check(Files.readString(record).startsWith(key+" ")&&Files.isRegularFile(save.resolve("level.dat")),"wrong demo");
                started=true;log("start "+mode);
                if(reload)mc.createWorldOpenFlows().openWorld("Demo_World",()->fail(new IllegalStateException("reload cancelled")));
                else mc.createWorldOpenFlows().createFreshLevel("Demo_World",MinecraftServer.DEMO_SETTINGS,WorldOptions.DEMO_OPTIONS,WorldPresets::createNormalWorldDimensions,title);
                return;
            }
            if(mc.screen instanceof DemoIntroScreen)mc.setScreen(null);
            if(started&&reload&&!backup&&mc.screen instanceof BackupConfirmScreen screen){
                for(var child:screen.children())if(child instanceof net.minecraft.client.gui.components.Button b &&
                    b.active&&b.visible&&b.getMessage().getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents m &&
                    m.getKey().equals("selectWorld.backupJoinConfirmButton")){backup=true;b.onPress();break;}
            }

            if(mc.level!=null && mc.player!=null && mc.getOverlay()==null){
                if(!models){
                    for(String id : new String[]{"steam","diesel","electric"}){
                        var item=BuiltInRegistries.ITEM.get(ResourceLocation.parse("twilightrail:"+id));
                        check(item!=Items.AIR && mc.getItemRenderer().getModel(new ItemStack(item),mc.level,mc.player,0)!=mc.getModelManager().getMissingModel(),"model "+id);
                    }
                    log("models OK");models=true;
                }
                if(!reload && tick>175 && tick<252)mc.options.hideGui=true;
                if(!reload && tick>=252)mc.options.hideGui=false;
                if(showDial && mc.player.getVehicle() instanceof CarriageContraptionEntity c && controls!=null){
                    if(ControlsHandler.getContraption()!=c)ControlsHandler.startControlling(c,controls);
                }else if(ControlsHandler.getContraption()!=null)ControlsHandler.stopControlling();
                if(snap>0){
                    Screenshot.grab(mc.gameDirectory,"train-"+snap+".png",mc.getMainRenderTarget(),msg->{});
                    snap=0;
                }
                if(tick>170 && !reload && !synced && Create.RAILWAYS.sided(mc.level).trains.size()>=3){
                    var grades=Create.RAILWAYS.sided(mc.level).trains.values().stream().map(Drive::kph).sorted().toList();
                    if( grades.equals(List.of(80,120,160)) ){synced=true;log("client grades "+grades);}
                }
            }
            if(++wait%500==0)log("screen="+mc.screen+" tick="+tick);
            check(wait<6000,"client timeout "+mc.screen);
        }catch(Throwable e){fail(e);}
    }

    volatile boolean moving, synced, showDial;
    long start;
    int samples;
    void sample(RenderFrameEvent.Post e) {
        if(!moving) {start=0;return;}
        if(start==0) {start=System.nanoTime();samples=0;}
        samples++;
        if(System.nanoTime()-start>4_000_000_000L){
            log("ride fps="+(samples*1e9/(System.nanoTime()-start)));
            start=0;
        }
    }
    ServerLevel l;
    ServerPlayer p;
    final StationBlockEntity[] station=new StationBlockEntity[3], terminal=new StationBlockEntity[3];
    final double[] autoTop=new double[3];
    final boolean[] arrived=new boolean[3];
    final Train[] trains=new Train[3];
    final String[] ids={"steam","diesel","electric"};
    BlockPos rail(int row,int x){return new BlockPos(x,156,3+row*5);}
    void craft(String output,String... pattern){
        List<ItemStack> stacks=new ArrayList<>();
        for(String row:pattern)for(String key:row.split(",")){
            if(key.equals("_")){stacks.add(ItemStack.EMPTY);continue;}
            var it=BuiltInRegistries.ITEM.get(ResourceLocation.parse(key));
            check(it!=Items.AIR,"item "+key);
            stacks.add(new ItemStack(it));
        }
        var grid=CraftingInput.of(stacks.size()/pattern.length,pattern.length,stacks);
        var found=l.getRecipeManager().getRecipeFor(RecipeType.CRAFTING,grid,l).orElseThrow(()->new AssertionError("no recipe "+output));
        var result=found.value().assemble(grid,l.registryAccess());
        check(result.is(BuiltInRegistries.ITEM.get(ResourceLocation.parse(output))),"craft "+output+" => "+result);
        log("crafted "+result+" via "+found.id());
    }
    void recipes(){
        for (String metal : List.of("tin","silver","aluminium","uranium")) {
            boolean supported=metal.equals("tin") || metal.equals("silver");
            for (String type : List.of("smelting","blasting")) {
                var id=ResourceLocation.parse("create:"+type+"/ingot_"+metal+"_compat_ic2");
                var entry=l.getRecipeManager().byKey(id);
                check(entry.isPresent()==supported,"compat "+id);
                if(supported) {
                    var result=entry.get().value().getResultItem(l.registryAccess());
                    var item=BuiltInRegistries.ITEM.get(ResourceLocation.parse("ic2:"+metal+"_ingot"));
                    check(!result.isEmpty() && result.is(item) && result.getCount()==1,"ingot "+id);
                }
            }
            var wash=ResourceLocation.parse("create:splashing/ic2/crushed_raw_"+(metal.equals("aluminium") ? "aluminum" : metal));
            check(l.getRecipeManager().byKey(wash).isEmpty(),"missing nugget "+wash);
        }
        log("PASS IC2 compat recipes");
        craft("create:track","iron_ingot,oak_planks,iron_ingot","iron_ingot,stone_slab,iron_ingot","iron_ingot,oak_planks,iron_ingot");
        craft("create:railway_casing","oak_planks,iron_ingot,oak_planks","copper_ingot,obsidian,copper_ingot","oak_planks,iron_ingot,oak_planks");
        craft("create:controls","_,lever,_","redstone,create:railway_casing,redstone","_,gold_ingot,_");
        craft("create:track_station","compass,create:railway_casing");
        craft("create:super_glue","slime_ball,iron_ingot","iron_nugget,slime_ball");
        craft("create:wrench","gold_ingot,gold_ingot,_","gold_ingot,stick,_","_,_,iron_ingot");
        craft("create:track_signal","_,redstone_torch,_","glass,create:railway_casing,glass","_,redstone,_");
        craft("create:track_observer","_,observer,_","redstone,create:railway_casing,redstone");
        craft("create:schedule","_,paper,_","paper,ink_sac,paper","_,redstone,_");
        craft("create:steam_whistle","gold_ingot","copper_block","iron_ingot");
        craft("create:brown_seat","brown_wool,oak_slab");
        craft("twilightrail:steam","iron_ingot,copper_block,iron_ingot","piston,blast_furnace,piston","iron_ingot,create:railway_casing,iron_ingot");
        craft("twilightrail:diesel","iron_ingot,buildcraftenergy:engine_iron,iron_ingot","piston,twilightrail:steam,piston","iron_ingot,redstone_block,iron_ingot");
        craft("twilightrail:electric","gold_ingot,ic2:advanced_circuit,gold_ingot","ic2:electric_motor,twilightrail:diesel,ic2:electric_motor","gold_ingot,redstone_block,gold_ingot");
    }
    void buildTrack(int x){
        var track=block("create:track").defaultBlockState().setValue(TrackBlock.SHAPE, TrackShape.XO);
        for(int r=0;r<3;r++) {
            var at=rail(r,x);
            l.setBlock(at.below(),Blocks.STONE_BRICKS.defaultBlockState(),2);
            l.setBlock(at,track,3);
        }
    }
    void makeStation(int r,boolean arrival){
        var target=rail(r,arrival?1160:0);
        var at=target.south(2);
        l.setBlockAndUpdate(at.below(),Blocks.STONE_BRICKS.defaultBlockState());
        l.setBlockAndUpdate(at,block("create:track_station").defaultBlockState());
        var be=(StationBlockEntity)l.getBlockEntity(at);
        CompoundTag n=new CompoundTag();
        n.put("TargetTrack",NbtUtils.writeBlockPos(target.subtract(at)));
        n.putBoolean("TargetDirection",false);n.putBoolean("Ortho",true);
        be.edgePoint.read(n,l.registryAccess(),false);
        be.notifyUpdate();(arrival?terminal:station)[r]=be;
        check(be.getAssemblyDirection()==Direction.WEST,"direction "+be.getAssemblyDirection());
    }
    void makeBody(int r){
        check(terminal[r].getStation()!=null,"arrival station "+r);
        terminal[r].updateName("Destination"+r);
        station[r].updateName("Depot"+r);
        var b=station[r];
        check(b.getStation()!=null,"station "+r);
        check(b.enterAssemblyMode(p),"enter "+r);
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(block("create:railway_casing")));
        for(int x:new int[]{-1,-5}){
            var target=rail(r,x);var s=l.getBlockState(target);
            check(b.trackClicked(p,InteractionHand.MAIN_HAND,(ITrackBlock)s.getBlock(),s,target),"bogey "+r+" "+x);
            check(!l.isEmptyBlock(target.above()),"bogey missing");
        }
        var color=new Block[]{Blocks.BLACK_CONCRETE,Blocks.GREEN_TERRACOTTA,Blocks.CYAN_TERRACOTTA}[r];
        for(int x=-6;x<=0;x++) for(int z=-1;z<=1;z++){
            var floor=rail(r,x).above(2).south(z);
            l.setBlockAndUpdate(floor,(x==0||x==-6?Blocks.RED_TERRACOTTA:color).defaultBlockState());
        }
        l.setBlockAndUpdate(rail(r,-3).above(3),block("create:controls").defaultBlockState().setValue(ControlsBlock.FACING,Direction.WEST));
        l.setBlockAndUpdate(rail(r,-4).above(3),block("create:brown_seat").defaultBlockState());
        l.setBlockAndUpdate(rail(r,0).above(3),block("twilightrail:"+ids[r]).defaultBlockState());
        for(int x=-2;x<=-1;x++){
            l.setBlockAndUpdate(rail(r,x).above(3),color.defaultBlockState());
            for(int z:new int[]{-1,1}){
                l.setBlockAndUpdate(rail(r,x).south(z).above(3),(r==0?Blocks.CUT_COPPER_SLAB:r==1?Blocks.SMOOTH_SANDSTONE_SLAB:Blocks.SMOOTH_QUARTZ_SLAB).defaultBlockState());
            }
        }
        if(r==0){
            l.setBlockAndUpdate(rail(r,-1).above(4),Blocks.POLISHED_BLACKSTONE_WALL.defaultBlockState());
            l.setBlockAndUpdate(rail(r,-1).above(5),Blocks.POLISHED_BLACKSTONE_BRICK_SLAB.defaultBlockState());
        }
        for(int z:new int[]{-1,1}){
            l.setBlockAndUpdate(rail(r,-5).above(3).south(z),color.defaultBlockState());
            l.setBlockAndUpdate(rail(r,-5).above(4).south(z),Blocks.GLASS.defaultBlockState());
            l.setBlockAndUpdate(rail(r,0).above(3).south(z),Blocks.LANTERN.defaultBlockState());
            l.setBlockAndUpdate(rail(r,-3).above(3).south(z),color.defaultBlockState());
            l.setBlockAndUpdate(rail(r,-3).above(4).south(z),Blocks.GLASS.defaultBlockState());
        }
        for(int x=-6;x<=-3;x++)for(int z=-1;z<=1;z++)
            l.setBlockAndUpdate(rail(r,x).above(5).south(z),Blocks.POLISHED_DEEPSLATE_SLAB.defaultBlockState());
        var glue=new SuperGlueEntity(l,new AABB(rail(r,-6).north().above()).minmax(new AABB(rail(r,0).south().above(5))));
        l.addFreshEntity(glue);
    }
    void assemble(int i) throws Exception {
        var b=station[i];
        var map=Create.RAILWAYS.trains;
        var existing=Set.copyOf(map.keySet());
        b.assemble(p.getUUID());
        if(map.size()!=existing.size()+1){
            var field=StationBlockEntity.class.getDeclaredField("lastException");field.setAccessible(true);
            var t=(Throwable)field.get(b);if(t!=null)t.printStackTrace();
            throw new AssertionError("assembly "+i+" "+t+" "+b.getAssemblyDirection());
        }
        var train=trains[i]=map.values().stream().filter(t->!existing.contains(t.id)).findFirst().get();
        check(Drive.grade(train)==i+1,"grade "+Drive.grade(train));
        check(b.exitAssemblyMode(),"exit "+i);
        int safe=Drive.kph(train);
        check(Math.abs(train.maxSpeed()*72-safe)<0.001 && train.maxTurnSpeed()<=train.maxSpeed()/2+0.0001,"speed limits");
        float startAccel=train.acceleration();
        train.fuelTicks=100;
        check(Math.abs(train.maxSpeed()*72-safe)<0.001 && train.acceleration()>startAccel,"fuel changes limit");
        train.fuelTicks=0;
        var palette=new DimensionPalette();
        var saved=train.write(palette,l.registryAccess());
        var read=Train.read(saved,l.registryAccess(),Create.RAILWAYS.trackNetworks,palette);
        check(read!=null&&Drive.kph(read)==safe,"saving "+safe);
        log("station assembly, grade, fuel, NBT, turn speed OK "+ids[i]+" "+safe);
    }
    int driver,driveTicks,atMax;
    double firstX;
    CarriageContraptionEntity riding;
    volatile BlockPos controls;
    void autopilot(int index){
        var train=trains[index];
        var villager=net.minecraft.world.entity.EntityType.VILLAGER.create(l);
        villager.setNoAi(true);
        villager.moveTo(riding.getX(),riding.getY()+2,riding.getZ(),0,0);
        l.addFreshEntity(villager);
        riding.addSittingPassenger(villager,0);
        check(villager.getVehicle()==riding,"mob driver");
        var destination=new DestinationInstruction();
        destination.getData().putString("Text","Destination"+index);
        var sched=new Schedule();
        sched.cyclic=false;
        var entry=new ScheduleEntry();
        entry.instruction=destination;
        entry.conditions.add(new ArrayList<>());
        sched.entries.add(entry);
        train.runtime.setSchedule(sched,false);
        log("Schedule "+index+" destination="+destination.getFilter()+" front="+riding.checkConductors().getFirst());
    }
    void drive(){
        var train=trains[driver];
        if(driveTicks==0){
            var c=train.carriages.get(0);
            riding=c.anyAvailableEntity();
            check(riding!=null,"no entity "+driver);
            controls=riding.getContraption().getBlocks().entrySet().stream().filter(e->e.getValue().state().getBlock() instanceof ControlsBlock).findFirst().orElseThrow().getKey();
            p.teleportTo(l,riding.getX(),riding.getY()+2,riding.getZ(),-90,4);
            riding.addSittingPassenger(p,0);
            check(riding.startControlling(controls,p),"cannot start");
            log("riding "+ids[driver]+" "+controls+" "+riding.position()+" passenger="+p.isPassenger());
            driveTicks++;return;
        }
        driveTicks++;
        check(driveTicks<530,"no full speed "+train.speed+" pos "+riding.position()+" derailed="+train.derailed);
        if(driveTicks<10)return;
        check(riding.control(controls,List.of(0),p),"controller "+driver+" tick="+driveTicks+" p="+p.position()+" train="+riding.position());
        double kph=Math.abs(train.speed)*72;
        if(driveTicks%80==0)log("driver "+driver+" km/h "+kph+" x="+riding.getX());
        int desired=80+40*driver;
        check(Math.abs(train.targetSpeed*72-desired)<.01 && kph<=desired+.01,"speed mismatch "+train.targetSpeed*72+" "+kph);
        moving=driver==2&&driveTicks>55;
        if(kph>=desired-.01){
            if(atMax==0)firstX=riding.getX();
            atMax++;
            if(atMax==46){
                double measured=Math.abs((riding.getX()-firstX)*72/(atMax-1));
                log("ACTUAL "+ids[driver]+" "+measured+" km/h at "+(atMax-1)+" ticks. passenger="+(p.getVehicle()==riding));
                check(Math.abs(measured-desired)<.1&&p.getVehicle()==riding,"speed or rider");
                showDial=true;
            }
            if(atMax==66)snap=driver+2;
            if(atMax>=80){
                showDial=false;
                moving=false;
                p.stopRiding();
                autopilot(driver);
                driver++;driveTicks=0;atMax=0;
            }
        }
    }
    void server(ServerTickEvent.Post e){
        if(!started||done||e.getServer().getPlayerList().getPlayerCount()==0)return;
        try{
            l=e.getServer().overworld();
            p=e.getServer().getPlayerList().getPlayers().get(0);
            tick++;
            if(reload){
                if(tick==70){
                    var saved=Create.RAILWAYS.trains.values().stream().map(Drive::kph).sorted().toList();
                    check(saved.equals(List.of(80,120,160)),"reload "+saved);
                    log("PASS restart "+saved);
                    done=true;
                }
                return;
            }
            if(tick==1){
                p.setGameMode(GameType.CREATIVE);p.getAbilities().flying=true;p.onUpdateAbilities();p.setNoGravity(true);
                p.teleportTo(l,10,163,0,57,15);
                l.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false,e.getServer());l.setDayTime(3000);
                recipes();
                for(int x=-2;x<=75;x++)l.setChunkForced(x,0,true);
            }
            if(tick>=30&&tick<107)for(int x=(tick-32)*16;x<(tick-31)*16;x++)buildTrack(x);
            if(tick==115)for(int i=0;i<3;i++){makeStation(i,false);makeStation(i,true);}
            if(tick==146)for(int i=0;i<3;i++)makeBody(i);
            if(tick==163)for(int i=0;i<3;i++)assemble(i);
            if(tick==181){
                p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
                l.setBlockAndUpdate(new BlockPos(10,161,0),Blocks.GLASS.defaultBlockState());
                p.teleportTo(l,10.5,162,0.5,58,17);
            }
            if(tick==238)snap=1;
            if(tick>=260&&driver<3)drive();
            for(int i=0;i<driver;i++)if(!arrived[i]){
                Train t=trains[i];
                if(t.navigation.destination!=null && t.runtime.ticksInTransit>20){
                    autoTop[i]=Math.max(autoTop[i], Math.abs(t.speed)*72);
                    check(autoTop[i]<Drive.kph(t)+.05,"speed overshoot "+i);
                }
                if(tick%200==0)log("autodrive "+i+" remaining="+t.navigation.distanceToDestination+" driver "+t.hasForwardConductor()+" station "+t.getCurrentStation()+" moving "+t.speed);
                if(t.getCurrentStation()==terminal[i].getStation()){
                    log("arrived "+i+" auto peak "+autoTop[i]+" stopped "+t.speed);
                    check(Math.abs(autoTop[i]-(80+40*i))<.5&&Math.abs(t.speed)<.01,"auto peak and stop");
                    arrived[i]=true;
                }
            }
            check(tick<2300,"arrival timeout");
            if(driver==3&&arrived[0]&&arrived[1]&&arrived[2]&&++finish>14){
                check(models&&synced,"client models / grades "+models+" / "+synced);
                Files.writeString(record,key+" 3");
                log("PASS three station assemblies, speed and passenger checks");done=true;
            }
        }catch(Throwable t){fail(t);}
    }
}
