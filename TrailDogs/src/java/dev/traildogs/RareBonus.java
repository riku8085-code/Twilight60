package dev.traildogs;

import doggytalents.common.entity.Dog;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Derived from the locked coat on the server. Never write a second rarity flag into the save. */
public final class RareBonus {
    private static final ResourceLocation ID = TrailDogs.key("rare");
    public static final int HP = 6, ATTACK = 1, ARMOR = 1;
    private static final AttributeModifier HEALTH_MOD = bonus(HP);
    private static final AttributeModifier ATTACK_MOD = bonus(ATTACK);
    private static final AttributeModifier ARMOR_MOD = bonus(ARMOR);

    private RareBonus() {}

    private static AttributeModifier bonus(int amount) {
        return new AttributeModifier(ID, amount, AttributeModifier.Operation.ADD_VALUE);
    }

    static void apply(Dog dog) {
        // During load DTN hasn't restored its visible skin yet. The saved lock is authoritative.
        Coat coat = ((Breed.Carrier)dog).traildogs$coat();
        boolean rare = coat != null && coat.tier() == 2 && Breed.of(dog) == coat.breed();
        set(dog.getAttribute(Attributes.MAX_HEALTH), HEALTH_MOD, rare);
        set(dog.getAttribute(Attributes.ATTACK_DAMAGE), ATTACK_MOD, rare);
        set(dog.getAttribute(Attributes.ARMOR), ARMOR_MOD, rare);
    }

    private static void set(AttributeInstance stat, AttributeModifier bonus, boolean active) {
        if (stat == null) return;
        var existing = stat.getModifier(ID);
        if (active) {
            if (!bonus.equals(existing)) stat.addOrUpdateTransientModifier(bonus);
        } else if (existing != null) stat.removeModifier(ID);
    }

    // MAX_HEALTH modifiers are synchronized by Minecraft. Clients see the server's decision.
    public static boolean active(Dog dog) {
        var health = dog.getAttribute(Attributes.MAX_HEALTH);
        return health != null && health.hasModifier(ID);
    }
}
