package dev.twilightflight.mixin;

import immersive_aircraft.client.KeyBindings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(value=KeyBindings.class, remap=false)
abstract class DismountKey {
    // R reloads Point Blank guns. Change only the default for the new binding, never options.txt.
    @ModifyConstant(method="<clinit>", constant=@Constant(intValue=82), expect=1, allow=1)
    private static int flight$exitKey(int original) { return 48; }
}
