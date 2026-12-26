package dev.traildogs;

import doggytalents.common.entity.Dog;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.*;
import snownee.jade.api.ui.IElement;
import snownee.jade.api.ui.IElementHelper;

/** Loaded by Jade only. Keep the entity name, vanilla nametag and other HUDs untouched. */
@WailaPlugin
public final class TrailJade implements IWailaPlugin {
    private static final ResourceLocation SUFFIX=TrailDogs.key("rare_suffix");
    private static final ResourceLocation ABILITY=TrailDogs.key("ability");

    @Override public void registerClient(IWailaClientRegistration registration) {
        registration.addTooltipCollectedCallback((box, accessor) -> {
            if (!(accessor instanceof EntityAccessor entity) || !(entity.getEntity() instanceof Dog dog)) return;
            if (RareBonus.active(dog)) appendSuffix(box.getTooltip());
            if (entity.showDetails()) {
                Ability a=Ability.of(dog);
                if (a!=null) box.getTooltip().add(a.label(),ABILITY);
            }
        });
    }

    static void appendSuffix(ITooltip tooltip) {
        for (int i=0; i<tooltip.size(); i++) {
            boolean found=false;
            for (var item: tooltip.get(i,IElement.Align.LEFT)) {
                if (SUFFIX.equals(item.getTag())) return;
                if (JadeIds.CORE_OBJECT_NAME.equals(item.getTag())) found=true;
            }
            if (!found) continue;
            var suffix=Component.literal("（レア）").withStyle(ChatFormatting.GOLD);
            tooltip.append(i,IElementHelper.get().text(suffix).tag(SUFFIX));
            return;
        }
    }
}
