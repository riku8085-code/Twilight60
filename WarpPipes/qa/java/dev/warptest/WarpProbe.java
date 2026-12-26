package dev.warptest;

import java.nio.file.*;
import java.util.List;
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
import dev.warppipes.*;
import buildcraft.api.v2.*;
import buildcraft.api.v2.pipe.*;
import buildcraft.api.v2.energy.*;
import buildcraft.energy.tile.TileEngineStone_BC8;
import buildcraft.transport.tile.TilePipeHolder;
import buildcraft.builders.tile.TileQuarry;
import net.minecraft.core.Direction;
import net.minecraft.world.*;
import net.minecraft.client.Screenshot;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.common.world.chunk.ForcedChunkManager;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ForcedChunksSavedData;
import net.minecraft.nbt.CompoundTag;
@Mod("warpprobe")
public final class WarpProbe {
    static final String mode=System.getProperty("trial.mode","");
    static final String key=System.getProperty("trial.ticket","");
    static final boolean reload=mode.equals("load");
    static final Path record=Path.of("first.ok");
    volatile boolean started,done,models;
    int tick,wait,finish;
    boolean backup;
    BlockPos origin;
    int frames; volatile int snap;
    public WarpProbe(){
        if(!Boolean.getBoolean("twilight.qa") || !(reload||mode.equals("test")))return;
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class,this::client);
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class,this::server);
    }
    static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
    static void log(String msg){System.out.println("WARP_QA "+msg);}
    void fail(Throwable e){System.out.println("WARP_QA FAIL "+mode+" "+e);e.printStackTrace();done=true;}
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
                check(d.equals(Path.of("").toRealPath())&&d.getParent().endsWith("WarpPipes/.build"),"demo only");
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
            if(started&&mc.player!=null&&mc.level!=null&&!models&&mc.getOverlay()==null){
                for(String id:List.of("warppipes:item_warp_pipe","warppipes:mj_warp_pipe")){
                    var item=BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
                    check(item!=Items.AIR&&mc.getItemRenderer().getModel(new ItemStack(item),mc.level,mc.player,0)!=mc.getModelManager().getMissingModel(),"model "+id);
                }
                models=true;log("client models OK");
            }
            if(!reload&&mc.player!=null&&mc.player.containerMenu instanceof WarpMenu screen&&snap==1){
                if(++frames==12)Screenshot.grab(mc.gameDirectory,"control.png",mc.getMainRenderTarget(),msg->{});
                if(frames==16){mc.gameMode.handleInventoryButtonClick(screen.containerId,20005);}
                if(frames>18&&screen.value(0)==20005){snap=2;}
            }
            if(++wait%500==0)log("screen="+mc.screen+" tick="+tick);
            check(wait<3600,"client timeout "+mc.screen);
        }catch(Throwable e){fail(e);}
    }
static final long MJ=MjAmount.MICRO_MJ_PER_MJ;
    BlockPos a(int x,int z){return origin.offset(x,0,z);}
    ServerLevel l;
    ServerPlayer p;
    Port at(int x,int z){return (Port)l.getBlockEntity(a(x,z));}
    Port make(int x,int z,boolean power,int setting){
        var b=(power?WarpPipes.POWER:WarpPipes.ITEM).get();
        check(l.setBlockAndUpdate(a(x,z),b.defaultBlockState()),"place");
        var t=at(x,z);
        check(t.configure(setting),"setting "+setting);return t;
    }
    void pipe(int x,int z,String name){
        var item=(BlockItem)BuiltInRegistries.ITEM.get(ResourceLocation.parse("buildcrafttransport:"+name));
        var pos=a(x,z);
        l.setBlockAndUpdate(pos,item.getBlock().defaultBlockState());
        var tile=(TilePipeHolder)l.getBlockEntity(pos);
        tile.onPlacedBy(p,new ItemStack(item));
        l.updateNeighborsAt(pos,item.getBlock());
    }
    void barrel(int x,int z,boolean fill){
        l.setBlockAndUpdate(a(x,z),Blocks.BARREL.defaultBlockState());
        if(fill)fill(x,z,true);
    }
    Container box(int x,int z){return (Container)l.getBlockEntity(a(x,z));}
    void fill(int x,int z,boolean full){
        Container c=box(x,z);
        for(int i=0;i<c.getContainerSize();i++)c.setItem(i,full?new ItemStack(Items.STONE,64):ItemStack.EMPTY);
    }
    int count(int x,int z,Item item){return box(x,z).countItem(item);}
    int put(int x,int z,int amount,boolean simulate){
        var h=l.getCapability(Capabilities.ItemHandler.BLOCK,a(x,z),Direction.WEST);
        return ItemHandlerHelper.insertItemStacked(h,new ItemStack(Items.EMERALD,amount),simulate).getCount();
    }
    long charge(int x,int z,long amount,OperationMode mode){
        MjPort port=BuildCraftApi.service(BuildCraftServices.ENERGY).port(l,a(x,z),Direction.WEST).orElseThrow();
        return port.insert(MjAmount.ofMj(amount),mode).transferred().microMj();
    }
    long power(int x,int z){return at(x,z).stored().microMj();}
    long quarry(int x,int z){return ((TileQuarry)l.getBlockEntity(a(x,z))).getBattery().getStored();}
    @SuppressWarnings("unchecked")
    void engine(int x,int z){
        var typeBlock=block("buildcraftcore:engine");
        net.minecraft.world.level.block.state.properties.Property type=typeBlock.getStateDefinition().getProperty("type");
        var value=(Comparable)type.getValue("stone").orElseThrow();
        l.setBlockAndUpdate(a(x,z),typeBlock.defaultBlockState().setValue(type,value));
        light(x,z);
    }
    void light(int x,int z){
        TileEngineStone_BC8 motor=(TileEngineStone_BC8)l.getBlockEntity(a(x,z));
        motor.preferDirectionOnPlacement(Direction.EAST);
        motor.invFuel.insertItem(0,new ItemStack(Items.COAL,2),false);
        l.setBlockAndUpdate(a(x,z-1),Blocks.REDSTONE_BLOCK.defaultBlockState());
    }
    void setup(){
        var here=p.blockPosition();
        origin=new BlockPos((here.getX()&~15)+3,Math.min(274,here.getY()+55),(here.getZ()&~15)+3);
        p.setInvulnerable(true);
        for(int x=-2;x<12;x++)for(int z=-2;z<12;z++)
            l.setBlockAndUpdate(a(x,z).below(),Blocks.STONE_BRICKS.defaultBlockState());
        p.teleportTo(l,origin.getX()+3.5,origin.getY(),origin.getZ()+4.5,180,20);
        for(String name:List.of("item_warp_pipe","mj_warp_pipe")){
            var r=l.getRecipeManager().byKey(ResourceLocation.parse("warppipes:"+name)).orElseThrow().value();
            var out=r.getResultItem(l.registryAccess());
            check(out.getCount()==2 && out.is(block("warppipes:"+name).asItem()),"recipe "+name);
        }
        log("both recipes and paired output OK");
        var s=make(1,0,false,9999);
        check(!s.configure(-1)&&!s.configure(20000)&&!s.configure(30002),"invalid ids");
        make(5,0,false,19999);barrel(6,0,true);
        make(8,0,false,19998);barrel(9,0,false);
        check(put(1,0,30,true)==0&&put(5,0,30,false)==30,"insert side");
        check(put(1,0,30,false)==0,"full test");
        make(1,2,true,5);
        check(charge(1,2,12000,OperationMode.SIMULATE)==10000*MJ&&power(1,2)==0,"simulate");
        check(charge(1,2,12000,OperationMode.EXECUTE)==10000*MJ&&charge(1,2,100,OperationMode.EXECUTE)==0,"storage");
        make(1,6,false,7);make(5,6,false,10007);barrel(6,6,false);barrel(-1,6,false);pipe(0,6,"gold_item");
        make(1,8,true,8);engine(0,8);
        make(3,10,true,9);pipe(2,10,"gold_power");pipe(1,10,"wood_power");engine(0,10);
        make(23,25,true,10012);startQuarry(24,25);
        make(46,25,true,10013);startQuarry(49,25);
        pipe(48,25,"gold_power");pipe(47,25,"wood_power");
        make(10,4,true,12);make(10,6,true,13);
        make(6,3,false,24);make(7,4,false,10024);pipe(8,4,"wood_item");barrel(9,4,false);
        check(put(6,3,18,false)==0,"pull queue test");
        make(34,16,false,30);make(38,16,false,10030);barrel(39,16,true);
        box(39,16).setItem(3,new ItemStack(Items.EMERALD,61));
        check(put(34,16,23,false)==0,"partial test");
        if(ModList.get().isLoaded("skybuilder")){
            make(35,20,true,20021);make(38,20,true,10021);make(40,20,true,10021);
            for(int i:new int[]{38,40})l.setBlockAndUpdate(a(i,21),block("skybuilder:builder_chest").defaultBlockState());
            check(charge(35,20,181,OperationMode.EXECUTE)==181*MJ,"charge only");
        }
        var nether=l.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        if(nether!=null){
            var pos=new BlockPos(15,90,15);
            nether.setBlockAndUpdate(pos,WarpPipes.ITEM.get().defaultBlockState());
            ((Port)nether.getBlockEntity(pos)).configure(10031);
            nether.setBlockAndUpdate(pos.east(),Blocks.BARREL.defaultBlockState());
            make(32,16,false,31);check(put(32,16,12,false)==0,"other dimension test");
        }
        log("storage cap and simulation OK");
    }
    void startQuarry(int x,int z){
        var b=block("buildcraftbuilders:quarry");
        l.setBlockAndUpdate(a(x,z),b.defaultBlockState());
        var q=(TileQuarry)l.getBlockEntity(a(x,z));
        q.onPlacedBy(p,new ItemStack(b));
        log("quarry "+x+" has work="+q.hasWork()+" port="+BuildCraftApi.service(BuildCraftServices.ENERGY).port(l,a(x,z),Direction.WEST));
    }
    void menus(){
        var pos=a(1,2);
        var interaction=l.getBlockState(pos).useWithoutItem(l,p,new BlockHitResult(Vec3.atCenterOf(pos),Direction.SOUTH,pos,false));
        check(p.containerMenu instanceof WarpMenu,"menu "+interaction);
        snap=1;
    }
    void inject(){
        var pipes=BuildCraftApi.service(BuildCraftServices.PIPES);
        for(var pos:List.of(a(0,6),a(1,10),a(2,10),a(47,25),a(48,25))){
            var v=pipes.pipe(l,pos).orElseThrow();
            log("pipe="+v.typeId()+" sides="+v.connectedSides()+" port="+v.mjPort(Direction.WEST).isPresent());
        }
        var n=pipes.injectItem(l,a(0,6),new ItemInjectionRequest(new ItemStack(Items.DIAMOND,17),Direction.WEST,ItemTransitData.DEFAULT),OperationMode.EXECUTE);
        log("injected="+n.transferredCount());
        if(n.transferredCount()==0)log("BC item injection refused");
    }
    boolean got0,got1;
    void run()throws Exception{
        if(tick>80){got0|=quarry(24,25)>0;got1|=quarry(49,25)>0;}
        if(tick==40)setup();
        if(tick==58){
            check(count(9,0,Items.EMERALD)==0&&count(6,0,Items.EMERALD)==0,"full or frequency leak");
            fill(6,0,false);menus();
        }
        if(tick==80){
            if(ModList.get().isLoaded("skybuilder")){
                check(power(35,20)==181*MJ,"charge-only mode");at(35,20).configure(21);
            }
            check(count(39,16,Items.EMERALD)==64,"partial deposit");
            fill(39,16,false);
            var dst=l.getCapability(Capabilities.ItemHandler.BLOCK,a(7,4),Direction.EAST);
            check(dst.extractItem(0,64,true).getCount()==18&&dst.extractItem(0,64,false).getCount()==18,"wooden outlet");
            log("wooden transport pipe buffer OK");
            check(count(6,0,Items.EMERALD)==30,"delayed delivery");
            at(8,0).configure(19999);
            check(put(1,0,64,false)==0&&put(1,0,64,false)==0,"two stacks");
            light(0,8);light(0,10);
            inject();
            charge(10,4,2000,OperationMode.EXECUTE);charge(10,6,2000,OperationMode.EXECUTE);
        }
        if(tick==105){
            if(ModList.get().isLoaded("skybuilder")){
                for(int i:new int[]{38,40})check(BuildCraftApi.service(BuildCraftServices.ENERGY)
                    .port(l,a(i,21),Direction.NORTH).orElseThrow().stored().microMj()==64*MJ,"multi MJ");
                check(power(35,20)==53*MJ,"MJ conservation");
                log("charge lock, 181 MJ -> 64 + 64 + 53 MJ OK");
            }
            check(count(39,16,Items.EMERALD)==20,"partial transfer retained");
            var nether=l.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
            if(nether!=null){
                var pos=new BlockPos(15,90,15);
                check(((Container)nether.getBlockEntity(pos.east())).isEmpty(),"dimension leak");
                nether.removeBlock(pos,false);
                log("no overworld to nether transfer OK");
            }
            log("item destinations="+count(6,0,Items.EMERALD)+"/"+count(9,0,Items.EMERALD));
            check(count(6,0,Items.EMERALD)==94&&count(9,0,Items.EMERALD)==64,"split");
            log("blocked, wrong channel, resume, distribution OK");
        }
        if(tick>=80&&tick%50==0){
            log("tick="+tick+" engine="+power(1,8)+" via BC="+power(3,10)+" directQ="+quarry(24,25)+" pipeQ="+quarry(49,25)+" tx="+power(10,4)+"/"+power(10,6)+" item="+count(6,6,Items.DIAMOND)+" UI="+snap);
        }
        if(snap==2){
            check(p.containerMenu instanceof WarpMenu m&&m.value(0)==20005,"server GUI update");
            log("menu round trip PASS");snap=3;p.closeContainer();
        }
        if(tick>=210&&models&&snap==3&&power(1,8)>0&&power(3,10)>0&&power(10,4)<2000*MJ&&power(10,6)<2000*MJ&&got0&&got1&&count(6,6,Items.DIAMOND)==17){
            check(power(1,2)==10000*MJ,"charge hold");
            log("real stone engine, quarry, gold item and wood/gold MJ pipes OK");
            prepareSave();return;
        }
        check(tick<490,"BC timeout");
    }
    void prepareSave(){
        for(int x:new int[]{32,34,38})l.removeBlock(a(x,16),false);
        for(int x:new int[]{35,38,40})l.removeBlock(a(x,20),false);
        for(int x=0;x<=10;x++)for(int z=0;z<=10;z++)
            if(l.getBlockEntity(a(x,z)) instanceof Port && !(x==1&&z==2))l.removeBlock(a(x,z),false);
        for(int x:new int[]{23,24,46,47,48,49})l.removeBlock(a(x,25),false);
        make(1,4,false,0); make(258,4,false,10000);barrel(259,4,true);
        check(put(1,4,43,false)==0,"queued for save");
        finish=tick+36;
    }
    boolean warpTicket(){
        var d=l.getDataStorage().get(ForcedChunksSavedData.factory(),ForcedChunksSavedData.FILE_ID);
        return d!=null&&d.save(new CompoundTag(),l.registryAccess()).toString().contains("warppipes:endpoints");
    }
    void server(ServerTickEvent.Post event){
        var srv=event.getServer();
        if(!started||done||!srv.isDemo()||srv.getPlayerList().getPlayerCount()!=1)return;
        try{
            p=srv.getPlayerList().getPlayers().getFirst();l=p.serverLevel();
            if(++tick<40)return;
            if(reload){
                if(tick==40){
                    origin=BlockPos.of(Long.parseLong(Files.readString(record).split(" ")[1]));
                    check(power(1,2)==10000*MJ,"saved MJ");
                    check(l.hasChunkAt(a(258,4))&&warpTicket(),"remote pin");
                    fill(259,4,false);
                }
                if(tick==80){
                    check(count(259,4,Items.EMERALD)==43,"saved items delivered exactly once");
                    l.removeBlock(a(258,4),false);
                    log("saved energy and queue, 257-block link after restart OK");
                }
                if(tick==110){
                    check(!warpTicket(),"warp ticket leak");
                    check(models,"models");log("PASS reload and ticket release");done=true;
                }
            }else if(finish==0)run();
            else if(tick>=finish){
                check(warpTicket(),"no links pinned");
                srv.saveEverything(true,true,true);
                Files.writeString(record,key+" "+origin.asLong(),StandardOpenOption.CREATE_NEW);
                log("PASS fresh world");done=true;
            }
        }catch(Throwable err){fail(err);}
    }
}
