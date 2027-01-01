package dev.twilightflight.mixin;

import dev.twilightflight.FlightControls;
import dev.twilightflight.FlightDynamics;
import immersive_aircraft.entity.AircraftEntity;
import immersive_aircraft.item.upgrade.VehicleStat;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=AircraftEntity.class, remap=false)
abstract class WingForces {
    @Shadow protected double lastY;

    // IA snapshots prevRoll before selecting either the runway or airborne branch.
    @ModifyArg(method="tick", at=@At(value="INVOKE",target="Limmersive_aircraft/entity/AircraftEntity;setZRot(F)V"),index=0,require=2)
    private float flight$bank(float original) {
        var v=(AircraftEntity)(Object)this;
        if(!FlightControls.active(v))return original;
        return (float)FlightDynamics.bank(FlightControls.type(v),v.prevRoll,-v.getPilotInput().x(),
            v.getProperties().get(VehicleStat.ROLL_FACTOR)/40.0,FlightControls.onSurface(v));
    }

    @Inject(method="updateVelocity",at=@At("HEAD"),cancellable=true)
    private void flight$replaceForces(CallbackInfo ci) {
        var v=(AircraftEntity)(Object)this;
        if(!FlightControls.active(v))return;
        lastY=v.getY();
        ci.cancel();
    }
}
