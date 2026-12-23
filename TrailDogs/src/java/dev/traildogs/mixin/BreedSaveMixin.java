package dev.traildogs.mixin;

import dev.traildogs.Breed;
import doggytalents.common.entity.Dog;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=Dog.class, remap=false)
public abstract class BreedSaveMixin implements Breed.Carrier {
    @Unique private Breed traildogs$breed;

    @Override public Breed traildogs$getBreed() { return traildogs$breed; }
    @Override public void traildogs$setBreed(Breed value) { traildogs$breed=value; }

    // DTN's selective revival storage calls this method without writing regular NeoForge data.
    @Inject(method="addDTNAdditionalSavedData", at=@At("RETURN"))
    private void traildogs$save(CompoundTag tag, CallbackInfo ci) {
        if (traildogs$breed!=null) tag.putString(Breed.KEY,traildogs$breed.id);
    }

    // Apply HP before LivingEntity clamps it. No permanent attribute modifiers remain on removal.
    @Inject(method="readAdditionalSaveData", at=@At("HEAD"))
    private void traildogs$load(CompoundTag tag, CallbackInfo ci) {
        Dog dog=(Dog)(Object)this;
        if (dog.level().isClientSide || !tag.contains(Breed.KEY)) return;
        Breed b=Breed.fromId(tag.getString(Breed.KEY));
        if(b!=null){
            traildogs$breed=b;
            b.applyStats(dog);
        }
    }
}
