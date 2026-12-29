package dev.twilightflight.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.twilightflight.TwilightFlight;
import dev.twilightflight.client.FlightModels;
import immersive_aircraft.client.render.entity.renderer.VehicleEntityRenderer;
import immersive_aircraft.entity.EngineVehicle;
import immersive_aircraft.entity.VehicleEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=VehicleEntityRenderer.class,remap=false)
abstract class AirframeRenderer {
    // Replace just the geometry, after attitude, wind and hurt animation. Subclasses still draw
    // equipment and trails. Other IA vehicles, including other biplanes, take the original path.
    @Inject(method="renderLocal",at=@At(value="INVOKE",target="Limmersive_aircraft/client/render/entity/renderer/utils/BBModelRenderer;renderModel(Limmersive_aircraft/resources/bbmodel/BBModel;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IFLimmersive_aircraft/entity/VehicleEntity;Limmersive_aircraft/client/render/entity/renderer/utils/ModelPartRenderHandler;FFFF)V"),cancellable=true)
    private void flight$airframe(VehicleEntity plane, float yaw, float partialTick, PoseStack pose,
            PoseStack.Pose parent, MultiBufferSource buffers, int light, CallbackInfo ci) {
        if (TwilightFlight.supported(plane)) {
            FlightModels.draw((EngineVehicle)plane,partialTick,pose,buffers,light);
            ci.cancel();
        }
    }
}
