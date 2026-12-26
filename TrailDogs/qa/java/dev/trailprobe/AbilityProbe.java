package dev.trailprobe;

import dev.traildogs.*;
import doggytalents.DoggyEntityTypes;
import doggytalents.common.entity.Dog;
import doggytalents.common.storage.DogRespawnStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.*;
import java.util.*;
import static net.minecraft.world.effect.MobEffects.*;

final class AbilityProbe {
    private static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
    private static void log(String msg){System.out.println("TRAIL_TEST "+msg);}
    static void give(Dog dog,Ability a){
        var tag=dog.saveWithoutId(new CompoundTag());
        tag.putString(Ability.KEY,a.id);
        tag.remove(Ability.READY);
        dog.load(tag);
        check(Ability.of(dog)==a,"fixture "+a);
    }
    private static Dog newDog(ServerLevel l){return DoggyEntityTypes.DOG.get().create(l);}
    private static Dog fixture(ServerLevel l,ServerPlayer p,BlockPos at,Ability a){
        Dog d=newDog(l);
        a.breed.assign(d,0);
        d.tame(p);
        d.setAge(0);
        d.setOrderedToSit(false);
        d.moveTo(at.getX()+.5,at.getY(),at.getZ()+.5,0,0);
        give(d,a);
        d.setHealth(d.getMaxHealth());
        return d;
    }
    private static float damage(LivingEntity target,DamageSource source){
        var event=new LivingIncomingDamageEvent(target,new DamageContainer(source,8));
        NeoForge.EVENT_BUS.post(event);
        return event.isCanceled()?0:event.getAmount();
    }
    private static void factor(LivingEntity target,DamageSource source,double expected){
        double value=damage(target,source);
        if(target instanceof Dog dog && dog.isTame() && Nature.of(dog)!=null
                && source.getEntity() instanceof net.minecraft.world.entity.monster.Enemy)
            expected*=1+Nature.of(dog).taken*.01;
        check(Math.abs(value-expected*8)<.002, "damage "+value+" expected "+8*expected);
    }
    private static void land(LivingEntity target,DamageSource source){
        target.invulnerableTime=0;
        check(target.hurt(source,3f),"hit rejected "+target);
    }
    private static void effect(LivingEntity target,net.minecraft.core.Holder<MobEffect> kind,int seconds,int amplifier){
        var e=target.getEffect(kind);
        check(e!=null && e.getDuration()==seconds*20 && e.getAmplifier()==amplifier,kind+" actual "+e);
    }
    private static void chances(Breed breed,Ability parent,int... expected){
        int[] c=new int[3];
        for(int i=0;i<100;i++){
            var a=Ability.pick(breed,parent,i);
            check(a.breed==breed,"wrong pool");
            c[a.slot]++;
        }
        check(Arrays.equals(c,expected),breed+" "+parent+" distribution "+Arrays.toString(c));
    }
    static void test(ServerLevel l, ServerPlayer p,BlockPos mid){
        BlockPos at=mid.offset(0,0,4);
        var type=DoggyEntityTypes.DOG.get();
        check(Ability.values().length==42 && Breed.values().length==14,"roster");
        var found=new HashSet<String>();
        for(Breed b:Breed.values()){
            chances(b,null,45,45,10);
            chances(b,Ability.pick(b,null,0),60,30,10);
            chances(b,Ability.pick(b,null,50),30,60,10);
            chances(b,Ability.pick(b,null,99),20,20,60);
        }
        for(Ability a:Ability.values()){
            check(found.add(a.nameJa),"name "+a);
            for(int coat=0;coat<3;coat++){
                var d=newDog(l);a.breed.assign(d,coat);give(d,a);
                check(!d.isTame() && RareBonus.active(d)==(coat==2),"color lock "+a);
                CompoundTag tag=d.saveWithoutId(new CompoundTag());
                check(a.id.equals(tag.getString(Ability.KEY)),"missing id");
                var copy=newDog(l);copy.load(tag);
                check(Ability.of(copy)==a,"copy "+a);
                // Simulate an installed 1.4.1 dog without an ability, hurt before updating.
                tag.remove(Ability.KEY);tag.putFloat("Health",6);
                copy.load(tag); var choice=Ability.of(copy);
                var clone=newDog(l);clone.load(tag);
                check(choice!=null && choice.breed==a.breed && choice==Ability.of(clone),"legacy stability "+a);
                check(copy.getHealth()==6 && copy.getMaxHealth()==d.getMaxHealth() && Coat.current(copy)==Coat.current(d)
                    && ((Breed.Carrier)copy).traildogs$traits()==((Breed.Carrier)d).traildogs$traits(),"legacy stats "+a);
                tag.putString(Ability.KEY,a.breed==Breed.HUSKY?Ability.TRACK.id:Ability.PACK.id);
                clone.load(tag);
                check(Ability.of(clone)==choice,"foreign passive "+a);
            }
        }
        var plain=newDog(l);var invalid=plain.saveWithoutId(new CompoundTag());
        invalid.putString(Ability.KEY,Ability.BLIZZARD.id);invalid.putLong(Ability.READY,99999);
        plain.load(invalid);plain.tame(p);
        check(Ability.of(plain)==null && !plain.saveWithoutId(new CompoundTag()).contains(Ability.KEY),"ordinary injected tag");
        var dad=fixture(l,p,at,Ability.BLIZZARD);var mom=fixture(l,p,at,Ability.SUPPRESS);
        for(int i=0;i<40;i++){
            var pup=type.create(l);
            NeoForge.EVENT_BUS.post(new BabyEntitySpawnEvent(dad,mom,pup));
            var breed=Breed.of(pup);
            check((breed==Breed.HUSKY||breed==Breed.SHEPHERD) && Ability.of(pup).breed==breed,"cross");
        }
        log("14 pools, 126 ability/coat combinations, 45/45/10 and breeding weights, legacy IDs and exclusion OK");
        var hostile=EntityType.ZOMBIE.create(l);
        var wild=newDog(l);Breed.SHIBA.assign(wild,0);give(wild,Ability.INSTINCT);
        factor(wild,l.damageSources().mobAttack(hostile),1);
        wild.tame(p);wild.setHealth(wild.getMaxHealth());
        var playerHit=l.damageSources().playerAttack(p);
        check(damage(wild,playerHit)==damage(plain,playerHit),"owner protection changed");
        var cow=EntityType.COW.create(l);var active=fixture(l,p,at,Ability.BLIZZARD);
        land(cow,l.damageSources().mobAttack(active));
        check(!cow.hasEffect(MOVEMENT_SLOWDOWN) && ((Breed.Carrier)active).traildogs$readyAt()==0,"passive target");
        var failures=new ArrayList<String>();
        for(Ability a:Ability.values()) {
            Dog d=fixture(l,p,at,a);
            var z=EntityType.ZOMBIE.create(l);
            z.setHealth(z.getMaxHealth());
            var attack=l.damageSources().mobAttack(d);
            var incoming=l.damageSources().mobAttack(z);
            try {
                run(l,p,at,a,d,z,attack,incoming);
                if(a.cooldown>0) {
                    long next=l.getGameTime()+20L*a.cooldown;
                    check(((Breed.Carrier)d).traildogs$readyAt()==next,"cooldown "+a);
                    var copy=newDog(l);copy.load(d.saveWithoutId(new CompoundTag()));
                    check(((Breed.Carrier)copy).traildogs$readyAt()==next,"persist "+a);
                }
            } catch(Throwable t) {
                failures.add(a+" "+t);
                log("effect test "+a+" "+t);
                t.printStackTrace();
            }
        }
        check(failures.isEmpty(),failures.toString());
        log("42 passive effects, conditions, cooldowns, PvP, passive mob and untamed guards OK");
        var test=fixture(l,p,at,Ability.BLIZZARD);
        var hit=l.damageSources().mobAttack(test);
        land(EntityType.ZOMBIE.create(l),hit);
        var z2=EntityType.ZOMBIE.create(l);
        land(z2,hit);
        check(!z2.hasEffect(MOVEMENT_SLOWDOWN),"cooldown ignored");
        var revived=DogRespawnStorage.get(l).putData(test).respawn(l,p,mid.offset(10,0,-2));
        check(Ability.of(revived)==Ability.BLIZZARD && ((Breed.Carrier)revived).traildogs$readyAt()==l.getGameTime()+200,"revival");
        ((Breed.Carrier)revived).traildogs$readyAt(l.getGameTime());
        land(z2,l.damageSources().mobAttack(revived));effect(z2,MOVEMENT_SLOWDOWN,4,1);
        revived.discard();
        log("DTN ability revival, cooldown lock and ready boundary OK");
    }

    private static void run(ServerLevel l,ServerPlayer p,BlockPos at,Ability a,Dog d,Zombie z,DamageSource attack,DamageSource incoming) throws Exception{
        var ds=l.damageSources();var floor=at.below();
        switch(a) {
            case RIVER -> {
                factor(d,incoming,1);
                var original=l.getBlockState(at);
                try {
                    l.setBlockAndUpdate(at,Blocks.WATER.defaultBlockState());
                    var m=Entity.class.getDeclaredMethod("updateInWaterStateAndDoFluidPushing");
                    m.setAccessible(true);m.invoke(d);
                    check(d.isInWater(),"water fixture");factor(d,incoming,.75);
                } finally {l.setBlockAndUpdate(at,original);}
            }
            case COMPANION -> {factor(d,incoming,.88);d.setPos(p.getX()+10,p.getY(),p.getZ());factor(d,incoming,1);}
            case SECOND_WIND -> {
                d.setHealth(10);land(z,attack);check(d.getHealth()==14,"self heal");
                land(z,attack);check(d.getHealth()==14,"second heal");
            }
            case WATCH -> {
                land(z,attack);effect(z,MOVEMENT_SLOWDOWN,3,0);
                z.removeEffect(MOVEMENT_SLOWDOWN);land(z,attack);check(!z.hasEffect(MOVEMENT_SLOWDOWN),"only first");
            }
            case BODYGUARD -> {factor(z,attack,1.25);z.setTarget(p);factor(z,attack,1.5);}
            case SUPPRESS -> {land(z,attack);effect(z,WEAKNESS,5,0);}
            case NIMBLE -> factor(d,incoming,.85);
            case PEST_HUNTER -> {factor(z,attack,1);factor(EntityType.SPIDER.create(l),attack,1.3);}
            case DODGE -> {land(d,incoming);effect(d,MOVEMENT_SPEED,5,1);}
            case GUARD_COAT -> {factor(d,incoming,1);factor(d,ds.arrow(EntityType.ARROW.create(l),z),.75);}
            case STANCE -> {factor(d,incoming,.88);d.setHealth(10);factor(d,incoming,1);}
            case FORTRESS -> {factor(d,incoming,1);d.setHealth(10);factor(d,incoming,.65);}
            case SNOW_FANG,ICE_FANG -> {
                factor(z,attack,1);
                var old=l.getBlockState(floor);
                try {
                    l.setBlockAndUpdate(floor,(a==Ability.SNOW_FANG?Blocks.SNOW_BLOCK:Blocks.BLUE_ICE).defaultBlockState());
                    factor(z,attack,a==Ability.SNOW_FANG?1.2:1.25);
                } finally {l.setBlockAndUpdate(floor,old);}
            }
            case FLUFF -> {factor(d,incoming,.85);factor(d,ds.arrow(EntityType.ARROW.create(l),z),1);}
            case WINTER_COAT -> {d.setHealth(14);land(d,incoming);effect(d,DAMAGE_RESISTANCE,6,0);}
            case FIGHTING_SPIRIT -> {factor(z,attack,1);d.setHealth(10);factor(z,attack,1.2);}
            case GIANT_KILLER -> {factor(z,attack,1);factor(EntityType.RAVAGER.create(l),attack,1.15);}
            case LAST_STAND -> {factor(z,attack,1);factor(d,incoming,1);d.setHealth(12);factor(z,attack,1.25);factor(d,incoming,.8);}
            case NIGHT_WATCH -> {
                long time=l.getDayTime();
                z.setHealth(6);
                try {
                    l.updateSkyBrightness();factor(z,attack,1);
                    l.setDayTime(18000);l.updateSkyBrightness();factor(z,attack,1.15);
                } finally {l.setDayTime(time);l.updateSkyBrightness();}
            }
            case PURSUIT -> {factor(z,attack,1.5);z.setHealth(2);factor(z,attack,1.2);}
            case AMBUSH -> {land(z,attack);effect(z,WEAKNESS,3,1);z.removeEffect(WEAKNESS);land(z,attack);check(!z.hasEffect(WEAKNESS),"first hit");}
            case GRIT -> {factor(z,attack,1);d.setLastHurtByMob(z);factor(z,attack,1.2);}
            case HOMING -> {factor(d,incoming,1);d.setPos(p.getX()+10,p.getY(),p.getZ());factor(d,incoming,.82);}
            case INSTINCT -> {factor(d,incoming,.5);d.setHealth(10);factor(d,incoming,1);}
            case VANGUARD -> {factor(z,attack,1.15);z.setHealth(z.getMaxHealth()*.75f);factor(z,attack,1);}
            case LONG_STRIDE -> {land(z,attack);effect(d,MOVEMENT_SPEED,6,0);}
            case WIND_RUNNER -> {factor(z,attack,1.2);d.setHealth(10);factor(z,attack,1);}
            case TRACK -> {factor(z,attack,1);land(z,attack);factor(z,attack,1.15);}
            case SCENT -> {land(d,incoming);effect(z,GLOWING,6,0);}
            case FIND_WEAKNESS -> {
                land(z,attack);check(!z.hasEffect(WEAKNESS),"prior marks only");land(z,attack);effect(z,WEAKNESS,4,0);
            }
            case HERD -> {factor(z,attack,1);land(z,attack);factor(z,attack,1.15);}
            case OUTFLANK -> {factor(d,incoming,1);land(z,attack);factor(d,incoming,.8);}
            case SIGNAL -> {land(z,attack);effect(z,GLOWING,6,0);effect(z,MOVEMENT_SLOWDOWN,3,0);}
            case PACK -> {
                factor(z,attack,1.15);
                d.setPos(at.getX(),at.getY()+15,at.getZ());factor(z,attack,1);
                Dog plain=newDog(l);plain.tame(p);plain.setPos(d.position());
                check(l.addFreshEntity(plain),"plain dog test");
                try {factor(z,attack,1);}finally{plain.discard();}
            }
            case BLIZZARD -> {land(z,attack);effect(z,MOVEMENT_SLOWDOWN,4,1);}
            case BURROW_HUNTER -> {
                factor(d,incoming,1);
                // A newly placed roof has no skylight update in the same server tick.
                // Open a pocket deep under the existing terrain and restore it afterwards.
                var cave=at.atY(l.getMinBuildHeight()+20);
                var low=l.getBlockState(cave);var high=l.getBlockState(cave.above());
                try {
                    l.setBlockAndUpdate(cave,Blocks.AIR.defaultBlockState());
                    l.setBlockAndUpdate(cave.above(),Blocks.AIR.defaultBlockState());
                    d.setPos(d.getX(),cave.getY(),d.getZ());
                    check(!l.canSeeSky(d.blockPosition()),"sheltered dog");
                    factor(d,incoming,.8);
                    factor(d,ds.fall(),1);
                } finally {
                    d.setPos(d.getX(),at.getY(),d.getZ());
                    l.setBlockAndUpdate(cave,low);l.setBlockAndUpdate(cave.above(),high);
                }
                factor(d,incoming,1);
                d.setPos(d.getX(),l.getSeaLevel(),d.getZ());factor(z,attack,1);
                d.setPos(d.getX(),l.getSeaLevel()-1,d.getZ());factor(z,attack,1.2);
            }
            case HEEL_NIP -> {land(z,attack);effect(z,MOVEMENT_SLOWDOWN,2,0);}
            case SNAP_BACK -> {land(d,incoming);effect(z,WEAKNESS,3,1);}
            case BLOOD_TRAIL -> {factor(z,attack,1);z.setHealth(z.getMaxHealth()-1);factor(z,attack,1.12);}
            case MOON_GUARD -> {
                long day=l.getDayTime();
                try {
                    l.updateSkyBrightness();factor(z,attack,1);factor(d,incoming,1);
                    l.setDayTime(18000);l.updateSkyBrightness();
                    factor(z,attack,1.2);factor(d,incoming,.85);
                    factor(EntityType.COW.create(l),attack,1);
                } finally {l.setDayTime(day);l.updateSkyBrightness();}
            }
            case PACK_HOWL -> {
                d.setPos(d.getX(),d.getY()+18,d.getZ());
                var ally=fixture(l,p,at.above(18).east(8),Ability.HEEL_NIP);
                var far=fixture(l,p,at.above(18).east(9),Ability.HEEL_NIP);
                // DTN protects existing ownership. Assign a separate owner from the outset.
                var stranger=newDog(l);
                Breed.DACHSHUND.assign(stranger,0);
                stranger.setOwnerUUID(UUID.randomUUID());stranger.setTame(true,true);
                stranger.setPos(d.getX()-2,d.getY(),d.getZ());
                check(stranger.isTame() && !d.getOwnerUUID().equals(stranger.getOwnerUUID()),"independent owner");
                var plain=newDog(l);plain.tame(p);plain.setPos(d.position());
                var group=List.of(ally,far,stranger,plain);
                try {
                    for(Dog member:group)check(l.addFreshEntity(member),"group fixture");
                    land(z,attack);
                    effect(d,DAMAGE_RESISTANCE,4,0);effect(ally,DAMAGE_RESISTANCE,4,0);
                    for(Dog excluded:List.of(far,stranger,plain))check(!excluded.hasEffect(DAMAGE_RESISTANCE),"pack exclusion");
                    ally.removeEffect(DAMAGE_RESISTANCE);
                    land(z,attack);check(!ally.hasEffect(DAMAGE_RESISTANCE),"howl cooldown");
                } finally {for(Dog member:group)member.discard();}
            }
        }
    }
}
