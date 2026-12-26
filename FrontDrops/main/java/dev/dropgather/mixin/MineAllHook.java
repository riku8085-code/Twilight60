package dev.dropgather.mixin;

import dev.dropgather.FrontDrops;
import net.minecraft.scalar.mineall.mod_MineAllSMP;
import net.minecraft.scalar.mineall.Packet_mod_MineAll;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=mod_MineAllSMP.class,remap=false)
public abstract class MineAllHook {
    @Inject(method="breakAll",at=@At("HEAD"))
    private static void frontdrops$begin(Level level,Player player,Packet_mod_MineAll packet,CallbackInfo ci) {
        FrontDrops.begin(level,player,packet._pos,packet.blockID);
    }

    @Inject(method="breakAll",at=@At("RETURN"))
    private static void frontdrops$finish(Level level,Player player,Packet_mod_MineAll packet,CallbackInfo ci) {
        FrontDrops.finish(level,player);
    }

    // The built-in gather routines scan for loose items, including older unrelated drops.
    @Inject(method={"moveItemEntity","stackItem","collectDrop"},at=@At("HEAD"),cancellable=true)
    private static void frontdrops$skipScan(CallbackInfo ci) {
        ci.cancel();
    }
}
