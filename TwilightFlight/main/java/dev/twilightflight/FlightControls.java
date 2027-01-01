package dev.twilightflight;

import immersive_aircraft.entity.AircraftEntity;
import net.conczin.man_of_many_planes.entity.EconomyPlaneEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

import static dev.twilightflight.FlightDynamics.*;
import static immersive_aircraft.item.upgrade.VehicleStat.*;

/** Per-pilot transients only. No new NBT or network data. */
public final class FlightControls {
    private final FlightDynamics dynamics = new FlightDynamics();
    private Air initial;
    private int pilotId, tick;
    private boolean ready, stall;

    public static boolean active(AircraftEntity v) {
        return TwilightFlight.supported(v) && v.getControllingPassenger() instanceof Player
            && !v.isNoGravity() && (!v.isInWaterOrBubble() || v instanceof FlyingBoat) && !v.isInLava();
    }
    public static boolean onSurface(AircraftEntity v){
        return v.onGround() || v instanceof FlyingBoat b && b.afloat();
    }
    public static Type type(AircraftEntity v) {
        return v instanceof FlyingBoat ? SEA : v instanceof EconomyPlaneEntity ? TWIN : SCARLET;
    }
    public static float parked(AircraftEntity v) {
        return (type(v)==SEA ? Airframe.SAVOIA : type(v)==TWIN ? Airframe.ECONOMY : Airframe.SCARLET).pitch;
    }
    public void capture(AircraftEntity v) {
        int id=v.getControllingPassenger().getId();
        if(id!=pilotId || tick+1!=v.tickCount){
            dynamics.reset();
            ready=stall=false;
        }
        tick=v.tickCount;
        pilotId=id;
        var d=v.getDeltaMovement();
        initial=new Air(d.x,d.y,d.z,v.getYRot(),-v.getXRot()-parked(v),v.getRoll(),onSurface(v));
    }
    public void apply(AircraftEntity v) {
        var input=v.getPilotInput();
        var controls=new Controls(-input.x(),-input.z(),Math.max(0,-input.y()),v.getEnginePower(),v.getEngineTarget());
        boolean twin=type(v)==TWIN;
        var p=v.getProperties();
        // Normalize the upgrade-adjusted stats against each plane's stock configuration.
        var equipment=new Equipment(p.get(ENGINE_SPEED),p.get(LIFT)/.15,p.get(YAW_SPEED)/(twin?1.5:3),
            p.get(PITCH_SPEED)/2,p.get(GLIDE_FACTOR)/.15,(1-p.get(BRAKE_FACTOR))/(twin?.12:.02),
            p.getAdditive(STABILIZER),p.get(MASS)/2*(v.getPassengerInSeat(1)!=null?1.03:1),p.get(FRICTION)/.001);
        var gust=initial.ground()?null:v.getWindEffect();
        var s=dynamics.step(type(v),initial,controls,equipment,gust==null?0:gust.x,gust==null?0:gust.z);
        v.setXRot((float)(-s.pitch()-parked(v)));
        v.setYRot((float)s.yaw());
        double vertical=s.vy();
        if(v instanceof FlyingBoat b && initial.ground() && b.afloat()){
            // Stop applying buoyancy as soon as the pilot rotates at flying speed.
            if(vertical<=0)vertical=b.heave(Math.hypot(s.vx(),s.vz()),initial.vy());
            else vertical=Math.max(vertical,.048);
            v.fallDistance=0;
        }
        v.setDeltaMovement(s.vx(),vertical,s.vz());
        if(v.level().isClientSide && v.getControllingPassenger() instanceof Player pilot && pilot.isLocalPlayer()) {
            if(s.stall() && !stall)
                pilot.displayClientMessage(Component.literal("失速　機首を下げて出力を上げよう").withStyle(ChatFormatting.RED),true);
            else if(!s.stall() && stall)
                pilot.displayClientMessage(Component.literal(initial.ground()?(v instanceof FlyingBoat b && b.afloat()?"着水":"接地"):"失速から回復").withStyle(ChatFormatting.GREEN),true);
            else if(s.ready() && !ready && controls.power()>.5)
                pilot.displayClientMessage(Component.literal(v instanceof FlyingBoat b && b.afloat()?"離水速度　ゆっくり機首を上げよう":"離陸速度　ゆっくり機首を上げよう").withStyle(ChatFormatting.AQUA),true);
        }
        ready=s.ready();
        stall=s.stall();
    }
}
