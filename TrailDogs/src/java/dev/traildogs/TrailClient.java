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
            for (Coat c : CoatTable.ALL)
                DogModelRegistry.register(TrailDogs.key(c.model()), context -> new TrailModel(c.breed(),c.model()));
        });
        bus.addListener(RegisterDogSkinJsonPathEvent.class, e -> e.register(TrailDogs.key("skins.json")));
    }
}
