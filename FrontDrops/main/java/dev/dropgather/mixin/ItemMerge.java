package dev.dropgather.mixin;

import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ItemEntity.class)
public interface ItemMerge {
    @Invoker("isMergable") boolean frontdrops$canMerge();
    @Invoker("tryToMerge") void frontdrops$merge(ItemEntity item);
}
