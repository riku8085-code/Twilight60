package dev.twilightflight.mixin;

import dev.twilightflight.FlightControls;
import immersive_aircraft.entity.AirplaneEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=AirplaneEntity.class, remap=false)
abstract class PlaneControls {
    @Unique private FlightControls flight$controls;

    @Inject(method="updateController",at=@At("HEAD"))
    private void flight$beforeThrottle(CallbackInfo ci) {
        var v=(AirplaneEntity)(Object)this;
        if(!FlightControls.active(v)){flight$controls=null;return;}
        if(flight$controls==null)flight$controls=new FlightControls();
        flight$controls.capture(v);
    }

    // Keep IA's own digital/analog throttle, engine response, fuel use, boost, collision and networking.
    @Inject(method="updateController",at=@At(value="INVOKE",target="Limmersive_aircraft/entity/AirplaneEntity;getForwardDirection()Lorg/joml/Vector3f;"),cancellable=true)
    private void flight$afterThrottle(CallbackInfo ci) {
        if(flight$controls==null)return;
        flight$controls.apply((AirplaneEntity)(Object)this);
        ci.cancel();
    }
}
