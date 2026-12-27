package dev.railbench;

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
import java.util.ArrayList;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.minecraft.world.level.GameRules;
@Mod("railbench")
public final class RailBench {
    static final String mode=System.getProperty("trial.mode","");
    static final String key=System.getProperty("trial.ticket","");
    static final boolean reload=mode.equals("load");
    static final Path record=Path.of("first.ok");
    volatile boolean started,done,models;
    int tick,wait,finish;
    boolean backup;
    BlockPos origin;
    int frames; volatile int snap;
    public RailBench(){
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

            if(++wait%500==0)log("screen="+mc.screen+" tick="+tick);
            check(wait<4400,"client timeout "+mc.screen);
        }catch(Throwable e){fail(e);}
    }
    volatile boolean collect;
    ArrayList<Long> framesNanos=new ArrayList<>();
    void sample(RenderFrameEvent.Post e){
        if(!collect)return;
        long now=System.nanoTime();
        framesNanos.add(now);
        int n=framesNanos.size();
        if(now-framesNanos.get(0)<15_000_000_000L)return;
        collect=false;
        double seconds=(now-framesNanos.get(0))/1e9;
        ArrayList<Double> ms=new ArrayList<>();
        for(int i=1;i<n;i++)ms.add((framesNanos.get(i)-framesNanos.get(i-1))/1e6);
        ms.sort(null);
        var mc=Minecraft.getInstance();
        var w=mc.getWindow();
        log("frames="+(n-1)+" duration="+seconds+" fps="+(n-1)/seconds+" medianMS="+ms.get(n/2)+" p95MS="+ms.get((int)(ms.size()*.95))+" window="+w.getWidth()+"x"+w.getHeight()+" view="+mc.options.renderDistance().get()+" create="+ModList.get().isLoaded("create"));
        log("PASS benchmark");done=true;
    }
    void server(ServerTickEvent.Post e){
        if(!started||done||!e.getServer().isDedicatedServer()&&e.getServer().getPlayerList().getPlayerCount()==0)return;
        try{
            var l=e.getServer().overworld();
            if(++tick==1){
                l.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false,e.getServer());
                l.setDayTime(3000);
                var p=e.getServer().getPlayerList().getPlayers().get(0);
                p.setNoGravity(true);
                p.setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
                p.teleportTo(l,0.5,93,0.5,0,20);
            }
            if(tick==450)collect=true;
        }catch(Throwable t){fail(t);}
    }
}
