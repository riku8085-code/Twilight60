package dev.twilightflight.mixin;

import dev.twilightflight.TwilightFlight;
import immersive_aircraft.entity.EngineVehicle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=EngineVehicle.class, remap=false)
abstract class CargoFuel {
    // Transported planks, coal or buckets must not be burned when the boiler runs dry.
    @Inject(method="restock", at=@At("HEAD"), cancellable=true)
    private void flight$keepFreight(int slot, CallbackInfoReturnable<Boolean> cir) {
        if (TwilightFlight.supported(this)) cir.setReturnValue(false);
    }
}
