package dev.frontprobe;

import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.*;
import net.minecraft.core.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.*;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

@Mod("frontprobe")
public final class Probe {
    volatile int action, round;
    volatile boolean done,started;
    int elapsed,ticks,wait;
    BlockPos center,origin,base;
    AABB zone;
    ServerLevel level;
    ServerPlayer player;
    ItemEntity marker;
    final String[] names={"F6 off","F6 on","F7 off","F7 on","F7 single","wall","ledge","pickup"};
    boolean tree(){return round<2;}
    boolean chain(){return round==1||round==3||round>=5;}
    boolean toggle(){return round==1||round==3;}
    public Probe(){
        if(!Boolean.getBoolean("twilight.qa")||!System.getProperty("trial.mode","").equals("test"))return;
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class,this::client);
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class,this::server);
        NeoForge.EVENT_BUS.addListener(BlockDropsEvent.class,this::dropped);
    }
    static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
    static void log(String msg){System.out.println("FRONT_QA "+msg);}
    void fail(Throwable t){log("FAIL "+t);t.printStackTrace();done=true;}
    void dropped(BlockDropsEvent e){
        if(done||!started||action!=2||e.getLevel()!=level||e.getBreaker()!=player)return;
        log("drop "+e.getPos()+" count="+(e.getDrops()==null?"null":e.getDrops().size()));
        if(!e.getPos().equals(origin)||marker!=null)return;
        var c=Vec3.atCenterOf(origin);
        marker=new ItemEntity(level,c.x,c.y,c.z,new ItemStack(Items.EMERALD),0,0,0);
        marker.setNoGravity(true);marker.setNeverPickUp();level.addFreshEntity(marker);
    }
    void setup(){
        var p=player.blockPosition();
        center=new BlockPos((p.getX()&~15)+6,Math.min(270,p.getY()+55),(p.getZ()&~15)+5);
        base=center;
        zone=new AABB(center).inflate(7);
        player.setInvulnerable(true);
        for(int x=-5;x<=5;x++)for(int z=-4;z<=6;z++)
            level.setBlockAndUpdate(center.offset(x,-1,z),Blocks.STONE_BRICKS.defaultBlockState());
        prep();
    }
    void prep(){
        for(var it:level.getEntitiesOfClass(ItemEntity.class,zone))it.discard();
        marker=null;
        // Use distinct columns for consecutive digs because MineAll ignores repeated coordinates for 3 s.
        center=base.offset((round%3-1)*3,0,0);
        origin=center.south(3);
        level.setBlockAndUpdate(center.south(),round==5?Blocks.GLASS.defaultBlockState():Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(center.south().below(),round==6?Blocks.AIR.defaultBlockState():Blocks.STONE_BRICKS.defaultBlockState());
        player.teleportTo(level,center.getX()+.5,center.getY(),center.getZ()+.5,0,12);
        player.getInventory().selected=0;
        for(int i=1;i<36;i++)player.getInventory().setItem(i,round==7?ItemStack.EMPTY:new ItemStack(Items.DIRT,64));
        player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(tree()?Items.DIAMOND_AXE:Items.DIAMOND_PICKAXE));
        player.inventoryMenu.broadcastChanges();
        for(int i=0;i<3;i++)level.setBlockAndUpdate(origin.above(i),
                (round==4&&i>0?Blocks.AIR:tree()?Blocks.OAK_LOG:Blocks.COAL_ORE).defaultBlockState());
        level.setBlockAndUpdate(origin.above(3),tree()?Blocks.OAK_LEAVES.defaultBlockState():Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(origin.east(),Blocks.COBBLESTONE.defaultBlockState());
        log("prep "+names[round]+" "+origin+" player="+player.position());
        action=2;
    }
    void verify(){
        boolean multi=chain();
        for(int i=0;i<3;i++)check(level.getBlockState(origin.above(i)).isAir()==(i==0||multi||round==4),"wrong blocks "+names[round]);
        check(level.getBlockState(origin.east()).is(Blocks.COBBLESTONE),"neighbor removed");
        var item=tree()?Items.OAK_LOG:Items.COAL;
        var items=level.getEntitiesOfClass(ItemEntity.class,zone,i->i.getItem().is(item));
        int n=player.getInventory().countItem(item);
        for(var it:items){
            n+=it.getItem().getCount();
            log(names[round]+" "+it.getItem()+" pos="+it.position()+" velocity="+it.getDeltaMovement());
            if(multi){
                var rel=it.position().subtract(player.position());
                check(Math.abs(rel.x)<.04&&Math.abs(rel.y)<.10,"vertical/horizontal offset "+rel);
                check(Math.abs(rel.z-((round==5||round==6)?.32:.95))<.04,"front "+rel);
            }else check(it.position().distanceTo(player.position())>1.5,"ordinary block moved");
        }
        check(n==(multi?3:1),"count="+n);
        check(items.size()==(round==7?0:1),"stacking/pickup "+items.size());
        check(marker!=null&&marker.isAlive()&&marker.position().distanceTo(Vec3.atCenterOf(origin))<.15,"unrelated item "+(marker==null?"none":marker.position()));
        log(names[round]+" OK count="+n+" marker untouched");
        if(++round==names.length){log("PASS");done=true;}else prep();
    }
    void server(ServerTickEvent.Post e){
        var s=e.getServer();
        if(!started||done||!s.isDemo()||s.getPlayerList().getPlayerCount()!=1)return;
        try{
            if(++ticks<40)return;
            if(ticks==40){player=s.getPlayerList().getPlayers().getFirst();level=player.serverLevel();setup();}
            if(action==3)verify();
            check(ticks<1800,"server timeout");
        }catch(Throwable t){fail(t);}
    }
    void client(ClientTickEvent.Post e){
        var mc=Minecraft.getInstance();
        if(!mc.isDemo())return;
        if(done){mc.stop();return;}
        try{
            if(!started&&mc.screen instanceof TitleScreen title&&mc.getOverlay()==null){
                var d=mc.gameDirectory.toPath().toRealPath();
                var key=System.getProperty("trial.ticket","");
                check(d.equals(Path.of("").toRealPath())&&d.getParent().endsWith("DropGather/.build"),"isolated test only");
                check(key.length()==32&&Files.readString(d.resolve("demo-probe-only.flag")).equals(key),"ticket");
                var save=d.resolve("saves/Demo_World");
                if(Files.exists(save,LinkOption.NOFOLLOW_LINKS)){
                    check(save.toRealPath().equals(save),"linked demo");
                    try(var files=Files.list(save)){check(files.allMatch(f->f.getFileName().toString().equals("session.lock")),"fresh world");}
                }
                started=true;log("start");
                mc.createWorldOpenFlows().createFreshLevel("Demo_World",MinecraftServer.DEMO_SETTINGS,WorldOptions.DEMO_OPTIONS,WorldPresets::createNormalWorldDimensions,title);
                return;
            }
            if(mc.screen instanceof DemoIntroScreen)mc.setScreen(null);
            check(++wait<3600,"client timeout");
            if(action!=2||mc.player==null||mc.level==null||mc.getOverlay()!=null)return;
            elapsed++;
            if(toggle()&&(elapsed==7||elapsed==9)){
                String name=tree()?"key.cutall.toggle":"key.mineall.toggle";
                var k=Arrays.stream(mc.options.keyMappings).filter(x->name.equals(x.getName())).findFirst().orElseThrow();
                check(k.getKey().getName().equals(tree()?"key.keyboard.f6":"key.keyboard.f7"),"key");
                net.minecraft.client.KeyMapping.set(k.getKey(),elapsed==7);
            }
            if(elapsed<15)return;
            check(elapsed<128,"destroy timeout "+mc.level.getBlockState(origin));
            if(elapsed==15){
                check(mc.player.getMainHandItem().is(tree()?Items.DIAMOND_AXE:Items.DIAMOND_PICKAXE),"tool");
                mc.gameMode.startDestroyBlock(origin,Direction.NORTH);
            }else if(!mc.level.getBlockState(origin).isAir())mc.gameMode.continueDestroyBlock(origin,Direction.NORTH);
            else if(elapsed>50){mc.gameMode.stopDestroyBlock();elapsed=0;action=3;}
        }catch(Throwable t){fail(t);}
    }
}
