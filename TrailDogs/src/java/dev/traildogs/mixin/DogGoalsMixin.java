package dev.traildogs.mixin;

import dev.traildogs.*;
import doggytalents.common.entity.Dog;
import doggytalents.common.entity.ai.DogAiManager;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import org.spongepowered.asm.mixin.*;
import java.util.ArrayList;

@Mixin(value=DogAiManager.class,remap=false)
public abstract class DogGoalsMixin implements NatureGoals.Host {
    @Shadow @Final private ArrayList<WrappedGoal> goals;
    @Shadow @Final private ArrayList<WrappedGoal> targetGoals;
    @Unique private boolean traildogs$installed;

    @Override public void traildogs$attach(Dog dog,Nature mood){
        if(traildogs$installed || mood==null || dog.level().isClientSide || Breed.of(dog)==null)return;
        NatureGoals.install(dog,mood,goals,targetGoals);
        traildogs$installed=true;
    }
}
