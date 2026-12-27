package dev.twilightrail.mixin;

import com.simibubi.create.content.trains.entity.*;
import dev.twilightrail.Drive;
import net.createmod.catnip.config.ConfigBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = CarriageContraptionEntity.class, remap = false)
public abstract class Driving {
    @Unique private Carriage rail$bound;
    // The Create default is 75% in manual mode. Keep the player's throttle and reversing limits.
    @Redirect(method = "control", at = @At(value = "INVOKE",
        target = "Lnet/createmod/catnip/config/ConfigBase$ConfigFloat;getF()F"), allow = 1)
    private float rail$fullThrottle(ConfigBase.ConfigFloat setting) { return 1; }

    @Inject(method = "bindCarriage", at = @At("RETURN"))
    private void rail$bind(CallbackInfo ci) {
        var entity = (CarriageContraptionEntity)(Object)this;
        var carriage = entity.getCarriage();
        if (entity.level().isClientSide && carriage != null && carriage != rail$bound
                && entity.getContraption() instanceof CarriageContraption body && !body.getBlocks().isEmpty()) {
            ((Drive)carriage).rail$grade(Drive.scan(body));
            rail$bound = carriage;
        }
    }
}
