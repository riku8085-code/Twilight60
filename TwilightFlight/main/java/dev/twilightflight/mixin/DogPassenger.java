package dev.twilightflight.mixin;

import dev.twilightflight.TwilightFlight;
import doggytalents.common.entity.Dog;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=Dog.class, remap=false)
abstract class DogPassenger {
    // DTN normally rejects even the vanilla forced reattachment from saved Passengers
    // and the client passenger packet. Authorize only that one call, never toggle Auto Mount.
    @Inject(method="startRiding(Lnet/minecraft/world/entity/Entity;Z)Z", at=@At("HEAD"))
    private void flight$reattach(Entity vehicle, boolean forced, CallbackInfoReturnable<Boolean> cir) {
        if (forced && TwilightFlight.supported(vehicle)) {
            var dog=(Dog)(Object)this;
            if (dog.level().isClientSide || dog.isTame()) dog.authorizeRiding();
        }
    }
}
