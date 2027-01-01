package dev.twilightflight.client;

import com.mojang.math.Axis;
import dev.twilightflight.FlightControls;
import dev.twilightflight.FlyingBoat;
import dev.twilightflight.TwilightFlight;
import immersive_aircraft.client.render.entity.renderer.AircraftEntityRenderer;
import immersive_aircraft.client.render.entity.renderer.utils.ModelPartRenderHandler;
import immersive_aircraft.entity.AircraftEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class FlightClient {
    private static final class SeaplaneRenderer extends AircraftEntityRenderer<FlyingBoat> {
        private final ModelPartRenderHandler<FlyingBoat> parts=new ModelPartRenderHandler<>();
        SeaplaneRenderer(EntityRendererProvider.Context context){super(context);}
        @Override protected ResourceLocation getModelId(){return FlyingBoat.ID;}
        @Override protected ModelPartRenderHandler<FlyingBoat> getModel(AircraftEntity v){return parts;}
    }
    public static void install(IEventBus bus){
        bus.addListener(EntityRenderersEvent.RegisterRenderers.class,e->
            e.registerEntityRenderer(FlyingBoat.TYPE.get(),SeaplaneRenderer::new));
        NeoForge.EVENT_BUS.addListener(RenderGuiEvent.Post.class,FlightClient::instruments);
    }
    private static final ResourceLocation PANEL=ResourceLocation.parse("twilightflight:textures/gui/panel.png");
    private static final int IVORY=0xfff8efd7,GOLD=0xffffcf72,RED=0xffff603d;
    private static final String[] DIRECTIONS={"N","NE","E","SE","S","SW","W","NW"};

    private static void print(GuiGraphics g,int x,int y,String s,int col){
        var f=Minecraft.getInstance().font;
        g.drawString(f,s,x-f.width(s)/2,y,col,false);
    }
    private static void dial(GuiGraphics g,int x,String unit,double fraction,String value,int color){
        var p=g.pose();
        p.pushPose();p.translate(x,32,0);
        p.mulPose(Axis.ZP.rotationDegrees((float)(270*(Mth.clamp(fraction,0,1)-.5))));
        g.fill(-1,-19,1,5,RED);
        g.fill(0,-17,1,-4,0xffffac66);
        p.popPose();
        g.fill(x-2,30,x+2,34,GOLD);
        g.fill(x-12,39,x+12,49,0xff151c1d);
        print(g,x,40,value,color);
        print(g,x,60,unit,IVORY);
    }
    private static void horizon(GuiGraphics g,float pitch,float bank){
        // In instrument coordinates the horizon moves opposite to the airframe.
        var p=g.pose();
        p.pushPose();p.translate(156,32,0);
        p.mulPose(Axis.ZP.rotationDegrees(-bank));
        int baseline=Math.round(Mth.clamp(pitch*.69f,-23,23));
        for(int y=-24;y<24;y++){
            int half=(int)Math.round(Math.sqrt(576-(y+.5)*(y+.5)));
            g.fill(-half,y,half,y+1,y<baseline?0xff427c9b:y==baseline?IVORY:0xff9d5835);
        }
        for(int y=-2;y<=2;y++)if(y!=0 && Math.abs(baseline+7*y)<20){
            int w=Math.abs(y)==1?5:9;
            g.fill(-w,baseline+y*7,w,baseline+y*7+1,0xffe5d9be);
        }
        p.popPose();
        g.fill(138,30,152,34,0xff4a3228);g.fill(160,30,174,34,0xff4a3228);
        g.fill(138,31,151,33,GOLD);g.fill(161,31,174,33,GOLD);
        g.fill(149,33,152,36,GOLD);g.fill(160,33,163,36,GOLD);
        g.fill(155,31,157,33,IVORY);
        g.fill(155,8,157,12,GOLD);
    }
    private static void instruments(RenderGuiEvent.Post event){
        var mc=Minecraft.getInstance();
        if(mc.player==null||mc.options.hideGui||!mc.options.getCameraType().isFirstPerson()||
            mc.getCameraEntity()!=mc.player || !(mc.player.getVehicle() instanceof AircraftEntity v) ||
            !TwilightFlight.supported(v)||v.getControllingPassenger()!=mc.player)return;
        GuiGraphics g=event.getGuiGraphics();
        var pose=g.pose();
        var velocity=v.getDeltaMovement();
        double kmh=velocity.length()*72,climb=velocity.y*20;
        int alt=Mth.floor(v.getY()),power=Math.round(100*v.getEnginePower());
        int hdg=Math.floorMod(Math.round(v.getYRot())+180,360);
        float scale=Math.min(1,Math.min((g.guiWidth()-14)/312f,Math.max(.5f,(g.guiHeight()-126)/191f)));
        pose.pushPose();
        pose.translate(Math.round(g.guiWidth()/2f-156*scale),g.guiHeight()-Math.round(76*scale)-76,320);
        pose.scale(scale,scale,1);
        g.blit(PANEL,0,0,0,0,312,76,312,76);
        dial(g,39,"速度 km/h",kmh/144,Long.toString(Math.round(kmh)),IVORY);
        dial(g,95,"高度 Y",(alt+64)/384.0,Integer.toString(alt),IVORY);
        dial(g,217,"昇降 m/s",.5+climb/32,(climb>=.5?"+":"")+Math.round(climb),climb < -6?RED:IVORY);
        dial(g,273,"出力 %",power*.01,Integer.toString(power),v.isFuelLow()?GOLD:IVORY);
        horizon(g,-v.getXRot()-FlightControls.parked(v),v.getRoll());
        print(g,156,61,DIRECTIONS[((hdg+22)/45)%8]+" "+(hdg<100?(hdg<10?"00":"0"):"")+hdg+"°",GOLD);
        if(v.isFuelLow())print(g,273,-10,"燃料低下",RED);
        pose.popPose();
    }
    private FlightClient(){}
}
