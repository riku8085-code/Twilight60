package dev.twilightflight.mixin;

import dev.twilightflight.TwilightFlight;
import immersive_aircraft.entity.VehicleEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=VehicleEntity.class, remap=false)
abstract class RearSeat {
    @Inject(method="canAddPassenger", at=@At("HEAD"), cancellable=true)
    private void flight$noAccidentalBoarding(Entity incoming, CallbackInfoReturnable<Boolean> cir) {
        if (!TwilightFlight.supported(this)) return;
        // Keep IA's two-player mode, but don't scoop up mobs or let strangers fly off with a pet.
        if (!(incoming instanceof Player p)) { cir.setReturnValue(false); return; }
        var plane=(VehicleEntity)(Object)this;
        if (plane.getPassengerInSeat(1) instanceof TamableAnimal dog && !dog.isOwnedBy(p))
            cir.setReturnValue(false);
    }

    @Inject(method="changeSeat", at=@At("HEAD"), cancellable=true)
    private void flight$noPilotSwap(Player p, int seat, CallbackInfoReturnable<Boolean> cir) {
        if (TwilightFlight.supported(this) && ((VehicleEntity)(Object)this).getPassengerInSeat(seat) instanceof TamableAnimal)
            cir.setReturnValue(false);
    }
}
