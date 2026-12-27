package dev.twilightrail.mixin;

import com.simibubi.create.content.trains.entity.Train;
import dev.twilightrail.Drive;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Train.class, remap = false)
public abstract class TrainPerformance {
    @Shadow public int fuelTicks;

    @Inject(method = "maxSpeed", at = @At("HEAD"), cancellable = true)
    private void rail$limit(CallbackInfoReturnable<Float> ci) {
        ci.setReturnValue(Drive.limit((Train)(Object)this));
    }

    @Inject(method = "maxTurnSpeed", at = @At("RETURN"), cancellable = true)
    private void rail$curve(CallbackInfoReturnable<Float> ci) {
        ci.setReturnValue(Math.min(ci.getReturnValueF(), Drive.limit((Train)(Object)this) / 2f));
    }

    @Inject(method = "acceleration", at = @At("RETURN"), cancellable = true)
    private void rail$acceleration(CallbackInfoReturnable<Float> ci) {
        if (fuelTicks > 0) ci.setReturnValue(ci.getReturnValueF() * 1.25f);
    }
}
