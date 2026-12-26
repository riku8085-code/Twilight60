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
    DOBERMAN("ドーベルマン", 4, 4, 1, 25, 0, "無傷の敵への初撃＋50%"),
    SHIBA("柴犬", 5, 2, 2, 16, 5, "飛び道具のダメージを40%軽減"),
    BORZOI("ボルゾイ", 6, 3, 1, 28, 0, "残りHPが半分以下の敵に追撃＋25%"),
    BEAGLE("ビーグル", 5, 1, 2, 14, 5, "攻撃したモンスターを5秒間発光させる"),
    BORDER_COLLIE("ボーダーコリー", 6, 2, 2, 21, 5, "攻撃したモンスターを3秒間減速させる"),
    HUSKY("シベリアンハスキー", 9, 3, 2, 13, 15, "凍結ダメージ無効・氷上で加速"),
    DACHSHUND("ミニチュアダックスフンド", 4, 1, 2, 12, 5, "空が見えない場所でモンスターからの被ダメージ−20%"),
    WOLFDOG("ウルフドッグ", 10, 4, 2, 17, 15, "夜間はモンスターへの与ダメージ＋20%");

    public static final String KEY = "traildogs:breed";
    public interface Carrier {
        Breed traildogs$getBreed();
        Coat traildogs$coat();
        int traildogs$traits();
        Ability traildogs$ability();
        Nature traildogs$nature();
        int traildogs$battleTick();
        void traildogs$battleTick(int value);
        long traildogs$readyAt();
        void traildogs$readyAt(long value);
        void traildogs$init(Breed value,Coat coat,int traits,Ability ability);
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
            case "shiba" -> SHIBA;
            case "borzoi" -> BORZOI;
            case "beagle" -> BEAGLE;
            case "border_collie" -> BORDER_COLLIE;
            case "husky" -> HUSKY;
            case "dachshund" -> DACHSHUND;
            case "wolfdog" -> WOLFDOG;
            default -> null;
        };
    }

    public static Breed forSkin(Dog dog) {
        var c=Coat.current(dog);
        return c==null?null:c.breed();
    }

    public static boolean isGrayGiant(Dog d) {
        return GrayCoat.HASH.equals(d.getSkinData().getHash());
    }

    public static Breed forBiome(Holder<Biome> biome) {
        return biome.unwrapKey().map(k -> SkinKeys.habitat(k.location().toString())).orElse(null);
    }

    public void assign(Dog dog, int tier) {
        assign(dog,tier,null);
    }

    void assign(Dog dog, int tier, Ability parent) {
        if (dog.level().isClientSide || of(dog) != null) return;
        boolean full = dog.getHealth() >= dog.getMaxHealth();
        Coat c=Coat.of(this,tier);
        int variation = 1+dog.getRandom().nextInt(9*5*5*5);
        Ability choice = Ability.pick(this,parent,dog.getRandom().nextInt(100));
        ((Carrier)dog).traildogs$init(this,c,variation,choice);
        dog.setDogSkinData(c.skin());
        applyStats(dog);
        if (full) dog.setHealth(dog.getMaxHealth());
    }

    // 0 is reserved for existing dogs. The four digits encode independent, bounded rolls.
    private static int variation(Dog d,int stride,int n){
        int v=((Carrier)d).traildogs$traits();
        return v<=0?0:(v-1)/stride%n-n/2;
    }
    public static int sizeOffset(Dog d){return variation(d,1,9);}
    public static int hpOffset(Dog d){return variation(d,9,5);}
    public static int speedOffset(Dog d){return variation(d,45,5);}
    public static double attackOffset(Dog d){return variation(d,225,5)*.25;}

    // Stable modifier IDs keep upgrades from stacking, without replacing DTN level/talent bonuses.
    public void applyStats(Dog dog) {
        applyStats(dog,false);
    }

    public void applyStats(Dog dog,boolean readingHealth) {
        boolean bonded=this==WOLFDOG && dog.isTame();
        // LivingEntity clamps the saved HP before TamableAnimal reads the owner.
        // Reserve only that capacity during read. The return hook sets the actual cap.
        boolean reserve=bonded || this==WOLFDOG && readingHealth;
        mod(dog, Attributes.MAX_HEALTH, hp+hpOffset(dog)+(reserve?4:0), false);
        mod(dog, Attributes.ATTACK_DAMAGE, attack+attackOffset(dog)+(bonded?2:0), false);
        mod(dog, Attributes.ARMOR, armor+(bonded?1:0), false);
        mod(dog, Attributes.MOVEMENT_SPEED, (speed+speedOffset(dog)+(bonded?3:0)) / 100.0, true);
        mod(dog, Attributes.KNOCKBACK_RESISTANCE, resistance / 100.0, false);
        RareBonus.apply(dog);
        Nature.apply(dog);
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
