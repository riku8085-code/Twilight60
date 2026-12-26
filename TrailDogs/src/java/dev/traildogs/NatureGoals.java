package dev.traildogs;

import doggytalents.common.entity.Dog;
import doggytalents.common.entity.ai.DogMeleeAttackGoal;
import doggytalents.common.entity.ai.DogRandomStrollGoal;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import java.util.EnumSet;
import java.util.List;

/** Run inside DTN's own goal arbiter, not a separate navigator competing with commands. */
public final class NatureGoals {
    private NatureGoals(){}
    public interface Host {void traildogs$attach(Dog dog,Nature mood);}

    public static void install(Dog dog,Nature mood,List<WrappedGoal> goals,List<WrappedGoal> targets){
        if(Breed.of(dog)==Breed.WOLFDOG){
            int i=0;
            while(i<goals.size() && goals.get(i).getPriority()<=2)i++;
            goals.add(i,new WrappedGoal(3,new WildWolfdog(dog)));
        }
        if(mood==Nature.AFFECTIONATE)return; // uses the existing follow goal
        if(mood==Nature.LOYAL){
            targets.add(0,new WrappedGoal(0,new Protect(dog)));
            return;
        }
        boolean flee=mood==Nature.TIMID;
        Goal goal=flee?new Retreat(dog):mood==Nature.RELAXED?new Rest(dog):new Roam(dog);
        Class<?> anchor=flee?DogMeleeAttackGoal.class:DogRandomStrollGoal.class;
        for(int i=0;i<goals.size();i++){
            if(!anchor.isInstance(goals.get(i).getGoal()))continue;
            // Retreat preempts combat but yields to sitting, hunger, fire and urgent DTN actions.
            // Roaming and naps run only in the idle slot, after follow and breeding.
            int priority=goals.get(i).getPriority()-(flee?1:0);
            while(i>0 && goals.get(i-1).getPriority()>priority)i--;
            goals.add(i,new WrappedGoal(priority,goal));
            return;
        }
        throw new IllegalStateException("DTN 1.19.0 goal unavailable: "+anchor.getSimpleName());
    }

    private static boolean threat(LivingEntity enemy,Dog dog){
        return enemy instanceof Enemy && enemy.isAlive() && enemy.level()==dog.level()
            && !dog.isAlliedTo(enemy) && !enemy.isSpectator();
    }

    /** Only replace autonomous monster targeting, never a command or a human/animal target. */
    public static final class Protect extends Goal {
        private final Dog dog;
        private LivingEntity attacker;
        private int handled=-1;
        public Protect(Dog d){dog=d;setFlags(EnumSet.of(Flag.TARGET));}

        private boolean defend(LivingEntity mob){
            var owner=dog.getOwner();
            if(owner==null || !threat(mob,dog) || owner.distanceToSqr(mob)>144 || dog.distanceToSqr(mob)>256
                    || dog.distanceToSqr(owner)>256 || dog.getTarget()!=null && !(dog.getTarget() instanceof Enemy))
                return false;
            return dog.canAttack(mob) && dog.wantsToAttack(mob,owner) && dog.hasLineOfSight(mob);
        }
        @Override public boolean canUse(){
            if(!Nature.free(dog))return false;
            var owner=dog.getOwner();
            int last=owner.getLastHurtByMobTimestamp();
            var mob=owner.getLastHurtByMob();
            if(last==handled || owner.tickCount-last>80 || !defend(mob))return false;
            attacker=mob;
            return true;
        }
        @Override public void start(){
            handled=dog.getOwner().getLastHurtByMobTimestamp();
            dog.setTarget(attacker);
        }
        @Override public boolean canContinueToUse(){
            if(!Nature.free(dog) || dog.getTarget()!=attacker)return false;
            var owner=dog.getOwner();
            return owner.getLastHurtByMobTimestamp()==handled && owner.tickCount-handled<=80 && defend(attacker);
        }
        @Override public void stop(){
            if(dog.getTarget()==attacker && !dog.dogAttackManager.hasTaticalTarget())dog.setTarget(null);
            attacker=null;
        }
    }

    /** For new destinations, require loaded, dry ground and a complete navigable path. */
    static Path safePath(Dog d,BlockPos destination){
        var l=d.level();
        if(!l.isLoaded(destination) || !d.getNavigation().isStableDestination(destination)
            || !l.getFluidState(destination).isEmpty() || !d.isWithinRestriction(destination)
            || !l.noCollision(d,d.getBoundingBox().move(Vec3.atBottomCenterOf(destination).subtract(d.position()))))
            return null;
        Path path=d.getNavigation().createPath(destination,0);
        return path!=null && path.canReach()?path:null;
    }

    public static final class Retreat extends Goal {
        private final Dog dog;
        private LivingEntity threat;
        private int nextPath,until,retry;
        public Retreat(Dog d){dog=d;setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));}
        @Override public boolean canUse(){
            if(dog.tickCount<retry || dog.getHealth()>dog.getMaxHealth()*.4f || !Nature.free(dog)
                    || dog.distanceToSqr(dog.getOwner())>256)return false;
            var target=dog.getTarget();
            if(target!=null && !(target instanceof Enemy))return false;
            if(dog.tickCount-dog.getLastHurtByMobTimestamp()<60 && threat(dog.getLastHurtByMob(),dog))
                target=dog.getLastHurtByMob();
            if(!threat(target,dog) || target.distanceToSqr(dog)>400)return false;
            threat=target;
            return true;
        }
        @Override public void start(){
            until=dog.tickCount+100;
            retreat();
        }
        private void retreat(){
            nextPath=dog.tickCount+12;
            var owner=dog.getOwner();
            Vec3 away=owner.position().subtract(threat.position()).multiply(1,0,1);
            if(away.lengthSqr()<.01)away=owner.getLookAngle().multiply(-1,0,-1);
            Vec3 spot=owner.position().add(away.normalize().scale(2.25));
            if(dog.distanceToSqr(spot)<1){dog.getNavigation().stop();return;}
            var pos=BlockPos.containing(spot);
            for(int y=0;y<3;y++){
                var path=safePath(dog,y==0?pos:y==1?pos.above():pos.below());
                if(path!=null && dog.getNavigation().moveTo(path,1.25))return;
            }
            if(dog.distanceToSqr(owner)>4)dog.getNavigation().moveTo(owner,1.15);
        }
        @Override public boolean requiresUpdateEveryTick(){return true;}
        @Override public void tick(){
            if(!Nature.free(dog) || !threat(threat,dog))return;
            if(dog.tickCount>=nextPath)retreat();
            dog.getLookControl().setLookAt(threat,30,30);
        }
        @Override public boolean canContinueToUse(){
            return dog.tickCount<until && Nature.free(dog) && threat(threat,dog)
                && dog.distanceToSqr(dog.getOwner())<=256 && dog.getHealth()<dog.getMaxHealth()*.50f;
        }
        @Override public void stop(){threat=null;retry=dog.tickCount+40;dog.getNavigation().stop();}
    }

    public static final class Roam extends Goal {
        private final Dog dog;
        private Path path;
        private int next,until;
        public Roam(Dog d){dog=d;next=d.tickCount+60+d.getId()%60;setFlags(EnumSet.of(Flag.MOVE));}
        private boolean safe(){
            return Nature.free(dog) && dog.getTarget()==null && dog.distanceToSqr(dog.getOwner())<=36
                && !dog.isInWaterOrBubble() && !dog.isDogLowHealth() && dog.hurtTime==0;
        }
        @Override public boolean canUse(){
            if(dog.tickCount<next || !safe() || !dog.onGround())return false;
            next=dog.tickCount+120+dog.getRandom().nextInt(81);
            var owner=dog.getOwner();
            // Two bounded attempts per outing. No entity searches, force-loading or teleports.
            for(int i=0;i<2;i++){
                double angle=dog.getRandom().nextDouble()*Math.PI*2;
                BlockPos pos=BlockPos.containing(owner.getX()+3.5*Math.sin(angle),owner.getY(),owner.getZ()+3.5*Math.cos(angle));
                if(pos.distToCenterSqr(dog.position())<4)continue;
                path=safePath(dog,pos);
                if(path!=null)return true;
            }
            return false;
        }
        @Override public void start(){until=dog.tickCount+45;dog.getNavigation().moveTo(path,1.2);}
        @Override public boolean canContinueToUse(){
            return dog.tickCount<until && safe() && !dog.getNavigation().isDone();
        }
        @Override public void stop(){path=null;dog.getNavigation().stop();}
    }

    public static final class Rest extends Goal {
        private final Dog dog;
        private int until;
        public Rest(Dog d){dog=d;setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));}
        private boolean safe(){
            return Nature.allowed(dog) && dog.getTarget()==null && dog.onGround() && !dog.isInWaterOrBubble()
                && dog.hurtTime==0 && dog.distanceToSqr(dog.getOwner())<=25
                && !dog.isAggressive() && !dog.isDogLowHealth();
        }
        @Override public boolean canUse(){
            int elapsed=dog.tickCount-((Breed.Carrier)dog).traildogs$battleTick();
            return elapsed>=40 && elapsed<160 && !dog.isDogResting() && !dog.isInSittingPose()
                && dog.getNavigation().isDone() && dog.canDoIdileAnim() && safe();
        }
        @Override public void start(){
            ((Breed.Carrier)dog).traildogs$battleTick(-1000);
            until=dog.tickCount+60;
            dog.setInSittingPose(true);
            dog.setDogRestingState(Dog.RestingState.LYING);
        }
        @Override public boolean requiresUpdateEveryTick(){return true;}
        @Override public boolean canContinueToUse(){
            return dog.tickCount<until && dog.isInSittingPose() && dog.getDogRestingState()==Dog.RestingState.LYING && safe();
        }
        @Override public void stop(){
            if(dog.getDogRestingState()==Dog.RestingState.LYING)dog.setDogRestingState(Dog.RestingState.NONE);
            if(!dog.isOrderedToSit() && dog.isDoingFine())dog.setInSittingPose(false);
        }
    }
}
