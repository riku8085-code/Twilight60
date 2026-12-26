package dev.traildogs;

import doggytalents.common.entity.Dog;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.Locale;
import java.util.UUID;
import static dev.traildogs.Breed.*;

/** One passive per registered breed dog. The persistent id and visual rarity are independent. */
public enum Ability {
    RIVER(GOLDEN,0,"水辺の守り","水中や雨の中で被ダメージ−25%"),
    COMPANION(GOLDEN,1,"寄り添い","飼い主の6ブロック以内で被ダメージ−12%"),
    SECOND_WIND(GOLDEN,2,"息継ぎ","HP半分以下で攻撃が当たると自分のHPを4回復",20),

    WATCH(SHEPHERD,0,"警戒吠え","無傷の敵に移動速度低下Ⅰを3秒"),
    BODYGUARD(SHEPHERD,1,"護衛本能","飼い主を狙う敵への攻撃＋20%"),
    SUPPRESS(SHEPHERD,2,"制圧","攻撃した敵に弱体化Ⅰを5秒",8),

    NIMBLE(SCHNAUZER,0,"小回り","近接攻撃の被ダメージ−15%"),
    PEST_HUNTER(SCHNAUZER,1,"虫追い","虫への攻撃＋30%"),
    DODGE(SCHNAUZER,2,"逃げ足","被弾後に移動速度上昇Ⅱを5秒",12),

    GUARD_COAT(GIANT_SCHNAUZER,0,"剛毛","飛び道具の被ダメージ−25%"),
    STANCE(GIANT_SCHNAUZER,1,"構え","HPが半分を超えていると被ダメージ−12%"),
    FORTRESS(GIANT_SCHNAUZER,2,"鉄壁","HPが3分の1以下で被ダメージ−35%"),

    SNOW_FANG(SAMOYED,0,"雪の牙","雪の上で攻撃＋20%"),
    FLUFF(SAMOYED,1,"ふかふか","濡れていないとき近接攻撃の被ダメージ−15%"),
    WINTER_COAT(SAMOYED,2,"冬ごもり","被弾後にHP半分以下なら耐性Ⅰを6秒",24),

    FIGHTING_SPIRIT(TOSA,0,"闘志","HP半分以下で攻撃＋20%"),
    GIANT_KILLER(TOSA,1,"大物狙い","最大HP40以上の敵への攻撃＋15%"),
    LAST_STAND(TOSA,2,"土俵際","HPが3分の1以下で攻撃＋25%・被ダメージ−20%"),

    NIGHT_WATCH(DOBERMAN,0,"夜警","夜間の攻撃＋15%"),
    PURSUIT(DOBERMAN,1,"追い込み","HPが3分の1以下の敵への攻撃＋20%"),
    AMBUSH(DOBERMAN,2,"不意打ち","無傷の敵に弱体化Ⅱを3秒"),

    GRIT(SHIBA,0,"負けず嫌い","直前に自分を傷つけた敵への攻撃＋20%"),
    HOMING(SHIBA,1,"帰巣本能","飼い主から8ブロック以上離れると被ダメージ−18%"),
    INSTINCT(SHIBA,2,"野生の勘","HP満タンなら被ダメージ−50%"),

    VANGUARD(BORZOI,0,"先駆け","無傷の敵への攻撃＋15%"),
    LONG_STRIDE(BORZOI,1,"長い脚","攻撃が当たると移動速度上昇Ⅰを6秒",10),
    WIND_RUNNER(BORZOI,2,"風切り","HPが8割以上で攻撃＋20%"),

    TRACK(BEAGLE,0,"追跡","発光している敵への攻撃＋15%"),
    SCENT(BEAGLE,1,"嗅ぎ分け","自分を傷つけた敵を6秒間発光させる"),
    FIND_WEAKNESS(BEAGLE,2,"弱点探し","発光中の敵を攻撃すると弱体化Ⅰを4秒"),

    HERD(BORDER_COLLIE,0,"追い立て","移動速度低下中の敵への攻撃＋15%"),
    OUTFLANK(BORDER_COLLIE,1,"先回り","移動速度低下中の敵からの被ダメージ−20%"),
    SIGNAL(BORDER_COLLIE,2,"群れの合図","攻撃した敵を6秒間発光させる"),

    ICE_FANG(HUSKY,0,"氷の牙","氷の上で攻撃＋25%"),
    PACK(HUSKY,1,"群れの絆","8ブロック以内に同じ飼い主の専用犬がいると攻撃＋15%"),
    BLIZZARD(HUSKY,2,"吹雪","攻撃した敵に移動速度低下Ⅱを4秒",10),

    BURROW_HUNTER(DACHSHUND,0,"穴ぐらの猟師","海面より低い場所で攻撃＋20%"),
    HEEL_NIP(DACHSHUND,1,"足首狙い","攻撃した敵に移動速度低下Ⅰを2秒",4),
    SNAP_BACK(DACHSHUND,2,"小さな反撃","自分を傷つけた敵に弱体化Ⅱを3秒",12),

    BLOOD_TRAIL(WOLFDOG,0,"血の匂い","傷を負った敵への攻撃＋12%"),
    MOON_GUARD(WOLFDOG,1,"月夜の守り","夜間は被ダメージ−15%"),
    PACK_HOWL(WOLFDOG,2,"群れの遠吠え","攻撃が当たると自分と周囲8ブロックの同じ飼い主の専用犬に耐性Ⅰを4秒",24);

    public static final String KEY="traildogs:ability", READY="traildogs:ability_ready";
    private static final Ability[] ALL=values();
    private static final Ability[][] POOL=new Ability[Breed.values().length][3];
    static {
        for (Ability a : ALL) {
            Ability[] row=POOL[a.breed.ordinal()];
            if (row[a.slot]!=null) throw new IllegalStateException(a.id);
            row[a.slot]=a;
        }
    }
    public final Breed breed;
    public final int slot, cooldown;
    public final String nameJa, description, id;

    Ability(Breed breed,int slot,String name,String effect){this(breed,slot,name,effect,0);}
    Ability(Breed breed,int slot,String name,String effect,int seconds){
        this.breed=breed;
        this.slot=slot;
        this.nameJa=name;
        this.cooldown=seconds;
        this.description=effect+(seconds>0?"（再発動まで"+seconds+"秒）":"");
        this.id=name().toLowerCase(Locale.ROOT);
    }

    public static Ability of(Dog dog){return ((Carrier)dog).traildogs$ability();}
    public static Ability fromWire(int n){return n>0 && n<=ALL.length ? ALL[n-1] : null;}
    public static Ability pick(Breed breed,Ability parent,int n){
        if (breed==null) return null;
        Ability[] pool=POOL[breed.ordinal()];
        if (parent==null || parent.breed!=breed) return pool[n<45?0:n<90?1:2];
        if (parent.slot==2) return pool[n<20?0:n<40?1:2];
        return n<60?parent:n<90?pool[1-parent.slot]:pool[2];
    }

    // Legacy dogs get a stable roll without touching their IVs or consuming the world RNG.
    public static Ability restore(Breed breed,String id,UUID uuid){
        if (breed==null) return null;
        for (var a:POOL[breed.ordinal()]) if (a!=null && a.id.equals(id)) return a;
        return pick(breed,null,Math.floorMod(uuid.hashCode(),100));
    }

    public MutableComponent label(){
        return Component.literal((slot==2?"隠れ特性  ":"特性  ")+nameJa)
            .withStyle(slot==2 ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.AQUA);
    }
}
