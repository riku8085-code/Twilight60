package dev.traildogs;

import doggytalents.common.entity.Dog;
import doggytalents.common.entity.texture.DogSkinData;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.biome.Biome;

import java.util.Locale;

/** Server-side breed identity is distinct from the cosmetic DTN skin. */
public enum Breed {
    GOLDEN("ゴールデンレトリバー", 8, 1, 1, 7, 0, "戦闘後にゆっくり自己回復"),
    SHEPHERD("ジャーマンシェパード", 6, 3, 3, 12, 10, "モンスターへの与ダメージ＋25%"),
    SCHNAUZER("ミニチュア・シュナウザー", 4, 1, 2, 18, 0, "落下ダメージを75%軽減"),
    GIANT_SCHNAUZER("ジャイアント・シュナウザー", 4, 1, 2, 18, 0, "落下ダメージを75%軽減"),
    SAMOYED("サモエド", 10, 2, 2, 6, 10, "凍結ダメージ無効・雪上で加速"),
    TOSA("土佐犬", 16, 6, 6, -5, 50, "重い一撃と高いノックバック耐性"),
    DOBERMAN("ドーベルマン", 4, 4, 1, 25, 0, "無傷の敵への初撃＋50%");

    public static final String KEY = "traildogs:breed";
    public interface Carrier {
        Breed traildogs$getBreed();
        void traildogs$setBreed(Breed value);
    }
    private static final ResourceLocation BONUS = TrailDogs.key("breed");
    public final String nameJa, trait, id;
    public final int hp, attack, armor, speed, resistance;

    Breed(String nameJa, int hp, int attack, int armor, int speed, int resistance, String trait) {
        this.nameJa = nameJa;
        this.trait = trait;
        this.id = name().toLowerCase(Locale.ROOT);
        this.hp = hp;
        this.attack = attack;
        this.armor = armor;
        this.speed = speed;
        this.resistance = resistance;
    }

    public static Breed of(Dog dog) {
        return ((Carrier)dog).traildogs$getBreed();
    }

    public static Breed fromId(String id) {
        return switch (id) {
            case "golden" -> GOLDEN;
            case "shepherd" -> SHEPHERD;
            case "schnauzer" -> SCHNAUZER;
            case "giant_schnauzer" -> GIANT_SCHNAUZER;
            case "samoyed" -> SAMOYED;
            case "tosa" -> TOSA;
            case "doberman" -> DOBERMAN;
            default -> null;
        };
    }

    public static Breed forSkin(Dog dog) {
        if (isGrayGiant(dog)) return GIANT_SCHNAUZER;
        for (Breed b : values()) if (SkinKeys.hash(b).equals(dog.getSkinData().getHash())) return b;
        return null;
    }

    public static boolean isGrayGiant(Dog d) {
        return GrayCoat.HASH.equals(d.getSkinData().getHash());
    }

    public static Breed forBiome(Holder<Biome> biome) {
        return biome.unwrapKey().map(k -> SkinKeys.habitat(k.location().toString())).orElse(null);
    }

    public void assign(Dog dog, boolean setAppearance) {
        assign(dog,setAppearance,false);
    }

    void assign(Dog dog, boolean setAppearance, boolean gray) {
        if (dog.level().isClientSide || of(dog) != null) return;
        boolean full = dog.getHealth() >= dog.getMaxHealth();
        ((Carrier)dog).traildogs$setBreed(this);
        if (setAppearance)
            dog.setDogSkinData(new DogSkinData(gray && this==GIANT_SCHNAUZER ? GrayCoat.HASH : SkinKeys.hash(this), DogSkinData.Version.VERSION_1));
        applyStats(dog);
        if (full) dog.setHealth(dog.getMaxHealth());
    }

    // Stable modifier IDs keep upgrades from stacking, without replacing DTN level/talent bonuses.
    public void applyStats(Dog dog) {
        mod(dog, Attributes.MAX_HEALTH, hp, false);
        mod(dog, Attributes.ATTACK_DAMAGE, attack, false);
        mod(dog, Attributes.ARMOR, armor, false);
        mod(dog, Attributes.MOVEMENT_SPEED, speed / 100.0, true);
        mod(dog, Attributes.KNOCKBACK_RESISTANCE, resistance / 100.0, false);
    }

    private static void mod(Dog d, Holder<Attribute> attr, double value, boolean percent) {
        var a = d.getAttribute(attr);
        if (a == null) return;
        if (value == 0) { a.removeModifier(BONUS); return; }
        var bonus = new AttributeModifier(BONUS, value, percent
            ? AttributeModifier.Operation.ADD_MULTIPLIED_BASE : AttributeModifier.Operation.ADD_VALUE);
        if (bonus.equals(a.getModifier(BONUS))) return;
        a.addOrUpdateTransientModifier(bonus);
    }
}
