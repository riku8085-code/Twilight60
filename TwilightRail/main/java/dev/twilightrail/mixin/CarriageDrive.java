package dev.twilightrail.mixin;

import com.simibubi.create.content.trains.entity.*;
import com.simibubi.create.content.trains.graph.*;
import dev.twilightrail.Drive;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(value = Carriage.class, remap = false)
public abstract class CarriageDrive implements Drive {
    @Unique private int rail$grade;

    @Override public int rail$grade() { return rail$grade; }
    @Override public void rail$grade(int grade) { rail$grade = grade >= 0 && grade <= 3 ? grade : 0; }

    @Inject(method = "setContraption", at = @At("HEAD"))
    private void rail$assembled(Level level, CarriageContraption body, CallbackInfo ci) {
        rail$grade(Drive.scan(body));
    }

    @Inject(method = "write", at = @At("RETURN"))
    private void rail$save(DimensionPalette dims, HolderLookup.Provider lookup, CallbackInfoReturnable<CompoundTag> ci) {
        if (rail$grade != 0) ci.getReturnValue().putInt("TwilightRailDrive", rail$grade);
    }

    @Inject(method = "read", at = @At("RETURN"))
    private static void rail$restore(CompoundTag tag, HolderLookup.Provider lookup, TrackGraph graph,
            DimensionPalette dims, CallbackInfoReturnable<Carriage> ci) {
        if (ci.getReturnValue() != null) ((Drive) ci.getReturnValue()).rail$grade(tag.getInt("TwilightRailDrive"));
    }
}
