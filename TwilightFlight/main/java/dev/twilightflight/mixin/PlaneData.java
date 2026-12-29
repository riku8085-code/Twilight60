package dev.twilightflight.mixin;

import com.google.gson.*;
import dev.twilightflight.TwilightFlight;
import dev.twilightflight.Airframe;
import immersive_aircraft.data.VehicleDataLoader;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=VehicleDataLoader.class, remap=false)
abstract class PlaneData {
    // IA builds both server and synchronized client data from the same aircraft JSON.
    // Keep the original seat indices, collision, equipment data and persisted slot order.
    @Inject(method="apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V", at=@At("HEAD"))
    private void flight$configure(Map<ResourceLocation,JsonElement> entries, ResourceManager rm, ProfilerFiller profiler, CallbackInfo ci) {
        for (var key : new ResourceLocation[]{TwilightFlight.ECONOMY,TwilightFlight.SCARLET}) {
            if (!entries.containsKey(key)) continue;
            var json=entries.get(key).getAsJsonObject();
            boolean eco=key.equals(TwilightFlight.ECONOMY);
            Airframe frame=eco?Airframe.ECONOMY:Airframe.SCARLET;
            for(var layout:json.getAsJsonArray("passengerPositions")){
                var seats=layout.getAsJsonArray();
                frame.position(seats.get(0).getAsJsonObject(),false);
                if(seats.size()>1)frame.position(seats.get(1).getAsJsonObject(),true);
            }
            json.getAsJsonObject("properties").addProperty("fuel", eco ? 0.90 : 1.80);
            if (!eco) continue;
            var slots=new JsonArray();
            for (var element: json.getAsJsonArray("inventorySlots")) {
                if (!element.getAsJsonObject().get("type").getAsString().equals("inventory"))
                    slots.add(element);
            }
            var hold=new JsonObject();
            hold.addProperty("type","inventory");
            hold.addProperty("x",8); hold.addProperty("y",68);
            hold.addProperty("cols",9); hold.addProperty("rows",3);
            slots.add(hold);
            json.add("inventorySlots",slots);
        }
    }
}
