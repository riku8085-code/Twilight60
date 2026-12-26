package dev.trailprobe;

import dev.traildogs.*;
import doggytalents.DoggyEntityTypes;
import doggytalents.DoggyItems;
import doggytalents.api.anim.DogAnimation;
import doggytalents.common.entity.Dog;
import doggytalents.common.entity.ai.DogAiManager;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.UUID;

/** Runs exclusively in the new demo world behind Probe's marker-file gate. */
final class WolfdogProbe {
    private static void check(boolean ok,String what){if(!ok)throw new AssertionError(what);}
    private static void log(String msg){System.out.println("TRAIL_TEST "+msg);}
    private static final InteractionHand HAND=InteractionHand.MAIN_HAND;
    private static final String TRUST="traildogs:wolfdog_trust";
    private static void waitForOffer(Dog d,ServerLevel l){
        d.getPersistentData().getCompound(TRUST).putLong("time",l.getGameTime()-20);
    }
    static void tame(ServerLevel l,ServerPlayer p,Dog d){
        var prev=p.getMainHandItem();
        d.setPos(p.getX(),p.getY(),p.getZ()-2);
        var stack=new ItemStack(DoggyItems.TRAINING_TREAT.get(),3);
        p.setItemInHand(HAND,stack);
        p.setShiftKeyDown(false);
        d.mobInteract(p,HAND);
        check(!d.isTame() && stack.getCount()==3,"upright bypass");
        p.setShiftKeyDown(true);
        d.mobInteract(p,HAND);d.mobInteract(p,HAND);
        check(!d.isTame() && stack.getCount()==2,"cooldown or instant taming");
        var trust=d.getPersistentData().getCompound(TRUST);
        check(trust.getInt("count")==2 && trust.getUUID("player").equals(p.getUUID()),"food progress");
        waitForOffer(d,l);
        trust.putUUID("player",UUID.randomUUID());
        d.mobInteract(p,HAND);
        check(!d.isTame() && stack.getCount()==2,"other player trust");
        trust.putUUID("player",p.getUUID());
        var bone=new ItemStack(Items.BONE,2);
        p.setItemInHand(InteractionHand.OFF_HAND,bone);
        d.mobInteract(p,InteractionHand.OFF_HAND);
        check(d.isTame() && d.getOwner()==p && !d.isAggressive() && d.getTarget()==null
            && d.getHealth()==d.getMaxHealth() && bone.getCount()==1 && !d.getPersistentData().contains(TRUST),"bond");
        p.setShiftKeyDown(false);
        p.setItemInHand(InteractionHand.OFF_HAND,ItemStack.EMPTY);
        p.setItemInHand(HAND,prev);
        log("Wolfdog treat plus bone, offhand, trust ownership, cooldown and bond OK");
    }
    @SuppressWarnings("unchecked")
    private static WildWolfdog hunt(Dog d){
        try {
            var field=DogAiManager.class.getDeclaredField("goals");field.setAccessible(true);
            var matches=((List<WrappedGoal>)field.get(d.dogAi)).stream().map(WrappedGoal::getGoal)
                .filter(WildWolfdog.class::isInstance).toList();
            check(matches.size()==1,"exactly one hunt goal");
            return (WildWolfdog)matches.getFirst();
        }catch(ReflectiveOperationException e){throw new AssertionError(e);}
    }
    private static Dog spawn(ServerLevel l,double x,double y,double z){
        var d=DoggyEntityTypes.DOG.get().create(l);
        Breed.WOLFDOG.assign(d,0);
        d.moveTo(x,y,z,0,0);d.setAge(0);d.setOnGround(true);d.setAnim(DogAnimation.NONE);
        d.setOrderedToSit(false);d.setInSittingPose(false);
        d.setHealth(d.getMaxHealth());
        check(l.addFreshEntity(d),"wild fixture");
        return d;
    }
    static void test(ServerLevel l,ServerPlayer p){
        var d=spawn(l,p.getX(),p.getY(),p.getZ()-2.5);
        var g=hunt(d);var previous=p.getMainHandItem();
        var stack=new ItemStack(Items.BONE,6);
        boolean invulnerable=p.getAbilities().invulnerable;
        boolean invisible=p.isInvisible();
        double x=d.getX(),y=d.getY(),z=d.getZ();
        var wall=BlockPos.containing(p.getX()-.85,y+1,p.getZ());
        var old=l.getBlockState(wall);var below=l.getBlockState(wall.below());
        try{
            d.tickCount=400;
            p.getAbilities().invulnerable=true;
            check(!g.canUse(),"invulnerable prey");
            p.getAbilities().invulnerable=false;p.setInvisible(true);d.tickCount+=7;check(!g.canUse(),"invisible prey");
            p.setInvisible(false);
            p.setItemInHand(HAND,stack);p.setShiftKeyDown(true);
            d.tickCount+=7;check(!g.canUse(),"peace offer");
            d.mobInteract(p,HAND);check(stack.getCount()==5 && !d.isTame(),"first bone");
            var tag=d.saveWithoutId(new CompoundTag());
            var copy=DoggyEntityTypes.DOG.get().create(l);copy.load(tag);
            check(copy.getPersistentData().getCompound(TRUST).getInt("count")==1,"partial trust reload");
            p.setShiftKeyDown(false);d.tickCount+=7;
            check(g.canUse(),"wild hostile");
            g.start();check(d.getTarget()==p && d.isAggressive() && !d.getPersistentData().contains(TRUST),"alert");
            p.setShiftKeyDown(true);
            d.mobInteract(p,HAND);
            check(!d.isTame() && stack.getCount()==5 && g.canContinueToUse(),"combat bait");
            float health=p.getHealth();
            l.setBlockAndUpdate(wall,Blocks.STONE.defaultBlockState());
            l.setBlockAndUpdate(wall.below(),Blocks.STONE.defaultBlockState());
            d.setPos(p.getX()-2.5,y,p.getZ());
            check(!d.hasLineOfSight(p),"wall fixture");
            d.setPos(p.getX()-1.69,y,p.getZ());
            check(!d.hasLineOfSight(p),"wall at bite range");
            d.tickCount+=12;g.tick();
            check(p.getHealth()==health && !d.swinging && g.canContinueToUse(),"no bite through wall");
            d.tickCount+=69;
            check(!g.canContinueToUse(),"lost sight timeout");g.stop();
            l.setBlockAndUpdate(wall,old);l.setBlockAndUpdate(wall.below(),below);
            d.setPos(x,y,z);
            d.setLastHurtByMob(p);d.tickCount+=7;
            check(g.canUse(),"hit overrides offer");g.start();d.setPos(x+29,y,z);
            check(!g.canContinueToUse(),"leash distance");g.stop();
            d.setPos(x,y,z);d.tickCount+=101;
            check(!g.canUse(),"calm again");
            for(int i=0;i<3;i++){
                if(i>0)waitForOffer(d,l);
                d.mobInteract(p,HAND);check(d.isTame()==(i==2),"three bone route "+i);
            }
            p.setShiftKeyDown(false);d.tickCount+=50;
            check(!g.canUse() && stack.getCount()==2 && d.getOwner()==p && d.isOrderedToSit(),"tamed exit");
            var a=d.getAttribute(Attributes.ATTACK_DAMAGE);
            double v=a.getValue();
            Breed.WOLFDOG.applyStats(d);Breed.WOLFDOG.applyStats(d);
            check(a.getValue()==v,"bonus stacked");
            log("Wolfdog attack, sight, memory, provocation, disengage, three bones and allied AI OK");
        } finally {
            p.getAbilities().invulnerable=invulnerable;p.setShiftKeyDown(false);p.setInvisible(invisible);
            p.setItemInHand(HAND,previous);d.discard();
            l.setBlockAndUpdate(wall,old);l.setBlockAndUpdate(wall.below(),below);
        }
    }
    private Dog predator;
    private double x,side;
    private int ticks;
    private boolean released;
    volatile boolean done;
    int id(){return predator.getId();}
    void prepare(ServerLevel l,ServerPlayer p,BlockPos mid){
        x=mid.getX()+.5;
        p.teleportTo(l,x,mid.getY(),mid.getZ()+4.32,180,11);
        p.setItemInHand(HAND,ItemStack.EMPTY);
        p.setHealth(p.getMaxHealth());p.setAbsorptionAmount(0);
        predator=spawn(l,x,mid.getY(),mid.getZ()+.5);
        var speed=predator.getAttribute(Attributes.MOVEMENT_SPEED);
        speed.setBaseValue(0);
    }
    void release(ServerLevel l,ServerPlayer p,BlockPos mid){
        check(predator.getTarget()==p && predator.isAggressive(),"automatic aggro");
        // The portrait outlasts the opening feint. Start a fresh hunt at normal speed.
        predator.discard();
        p.teleportTo(l,x,mid.getY(),mid.getZ()+5.5,180,10);
        predator=spawn(l,x,mid.getY(),mid.getZ()-1.5);
        released=true;
    }
    void observe(ServerPlayer p){
        if(!released || done)return;
        side=Math.max(side,Math.abs(predator.getX()-x));
        if(p.getHealth()<p.getMaxHealth()){
            check(p.getLastHurtByMob()==predator,"attacker "+p.getLastHurtByMob());
            check(side>.8,"flank distance "+side);
            log("Wolfdog live DTN pursuit, flank and bite OK  lateral="+side+" HP="+p.getHealth());
            predator.discard();p.setHealth(p.getMaxHealth());done=true;
        }else if(++ticks>150)throw new AssertionError("no live bite: "+predator.position()+" target="+predator.getTarget()+" side="+side);
    }
}
