package dev.trailprobe;

import dev.dogmoods.Temperament;
import dev.traildogs.*;
import doggytalents.DoggyEntityTypes;
import doggytalents.api.anim.DogAnimation;
import doggytalents.api.feature.DogMode;
import doggytalents.common.entity.Dog;
import doggytalents.common.entity.ai.*;
import doggytalents.common.storage.DogRespawnStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import java.util.*;

final class NatureProbe {
    private static final ResourceLocation KEY=ResourceLocation.fromNamespaceAndPath("traildogs","nature");
    private static final Random SEED=new Random(58862104);
    private static void check(boolean b,String s){if(!b)throw new AssertionError(s);}
    private static void log(String msg){System.out.println("TRAIL_TEST "+msg);}
    private static void same(double a,double b,String why){
        check(Math.abs(a-b)<.0001,why+" "+a+" expected "+b);
    }
    private static Dog fresh(ServerLevel l,Nature n){
        var dog=DoggyEntityTypes.DOG.get().create(l);
        do {dog.setUUID(new UUID(SEED.nextLong(),SEED.nextLong()));}
        while (!Temperament.of(dog.getUUID()).name().equals(n.name()));
        return dog;
    }
    private static int[] reference(Nature n){
        return switch(n){
            case AFFECTIONATE -> new int[]{-10,0,-10};
            case PLAYFUL -> new int[]{10,0,10};
            case TIMID -> new int[]{-10,10,0};
            case RELAXED -> new int[]{0,-10,-10};
            case LOYAL -> new int[]{0,10,10};
        };
    }
    private static void modifiers(Dog d,Nature n){
        int[] expected=n==null?new int[3]:reference(n);
        var atk=d.getAttribute(Attributes.ATTACK_DAMAGE);
        var spd=d.getAttribute(Attributes.MOVEMENT_SPEED);
        var aa=atk.getModifier(KEY);var ss=spd.getModifier(KEY);
        same(aa==null?0:aa.amount(),expected[0]*.01,"atk "+n);
        same(ss==null?0:ss.amount(),expected[1]*.01,"speed "+n);
        if(aa!=null)check(aa.operation()==AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,"attack op");
        if(ss!=null)check(ss.operation()==AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,"speed op");
    }
    private static float received(Dog d,LivingEntity attacker){
        var e=new LivingIncomingDamageEvent(d,new DamageContainer(d.damageSources().mobAttack(attacker),10f));
        NeoForge.EVENT_BUS.post(e);
        check(!e.isCanceled(),"incoming canceled");return e.getAmount();
    }
    static void test(ServerLevel l,ServerPlayer owner,BlockPos mid,Dog ordinary,Dog mixed){
        try {
            check(Nature.of(ordinary)==null && Nature.of(mixed)==null,"wolf got mood bonuses");
            modifiers(ordinary,null);modifiers(mixed,null);
            var z=EntityType.ZOMBIE.create(l);
            for(Breed b:Breed.values())for(Nature n:Nature.values()){
                Dog d=fresh(l,n);b.assign(d,(b.ordinal()+n.ordinal())%3);d.setAge(0);
                check(Nature.of(d)==n && n.label.equals(Temperament.of(d.getUUID()).label),"Dog Moods "+b);
                modifiers(d,null);
                if(b==Breed.TOSA) {
                    AbilityProbe.give(d,Ability.FIGHTING_SPIRIT);
                    same(received(d,z),10,"wild");
                }
                d.tame(owner);modifiers(d,n);
                if(b==Breed.TOSA)same(received(d,z),10+reference(n)[2]/10.0,"defence "+n);
                double hp=d.getMaxHealth(),atk=d.getAttributeValue(Attributes.ATTACK_DAMAGE),speed=d.getAttributeValue(Attributes.MOVEMENT_SPEED);
                b.applyStats(d);b.applyStats(d);
                same(d.getAttributeValue(Attributes.ATTACK_DAMAGE),atk,"stack atk");
                same(d.getAttributeValue(Attributes.MOVEMENT_SPEED),speed,"stack speed");
                var tag=d.saveWithoutId(new CompoundTag());tag.putFloat("Health",9);
                var copy=DoggyEntityTypes.DOG.get().create(l);copy.load(tag);
                check(Nature.of(copy)==n && copy.getUUID().equals(d.getUUID()) && Ability.of(copy)==Ability.of(d)
                    && Coat.current(copy)==Coat.current(d) && Breed.of(copy)==b,"persist "+n);
                modifiers(copy,n);same(copy.getHealth(),9,"wounds");same(copy.getMaxHealth(),hp,"HP");
                same(copy.getAttributeValue(Attributes.ATTACK_DAMAGE),atk,"reload atk");
                same(copy.getAttributeValue(Attributes.MOVEMENT_SPEED),speed,"reload speed");
                if(b==Breed.TOSA) {
                    var revived=DogRespawnStorage.get(l).putData(d).respawn(l,owner,mid.offset(9,0,2));
                    check(revived.getUUID().equals(d.getUUID()) && Nature.of(revived)==n,"revival "+n);
                    modifiers(revived,n);revived.discard();
                }
                copy.setTame(false,true);modifiers(copy,null);
            }
            log("60 breed and personality combinations match Dog Moods, 5 revival, stat stacking, wounds, wild and ordinary dogs OK");
            var errors=new ArrayList<String>();
            for(Nature n:Nature.values())try{exercise(l,owner,n);}
            catch(Throwable failure){log("AI failed "+n+" "+failure);errors.add(n+" "+failure);failure.printStackTrace();}
            check(errors.isEmpty(),"AI "+errors);
            log("All 5 DTN behaviors, sit, docile, tactical, guard, patrol, wandering, hazard and low health priority OK");
        }catch(Exception ex){throw new RuntimeException(ex);}
    }
    @SuppressWarnings("unchecked")
    private static List<WrappedGoal> list(Dog d,String key) throws Exception {
        var field=DogAiManager.class.getDeclaredField(key);field.setAccessible(true);
        return (List<WrappedGoal>)field.get(d.dogAi);
    }
    private static <T> T get(Dog d,Class<T> cls) throws Exception {
        return list(d,"goals").stream().map(WrappedGoal::getGoal).filter(cls::isInstance).map(cls::cast).findFirst().orElseThrow();
    }
    private static double limit(Dog d) throws Exception {
        var m=DogMeleeAttackGoal.class.getDeclaredMethod("getMaxDistanceAwayFromOwner");
        m.setAccessible(true);return (double)m.invoke(get(d,DogMeleeAttackGoal.class));
    }
    private static void exercise(ServerLevel l,ServerPlayer p,Nature n) throws Exception {
        Dog d;
        do{d=fresh(l,n);}while((l.getServer().getTickCount()+d.getId())%2!=0);
        Breed.GOLDEN.assign(d,0);d.tame(p);d.setHealth(d.getMaxHealth());
        d.moveTo(p.getX()+4.5,p.getY(),p.getZ(),90,0);
        d.setOrderedToSit(false);d.setInSittingPose(false);d.setOnGround(true);
        d.setAge(0);d.setAnim(DogAnimation.NONE);d.setMode(DogMode.AGGRESIVE);
        d.setCombatReturnStrategy(Dog.CombatReturnStrategy.STANDARD);
        d.tickCount=410;
        check(l.addFreshEntity(d),"AI fixture");
        try{
            var z=EntityType.ZOMBIE.create(l);z.setPos(p.getX()+9,p.getY(),p.getZ());
            var f=get(d,DogFollowOwnerGoal.class);
            ((NatureGoals.Host)d.dogAi).traildogs$attach(d,n);
            var mine=new ArrayList<WrappedGoal>();
            for(String key:List.of("goals","targetGoals"))for(var w:list(d,key))
                if(w.getGoal().getClass().getEnclosingClass()==NatureGoals.class)mine.add(w);
            check(mine.size()==(n==Nature.AFFECTIONATE?0:1),"unique AI adapter "+mine.size());
            for(var mode:DogMode.values()){
                if(mode==DogMode.INJURED)continue;
                d.setMode(mode);
                boolean expected=mode==DogMode.AGGRESIVE||mode==DogMode.BERSERKER||mode==DogMode.BERSERKER_MINOR;
                check(Nature.free(d)==expected,"mode "+mode+" free "+Nature.free(d));
                if(!expected){
                    same(f.getMinStartDistanceSq(),100,"follow override "+mode);
                    same(limit(d),400,"chase override "+mode);
                    for(var w:mine)check(!w.canUse(),"goal in "+mode);
                }
            }
            d.setMode(DogMode.AGGRESIVE);d.setOrderedToSit(true);
            d.getRandom().setSeed(40071);
            check(!Nature.free(d),"sit");same(f.getMinStartDistanceSq(),100,"sit follow");
            d.setOrderedToSit(false);d.setInSittingPose(false);d.setAnim(DogAnimation.NONE);
            d.setRemainingFireTicks(10);check(!Nature.free(d),"fire");d.clearFire();
            d.setLowHealthStrategy(Dog.LowHealthStrategy.RUN_AWAY);d.setHealth(4);
            check(!Nature.free(d),"critical priority");d.setHealth(d.getMaxHealth());
            check(Nature.free(d),"not ready for test");
            d.setCombatReturnStrategy(Dog.CombatReturnStrategy.FAR);same(limit(d),1024,"long return");
            d.setCombatReturnStrategy(Dog.CombatReturnStrategy.STANDARD);
            switch(n){
                case AFFECTIONATE -> {
                    same(f.getMinStartDistanceSq(),16,"close");
                    same(limit(d),64,"chase");
                    check(f.canUse(),"early follow");
                    d.aiStep();
                    check(d.isDogFollowingSomeone(),"follow not started");
                }
                case PLAYFUL -> {
                    var roam=get(d,NatureGoals.Roam.class);
                    // DTN locks its navigator except during Dog.aiStep().
                    for(int i=0;i<8 && !mine.getFirst().isRunning();i++){
                        d.tickCount+=220;d.setOnGround(true);d.aiStep();
                    }
                    check(mine.getFirst().isRunning(),"roam path");
                    check(!d.getNavigation().isDone(),"no roam");d.setMode(DogMode.DOCILE);
                    check(!roam.canContinueToUse(),"roam ignored docile");d.aiStep();
                    d.setMode(DogMode.AGGRESIVE);d.setTarget(z);
                    var chase=get(d,DogMeleeAttackGoal.class);
                    d.setOnGround(true);d.aiStep();
                    check(d.dogAttackManager.attacking,"no chase");
                    var field=PathNavigation.class.getDeclaredField("speedModifier");field.setAccessible(true);
                    var speed=DogMeleeAttackGoal.class.getDeclaredField("speedModifier");speed.setAccessible(true);
                    same(field.getDouble(d.getNavigation()),speed.getDouble(chase)*1.15,"rush");
                }
                case TIMID -> {
                    var r=get(d,NatureGoals.Retreat.class);
                    d.setTarget(z);
                    check(!r.canUse(),"healthy fled");
                    d.setHealth(15);
                    check(r.canUse(),"did not flee");
                    d.aiStep();
                    var pos=d.getNavigation().getTargetPos();
                    check(mine.getFirst().isRunning() && pos!=null && pos.getX()<p.getX(),"behind owner "+pos);
                    d.setOrderedToSit(true);check(!r.canContinueToUse(),"sit ignored while retreating");
                    d.aiStep();check(!mine.getFirst().isRunning() && d.isOrderedToSit(),"sit lost");
                }
                case RELAXED -> {
                    same(limit(d),100,"short chase");
                    var r=get(d,NatureGoals.Rest.class);
                    check(!r.canUse(),"nap without combat");
                    check(z.hurt(l.damageSources().mobAttack(d),2),"combat");
                    check(!r.canUse(),"rest too soon");
                    d.tickCount+=41;
                    check(r.canUse(),"rest conditions");
                    d.aiStep();
                    check(mine.getFirst().isRunning() && d.isDogResting() && !d.isOrderedToSit(),"rest not running");
                    d.setTarget(z);check(!r.canContinueToUse(),"did not wake");
                    d.aiStep();
                    check(!d.isDogResting() && !d.isInSittingPose(),"still sleeping");
                }
                case LOYAL -> {
                    var other=EntityType.ZOMBIE.create(l);other.setPos(p.getX()+3,p.getY(),p.getZ());
                    d.setTarget(other);
                    p.setLastHurtByMob(z);
                    check(mine.getFirst().canUse(),"protect refused");
                    d.aiStep();
                    check(mine.getFirst().isRunning() && d.getTarget()==z,"wrong enemy");
                    d.setMode(DogMode.TACTICAL);
                    d.dogAttackManager.setDogTaticalTarget(other);
                    d.aiStep();
                    check(!mine.getFirst().isRunning() && d.getTarget()==other,"whistle lost");
                }
            }
            log("DTN AI "+n+" OK");
        }finally{p.setLastHurtByMob(null);d.discard();}
    }
}
