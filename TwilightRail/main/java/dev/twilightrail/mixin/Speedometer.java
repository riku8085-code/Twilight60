package dev.twilightrail.mixin;

import com.simibubi.create.content.trains.TrainHUD;
import com.simibubi.create.content.trains.entity.Carriage;
import dev.twilightrail.Drive;
import net.createmod.catnip.config.ConfigBase;
import net.minecraft.client.*;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TrainHUD.class, remap = false)
public abstract class Speedometer {
    @Shadow private static Carriage getCarriage() { throw new AssertionError(); }

    @Redirect(method = "tick", at = @At(value = "INVOKE",
        target = "Lnet/createmod/catnip/config/ConfigBase$ConfigFloat;getF()F"), allow = 1)
    private static float rail$fullScale(ConfigBase.ConfigFloat setting) { return 1; }

    @Inject(method = "renderOverlay", at = @At("TAIL"))
    private static void rail$speed(GuiGraphics g, DeltaTracker time, CallbackInfo ci) {
        var c = getCarriage();
        if (c == null || c.train == null || Minecraft.getInstance().options.hideGui) return;
        var font = Minecraft.getInstance().font;
        long speed = Math.round(Math.abs(c.train.speed) * 72);
        int max = Drive.kph(c.train);
        String text = speed + " / " + max + " km/h";
        int x = g.guiWidth() / 2, w = font.width(text) / 2 + 6;
        g.fill(x-w, 5, x+w, 21, 0xCA102028);
        g.fill(x-w, 20, x-w + (int)(2*w*Math.min(1,speed/(double)max)), 21, 0xFFF6BC53);
        g.drawCenteredString(font, text, x, 9, 0xFFF8F3DF);
    }
}
