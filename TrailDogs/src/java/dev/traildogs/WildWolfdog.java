package dev.traildogs;

import doggytalents.DoggyItems;
import doggytalents.common.entity.Dog;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;

import java.util.EnumSet;

/** Only the wild phase of the regional wolfdog. The DTN owner AI takes over on taming. */
public final class WildWolfdog extends Goal {
    public static final String HINT="野生は敵対的です。見つかる前にしゃがんで骨か訓練おやつを見せ、1秒おきに右クリック。";
    private static final String TRUST="traildogs:wolfdog_trust";
    private static final int SEARCH=20, PURSUIT=28, MEMORY=80;
    private final Dog dog;
    private Player prey;
    private Vec3 lastSeen, previous, motion;
    private int scanAt, lastSight, routeAt, biteAt, turnUntil, side, ambushUntil;

    WildWolfdog(Dog dog){
        this.dog=dog;
        setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK,Flag.TARGET));
    }

    public static boolean bait(ItemStack stack){
        return stack.is(Items.BONE) || stack.is(DoggyItems.TRAINING_TREAT.get());
    }
    private static boolean offersPeace(Player p){
        return p.isShiftKeyDown() && (bait(p.getMainHandItem()) || bait(p.getOffhandItem()));
    }
    private static boolean provoked(Dog d,Player p){
        return d.getLastHurtByMob()==p && d.tickCount-d.getLastHurtByMobTimestamp()<100;
    }
    private static void say(Player p,String message,ChatFormatting color){
        p.displayClientMessage(Component.literal(message).withStyle(color),true);
    }

    // Server-side only. A separate owner UUID prevents another player finishing an offer.
    public static void offer(Dog d,Player p,ItemStack item){
        if(d.level().isClientSide || d.isTame() || Breed.of(d)!=Breed.WOLFDOG || !d.isAlive()
                || d.isDefeated() || p.isSpectator() || !p.isAlive() || p instanceof FakePlayer || !bait(item))return;
        if(!p.hasLineOfSight(d) || p.distanceToSqr(d)>25)return;
        if(d.getTarget()!=null || d.isAggressive() || provoked(d,p)){
            say(p,"警戒中！ 遮蔽物で視線を切るか、28ブロックより遠くへ離れてください",ChatFormatting.RED);
            return;
        }
        if(!p.isShiftKeyDown()){
            say(p,HINT,ChatFormatting.YELLOW);
            return;
        }
        long now=d.level().getGameTime();
        var state=d.getPersistentData();
        CompoundTag trust=state.getCompound(TRUST);
        int count=0;
        long elapsed=now-trust.getLong("time");
        if(trust.hasUUID("player") && elapsed>=0 && elapsed<600){
            if(!trust.getUUID("player").equals(p.getUUID())){
                say(p,"別の人から餌を受け取っています",ChatFormatting.YELLOW);
                return;
            }
            count=Math.clamp(trust.getInt("count"),0,2);
            if(elapsed<20){
                say(p,"信頼 "+count+" / 3　少し待ってから次の餌を",ChatFormatting.YELLOW);
                return;
            }
        }
        count+=item.is(Items.BONE)?1:2;
        if(!p.getAbilities().instabuild)item.shrink(1);
        d.getNavigation().stop();
        d.getLookControl().setLookAt(p,30,30);
        if(count<3){
            trust.putUUID("player",p.getUUID());
            trust.putLong("time",now);
            trust.putInt("count",count);
            state.put(TRUST,trust);
            d.playSound(SoundEvents.WOLF_AMBIENT,.6f,1.05f);
            say(p,"信頼 "+count+" / 3　しゃがんだまま1秒後にもう一度",ChatFormatting.GREEN);
            return;
        }
        d.tame(p);
        d.setOrderedToSit(true);
        d.setHealth(d.getMaxHealth());
        d.level().broadcastEntityEvent(d,(byte)7);
        say(p,"ウルフドッグが仲間になった！  HP＋4  攻撃＋2  防御＋1  移動＋3%",ChatFormatting.GOLD);
    }
    public static void disengage(Dog d){
        d.getPersistentData().remove(TRUST);
        if(!d.isAggressive() && !(d.getTarget() instanceof Player))return;
        d.setAggressive(false);
        d.setSprinting(false);
        d.setTarget(null);
        d.setLastHurtByMob(null);
        d.getNavigation().stop();
    }

    private boolean wild(){
        return Breed.of(dog)==Breed.WOLFDOG && !dog.isTame() && dog.getOwnerUUID()==null
            && dog.isAlive() && !dog.isDefeated() && !dog.isPassenger() && !dog.isOnFire() && !dog.isInLava()
            && dog.level().getDifficulty()!=Difficulty.PEACEFUL;
    }
    private boolean eligible(Player p,double limit){
        return p!=null && p.level()==dog.level() && p.isAlive() && !p.isRemoved() && !p.isSpectator()
            && !p.isCreative() && !p.getAbilities().invulnerable && !(p instanceof FakePlayer)
            && !dog.isAlliedTo(p) && dog.distanceToSqr(p)<=limit*limit;
    }
    private boolean visible(Player p){
        return !p.isInvisible() && dog.hasLineOfSight(p);
    }
    @Override public boolean canUse(){
        if(!wild() || dog.tickCount<scanAt)return false;
        scanAt=dog.tickCount+6;
        double best=Double.MAX_VALUE;
        prey=null;
        for(Player p:dog.level().players()){
            boolean hit=provoked(dog,p);
            if(!eligible(p,hit?PURSUIT:SEARCH) || (!hit && offersPeace(p)))continue;
            double score=dog.distanceToSqr(p)-(hit?1000:0);
            if(score<best && visible(p)){best=score;prey=p;}
        }
        return prey!=null;
    }
    @Override public boolean canContinueToUse(){
        return wild() && eligible(prey,PURSUIT) && dog.getTarget()==prey && dog.tickCount-lastSight<=MEMORY;
    }
    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public void start(){
        dog.setTarget(prey);
        if(dog.getTarget()!=prey)return;
        dog.getPersistentData().remove(TRUST);
        dog.setAggressive(true);
        dog.setInSittingPose(false);
        dog.setDogRestingState(Dog.RestingState.NONE);
        dog.playSound(SoundEvents.WOLF_GROWL,.92f,.73f);
        lastSeen=previous=prey.position();
        motion=Vec3.ZERO;
        lastSight=routeAt=dog.tickCount;
        biteAt=Math.max(biteAt,dog.tickCount+9);
        side=(dog.getId()&1)==0?1:-1;
        ambushUntil=dog.tickCount+24;
        turnUntil=0;
    }

    // Commit only to reachable, dry flanking positions. All movement uses DTN navigation.
    private boolean route(Vec3 dest,double speed){
        var at=BlockPos.containing(dest);
        for(int dy:new int[]{0,1,-1}){
            var path=NatureGoals.safePath(dog,at.offset(0,dy,0));
            if(path!=null && dog.getNavigation().moveTo(path,speed))return true;
        }
        return false;
    }
    private void pursue(double dist){
        Vec3 toDog=dog.position().subtract(lastSeen).multiply(1,0,1).normalize();
        Vec3 cross=new Vec3(-toDog.z,0,toDog.x).scale(side);
        // Move across the target's aim immediately after a strike, then close in again.
        if(dog.tickCount<turnUntil && dist<10
            && route(lastSeen.add(toDog.scale(1.7)).add(cross.scale(1.85)),1.34))return;
        if(dist>7 && dist<100 && (dog.tickCount<ambushUntil || prey.isBlocking())){
            Vec3 forward=prey.getLookAngle().multiply(1,0,1).normalize();
            if(forward.dot(toDog)>.38){
                Vec3 flank=new Vec3(-forward.z,0,forward.x).scale(side*2.25);
                if(route(lastSeen.add(flank).subtract(forward.scale(.55)),1.37))return;
            }
        }
        if(dist>10 && motion.lengthSqr()>.003){
            Vec3 lead=motion.scale(6);
            if(lead.lengthSqr()>4)lead=lead.normalize().scale(2);
            if(route(lastSeen.add(lead),1.39))return;
        }
        dog.getNavigation().moveTo(prey,dist<36?1.46:1.26);
    }
    @Override public void tick(){
        if(!canContinueToUse())return;
        int now=dog.tickCount;
        if(!visible(prey)){
            // Never feed hidden player coordinates to pathfinding.
            if(lastSight==now-1 || now>=routeAt){
                routeAt=now+12;
                dog.getNavigation().stop();
                route(lastSeen,1.12);
            }
            dog.getLookControl().setLookAt(lastSeen.x,lastSeen.y+1,lastSeen.z,30,30);
            dog.setSprinting(false);
            return;
        }
        lastSeen=prey.position();
        motion=now-lastSight>1?Vec3.ZERO:lastSeen.subtract(previous).multiply(1,0,1);
        previous=lastSeen;
        lastSight=now;
        dog.getLookControl().setLookAt(prey,42,40);
        double dist=dog.distanceToSqr(prey);
        dog.setSprinting(dist>3 && dist<36);
        if(now>=biteAt && dist<=2.89 && Math.abs(prey.getY()-dog.getY())<1.4){
            dog.swing(InteractionHand.MAIN_HAND);
            dog.doHurtTarget(prey);
            biteAt=now+23;
            turnUntil=now+9;
            side=-side;
            routeAt=now;
        }
        if(now>=routeAt){
            pursue(dist);
            routeAt=now+6;
        }
    }
    @Override public void stop(){
        if(dog.getTarget()==prey)dog.setTarget(null);
        dog.setAggressive(false);
        dog.setSprinting(false);
        if(!dog.isTame())dog.getNavigation().stop();
        prey=null;
        scanAt=dog.tickCount+6;
    }
}
