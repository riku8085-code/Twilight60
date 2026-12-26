package dev.traildogs.mixin;

import dev.traildogs.Nature;
import doggytalents.common.entity.Dog;
import doggytalents.common.entity.ai.DogMeleeAttackGoal;
import net.minecraft.world.entity.monster.Enemy;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(value=DogMeleeAttackGoal.class,remap=false)
public abstract class ChaseMixin {
    @Shadow @Final protected Dog dog;
    @Shadow @Final private double speedModifier;

    @Inject(method="getMaxDistanceAwayFromOwner",at=@At("RETURN"),cancellable=true)
    private void traildogs$shortChase(CallbackInfoReturnable<Double> result){
        Nature n=Nature.of(dog);
        if((n==Nature.RELAXED || n==Nature.AFFECTIONATE) && Nature.free(dog)
            && dog.getCombatReturnStrategy()==Dog.CombatReturnStrategy.STANDARD)
            result.setReturnValue(Math.min(result.getReturnValue(),n==Nature.RELAXED?100d:64d));
    }

    @Inject(method="tick",at=@At("TAIL"))
    private void traildogs$rush(CallbackInfo ci){
        var target=dog.getTarget();
        if(Nature.of(dog)==Nature.PLAYFUL && target instanceof Enemy && Nature.free(dog)
            && !dog.getNavigation().isDone())
            dog.getNavigation().setSpeedModifier(speedModifier*(dog.distanceToSqr(target)>9?1.15:1.0));
    }
}
