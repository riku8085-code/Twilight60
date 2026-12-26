package dev.traildogs.mixin;

import dev.traildogs.Breed;
import dev.traildogs.Ability;
import dev.traildogs.Nature;
import java.util.UUID;
import dev.traildogs.Coat;
import doggytalents.common.entity.texture.DogSkinData;
import net.minecraft.network.syncher.*;
import doggytalents.common.entity.Dog;
import dev.traildogs.WildWolfdog;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=Dog.class, remap=false)
public abstract class BreedSaveMixin implements Breed.Carrier {
    @Unique private Breed traildogs$breed;
    @Unique private UUID traildogs$natureId;
    @Unique private Nature traildogs$temperament;
    @Unique private int traildogs$lastBattle=-1000;
    @Override public int traildogs$battleTick(){return traildogs$lastBattle;}
    @Override public void traildogs$battleTick(int value){traildogs$lastBattle=value;}
    @Override public Nature traildogs$nature(){
        if (traildogs$breed==null) return null;
        UUID id=((Dog)(Object)this).getUUID();
        if (!id.equals(traildogs$natureId)) {
            traildogs$natureId=id;
            traildogs$temperament=Nature.fromId(id);
        }
        return traildogs$temperament;
    }
    @Inject(method="setTame",at=@At("RETURN"))
    private void traildogs$refresh(boolean tame,boolean apply,CallbackInfo ci){
        Dog dog=(Dog)(Object)this;
        if(dog.level().isClientSide || traildogs$breed==null)return;
        if(traildogs$breed==Breed.WOLFDOG){
            if(tame)WildWolfdog.disengage(dog);
            traildogs$breed.applyStats(dog);
        }else Nature.apply(dog);
    }

    @Inject(method="handleTameDogIfNotTamed",at=@At("HEAD"),cancellable=true)
    private void traildogs$offer(Player player,ItemStack food,InteractionHand hand,CallbackInfoReturnable<InteractionResult> ci){
        Dog dog=(Dog)(Object)this;
        if(!dog.isTame() && !dog.level().isClientSide && traildogs$breed==Breed.WOLFDOG && WildWolfdog.bait(food)){
            WildWolfdog.offer(dog,player,food);
            ci.setReturnValue(InteractionResult.SUCCESS);
        }
    }

    @Override public Breed traildogs$getBreed() { return traildogs$breed; }
    @Unique private Coat traildogs$locked;
    @Unique private long traildogs$next;
    @Unique private static final EntityDataAccessor<Byte> traildogs$passive =
        SynchedEntityData.defineId(Dog.class,EntityDataSerializers.BYTE);
    @Unique private static final EntityDataAccessor<Integer> traildogs$variation =
        SynchedEntityData.defineId(Dog.class,EntityDataSerializers.INT);
    @Inject(method="defineSynchedData",at=@At("TAIL"))
    private void traildogs$define(SynchedEntityData.Builder builder,CallbackInfo ci){
        builder.define(traildogs$variation,0);
        builder.define(traildogs$passive,(byte)0);
    }
    @Override public Coat traildogs$coat(){return traildogs$locked;}
    @Override public int traildogs$traits(){return ((Dog)(Object)this).getEntityData().get(traildogs$variation);}
    @Override public Ability traildogs$ability(){
        return Ability.fromWire(((Dog)(Object)this).getEntityData().get(traildogs$passive));
    }
    @Override public long traildogs$readyAt(){return traildogs$next;}
    @Override public void traildogs$readyAt(long value){traildogs$next=value;}
    @Override public void traildogs$init(Breed value,Coat coat,int traits,Ability ability){
        traildogs$breed=value;
        traildogs$lastBattle=-1000;
        traildogs$locked=coat;
        traildogs$next=0;
        ((Dog)(Object)this).getEntityData().set(traildogs$passive,
            (byte)(ability!=null && ability.breed==value?ability.ordinal()+1:0));
        ((Dog)(Object)this).getEntityData().set(traildogs$variation,traits);
    }
    @Inject(method="setDogSkinData",at=@At("HEAD"),cancellable=true)
    private void traildogs$guard(DogSkinData skin,CallbackInfo ci){
        Dog dog=(Dog)(Object)this;
        if(!dog.level().isClientSide&&!Coat.allowed(dog,skin))ci.cancel();
    }

    // DTN's selective revival storage calls this method without writing regular NeoForge data.
    @Inject(method="addDTNAdditionalSavedData", at=@At("RETURN"))
    private void traildogs$save(CompoundTag tag, CallbackInfo ci) {
        if (traildogs$breed!=null){
            tag.putString(Breed.KEY,traildogs$breed.id);
            tag.putInt("traildogs:traits",traildogs$traits());
            Ability ability=traildogs$ability();
            if(ability!=null){
                tag.putString(Ability.KEY,ability.id);
                if(traildogs$next>((Dog)(Object)this).level().getGameTime())
                    tag.putLong(Ability.READY,traildogs$next);
            }
        }
        if(traildogs$locked!=null)tag.putString("traildogs:coat",traildogs$locked.hash());
    }

    // Apply HP before LivingEntity clamps it. No permanent attribute modifiers remain on removal.
    @Inject(method="readAdditionalSaveData", at=@At("HEAD"))
    private void traildogs$load(CompoundTag tag, CallbackInfo ci) {
        Dog dog=(Dog)(Object)this;
        if (dog.level().isClientSide) return;
        Breed b=Breed.fromId(tag.getString(Breed.KEY));
        Coat coat=Coat.find(tag.getString("traildogs:coat"));
        // Legacy saves may have an appearance independent from breed and stats.
        if(coat==null)coat=Coat.find(DogSkinData.readFromTag(tag).getHash());
        if(coat==null&&b!=null)coat=Coat.of(b,0);
        int v=tag.getInt("traildogs:traits");
        Ability ability=Ability.restore(b,tag.getString(Ability.KEY),dog.getUUID());
        traildogs$init(b,coat,b!=null&&v>0&&v<=1125?v:0,ability);
        if (ability!=null && ability.cooldown>0 && ability.id.equals(tag.getString(Ability.KEY))) {
            long now=dog.level().getGameTime();
            long next=tag.getLong(Ability.READY);
            if (next>now) traildogs$next=Math.min(next,now+20L*ability.cooldown);
        }
        if(b!=null)b.applyStats(dog,true);
    }
    @Inject(method="readAdditionalSaveData",at=@At("RETURN"))
    private void traildogs$restore(CompoundTag tag,CallbackInfo ci){
        Dog dog=(Dog)(Object)this;
        if(!dog.level().isClientSide){
            if(traildogs$breed==Breed.WOLFDOG){
                traildogs$breed.applyStats(dog);
                if(dog.getHealth()>dog.getMaxHealth())dog.setHealth(dog.getMaxHealth());
            }else Nature.apply(dog);
        }
        if(!dog.level().isClientSide&&traildogs$locked!=null&&Coat.current(dog)!=traildogs$locked)
            dog.setDogSkinData(traildogs$locked.skin());
    }
}
