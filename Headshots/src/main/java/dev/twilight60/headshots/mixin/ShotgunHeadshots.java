package dev.twilight60.headshots.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.vicmatskiv.pointblank.item.GunItem;
import com.vicmatskiv.pointblank.item.HurtingItem;
import com.vicmatskiv.pointblank.registry.AmmoRegistry;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = HurtingItem.class, remap = false)
abstract class ShotgunHeadshots {
    // Point Blank reaches this read only for a head hit. Read the active mode for
    // each pellet so that a rifle with an underbarrel shotgun keeps its rifle damage.
    @ModifyExpressionValue(
        method = "hurtEntity(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/phys/EntityHitResult;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)F",
        at = @At(value = "FIELD", target = "Lcom/vicmatskiv/pointblank/Config;headshotDamageModifier:D"),
        require = 1, allow = 1, remap = false)
    private double twilight60$shotgunHeadshot(double normal, LivingEntity shooter,
            EntityHitResult hit, Entity projectile, ItemStack stack) {
        if (stack == null || !(stack.getItem() instanceof GunItem gun)) return normal;
        var mode = GunItem.getFireModeInstance(stack);
        if (mode == null || mode.getPelletCount() <= 1) return normal;
        var shell = AmmoRegistry.AMMO12GAUGE.get();
        boolean shotgun = mode.getAmmo() == shell ||
            (mode.isUsingDefaultAmmoPool() && gun.getCompatibleAmmo().contains(shell));
        return shotgun ? 10.0 : normal;
    }
}
