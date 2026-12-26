package dev.traildogs.mixin;

import dev.traildogs.Nature;
import doggytalents.common.entity.Dog;
import doggytalents.common.entity.ai.DogFollowOwnerGoal;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=DogFollowOwnerGoal.class,remap=false)
public abstract class FollowDistanceMixin {
    @Shadow @Final private Dog dog;

    @Inject(method="getMinStartDistanceSq",at=@At("RETURN"),cancellable=true)
    private void traildogs$close(CallbackInfoReturnable<Float> result){
        if(Nature.of(dog)==Nature.AFFECTIONATE && Nature.free(dog))
            result.setReturnValue(Math.min(result.getReturnValue(),16f));
    }
}
