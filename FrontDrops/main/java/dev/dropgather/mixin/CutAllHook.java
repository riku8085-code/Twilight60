package dev.dropgather.mixin;

import dev.dropgather.FrontDrops;
import net.minecraft.scalar.cutall.mod_CutAllSMP;
import net.minecraft.scalar.cutall.Packet_mod_CutAll;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=mod_CutAllSMP.class,remap=false)
public abstract class CutAllHook {
    @Inject(method="breakAll",at=@At("HEAD"))
    private static void frontdrops$begin(Level level,Player player,Packet_mod_CutAll packet,CallbackInfo ci) {
        FrontDrops.begin(level,player,packet._pos,packet.blockID);
    }

    @Inject(method="breakAll",at=@At("RETURN"))
    private static void frontdrops$finish(Level level,Player player,Packet_mod_CutAll packet,CallbackInfo ci) {
        FrontDrops.finish(level,player);
    }

    // The built-in gather routines scan for loose items, including older unrelated drops.
    @Inject(method={"moveItemEntity","stackItem"},at=@At("HEAD"),cancellable=true)
    private static void frontdrops$skipScan(CallbackInfo ci) {
        ci.cancel();
    }
}
