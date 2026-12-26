package dev.traildogs;

import doggytalents.api.events.RegisterCustomDogModelsEvent;
import doggytalents.api.events.RegisterDogSkinJsonPathEvent;
import doggytalents.client.entity.model.DogModelRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(value = TrailDogs.ID, dist = Dist.CLIENT)
public final class TrailClient {
    public TrailClient(IEventBus bus) {
        bus.addListener(RegisterCustomDogModelsEvent.class, e -> {
            for (Breed b : Breed.values()) DogModelRegistry.register(TrailDogs.key(b.id), context -> new TrailModel(b));
            DogModelRegistry.register(TrailDogs.key(GrayCoat.MODEL), context -> new TrailModel(Breed.GIANT_SCHNAUZER,GrayCoat.MODEL));
        });
        bus.addListener(RegisterDogSkinJsonPathEvent.class, e -> e.register(TrailDogs.key("skins.json")));
    }
}
