package dev.traildogs;

import doggytalents.api.feature.DogMode;
import doggytalents.common.entity.Dog;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

import java.util.Random;
import java.util.UUID;

/** The client-only Dog Moods 1.0.0 and the server use identical UUID rolls. */
public enum Nature {
    AFFECTIONATE("甘えん坊",-10,0,-10,"4ブロック離れると飼い主を追う"),
    PLAYFUL("やんちゃ",10,0,10,"敵に駆け寄り、探索中も時々走る"),
    TIMID("臆病",-10,10,0,"HPが4割以下になると飼い主の後ろに退避"),
    RELAXED("のんびり",0,-10,-10,"深追いを控え、戦闘後にひと休み"),
    LOYAL("忠実",0,10,10,"飼い主を襲ったモンスターを優先");

    private static final Nature[] ORDER=values();
    private static final ResourceLocation ID=TrailDogs.key("nature");
    public final String label,behavior,stats;
    public final int attack,speed,taken;

    Nature(String label,int attack,int speed,int taken,String behavior){
        this.label=label;
        this.attack=attack;
        this.speed=speed;
        this.taken=taken;
        this.behavior=behavior;
        this.stats=(bonus("攻撃",attack)+bonus("移動",speed)+bonus("敵からの被ダメ",taken)).trim();
    }

    private static String bonus(String name,int amount){
        return amount==0?"":name+(amount>0?"＋":"−")+Math.abs(amount)+"%  ";
    }

    public static Nature fromId(UUID id){
        long seed=id.getLeastSignificantBits() ^ Long.rotateLeft(id.getMostSignificantBits(),23);
        return ORDER[new Random(seed).nextInt(5)];
    }
    public static Nature of(Dog dog){return ((Breed.Carrier)dog).traildogs$nature();}

    public static void apply(Dog dog){
        Nature n=dog.isTame()?of(dog):null;
        set(dog,Attributes.ATTACK_DAMAGE,n==null?0:n.attack);
        set(dog,Attributes.MOVEMENT_SPEED,n==null?0:n.speed);
    }
    private static void set(Dog dog,Holder<Attribute> type,int percent){
        var attr=dog.getAttribute(type);
        if(attr==null)return;
        if(percent==0){
            if(attr.hasModifier(ID))attr.removeModifier(ID);
            return;
        }
        var modifier=new AttributeModifier(ID,percent*.01,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        if(!modifier.equals(attr.getModifier(ID)))attr.addOrUpdateTransientModifier(modifier);
    }

    // Armor is rounded down by 1.21.1. Scale hostile hits before armor, preserving existing gear.
    static void incoming(LivingIncomingDamageEvent e){
        if(!(e.getEntity() instanceof Dog d) || !d.isTame() || !d.isDoingFine()
            || !(e.getSource().getEntity() instanceof Enemy) || e.getAmount()<=0) return;
        Nature n=of(d);
        if(n!=null && n.taken!=0)e.setAmount(e.getAmount()*(100+n.taken)/100f);
    }

    static void battle(LivingDamageEvent.Post e){
        if(e.getEntity() instanceof Enemy && e.getSource().getDirectEntity() instanceof Dog d) remember(d);
        if(e.getEntity() instanceof Dog d && e.getSource().getEntity() instanceof Enemy) remember(d);
    }
    private static void remember(Dog d){
        if(of(d)==RELAXED && allowed(d)) ((Breed.Carrier)d).traildogs$battleTick(d.tickCount);
    }

    // Only free combat modes opt in. Never rewrite the owner's settings or a whistle target.
    public static boolean allowed(Dog d){
        if(!d.isTame() || Breed.of(d)==null || !d.isDoingFine() || d.isOrderedToSit()
            || d.isPassenger() || d.isVehicle() || d.isLeashed() || d.isInLove() || d.hasBone()
            || d.isOnFire() || d.isInLava() || d.isDogFlying() || !d.canUpdateDogAi())return false;
        DogMode m=d.getMode();
        if(m!=DogMode.AGGRESIVE && m!=DogMode.BERSERKER && m!=DogMode.BERSERKER_MINOR)return false;
        if(d.dogAttackManager.hasTaticalTarget() || d.dogAi.getActiveAction().isPresent()
            || d.getDogSitOverridePos().isPresent())return false;
        if(d.isDogLowHealth() && d.getLowHealthStrategy()!=Dog.LowHealthStrategy.NONE)return false;
        var owner=d.getOwner();
        return owner!=null && owner.isAlive() && !owner.isSpectator() && owner.level()==d.level();
    }

    public static boolean free(Dog d){
        return !d.isInSittingPose() && !d.isDogResting() && allowed(d);
    }
}
