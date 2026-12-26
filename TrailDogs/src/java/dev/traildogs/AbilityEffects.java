package dev.traildogs;

import doggytalents.common.entity.Dog;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** Server only. No per-tick scans or permanent stat changes. */
final class AbilityEffects {
    private AbilityEffects(){}

    private static Ability active(Dog dog) {
        if (!dog.isTame() || !dog.isAlive() || dog.isDefeated()) return null;
        Ability a=Ability.of(dog);
        return a!=null && a.breed==Breed.of(dog) ? a : null;
    }

    private static java.util.List<Dog> packMates(Dog dog) {
        var owner=dog.getOwnerUUID();
        return owner==null ? java.util.List.of() : dog.level().getEntitiesOfClass(Dog.class,dog.getBoundingBox().inflate(8),
            d->d!=dog && d.distanceToSqr(dog)<=64 && owner.equals(d.getOwnerUUID()) && active(d)!=null);
    }

    static void before(LivingIncomingDamageEvent e) {
        LivingEntity target=e.getEntity();
        DamageSource source=e.getSource();
        if (target instanceof Enemy && source.is(DamageTypes.MOB_ATTACK) && source.getDirectEntity() instanceof Dog d) {
            Ability a=active(d);
            if (a==null) return;
            float factor=switch(a) {
                case BODYGUARD -> target instanceof Mob mob && mob.getTarget()!=null && mob.getTarget()==d.getOwner() ? 1.2f:1;
                case PEST_HUNTER -> target.getType().is(EntityTypeTags.SENSITIVE_TO_BANE_OF_ARTHROPODS)?1.3f:1;
                case SNOW_FANG -> TrailDogs.onTrail(d,false)?1.2f:1;
                case FIGHTING_SPIRIT -> d.getHealth()*2<=d.getMaxHealth()?1.2f:1;
                case GIANT_KILLER -> target.getMaxHealth()>=40?1.15f:1;
                case LAST_STAND -> d.getHealth()*3<=d.getMaxHealth()?1.25f:1;
                case NIGHT_WATCH -> d.level().isNight()?1.15f:1;
                case PURSUIT -> target.getHealth()*3<=target.getMaxHealth()?1.2f:1;
                case GRIT -> d.getLastHurtByMob()==target?1.2f:1;
                case VANGUARD -> target.getHealth()>=target.getMaxHealth()?1.15f:1;
                case WIND_RUNNER -> d.getHealth()>=d.getMaxHealth()*.8f?1.2f:1;
                case TRACK -> target.hasEffect(MobEffects.GLOWING)?1.15f:1;
                case HERD -> target.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)?1.15f:1;
                case ICE_FANG -> TrailDogs.onTrail(d,true)?1.25f:1;
                case PACK -> !packMates(d).isEmpty()?1.15f:1;
                case BURROW_HUNTER -> d.getY()<d.level().getSeaLevel()?1.20f:1;
                case BLOOD_TRAIL -> target.getHealth()<target.getMaxHealth()?1.12f:1;
                default -> 1;
            };
            if (factor!=1) e.setAmount(e.getAmount()*factor);
        } else if (target instanceof Dog d && source.getEntity() instanceof LivingEntity enemy && enemy instanceof Enemy) {
            Ability a=active(d);
            if (a==null || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
            float factor=switch(a) {
                case RIVER -> d.isInWaterOrRain()?.75f:1;
                case COMPANION -> d.getOwner()!=null && d.distanceToSqr(d.getOwner())<=36?.88f:1;
                case NIMBLE -> melee(source)?.85f:1;
                case GUARD_COAT -> source.is(DamageTypeTags.IS_PROJECTILE)?.75f:1;
                case STANCE -> d.getHealth()*2>d.getMaxHealth()?.88f:1;
                case FORTRESS -> d.getHealth()*3<=d.getMaxHealth()?.65f:1;
                case FLUFF -> !d.isInWaterOrRain() && melee(source)?.85f:1;
                case LAST_STAND -> d.getHealth()*3<=d.getMaxHealth()?.8f:1;
                case HOMING -> d.getOwner()!=null && d.distanceToSqr(d.getOwner())>=64?.82f:1;
                case INSTINCT -> d.getHealth()>=d.getMaxHealth()?.50f:1;
                case OUTFLANK -> enemy.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)?.8f:1;
                case MOON_GUARD -> d.level().isNight()?.85f:1;
                default -> 1;
            };
            if (factor!=1) e.setAmount(e.getAmount()*factor);
        }
    }

    private static boolean melee(DamageSource s) {
        return s.is(DamageTypes.MOB_ATTACK) || s.is(DamageTypes.MOB_ATTACK_NO_AGGRO) || s.is(DamageTypes.STING);
    }

    static void after(LivingDamageEvent.Post e) {
        LivingEntity target=e.getEntity();
        DamageSource source=e.getSource();
        if (target instanceof Enemy && source.is(DamageTypes.MOB_ATTACK) && source.getDirectEntity() instanceof Dog d) {
            Ability a=active(d);
            if (a==null || !ready(d)) return;
            if (a==Ability.SECOND_WIND && d.getHealth()*2<=d.getMaxHealth()) {
                float hp=d.getHealth();
                d.heal(4);
                if (d.getHealth()>hp) spend(d,a);
                return;
            }
            if (a==Ability.LONG_STRIDE) {
                if (d.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,120,0),d)) spend(d,a);
                return;
            }
            if (a==Ability.PACK_HOWL) {
                spend(d,a);
                d.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,80,0),d);
                for (Dog ally : packMates(d))
                    ally.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,80,0),d);
                return;
            }
            if (!target.isAlive()) return;
            boolean first=target.getHealth()+e.getNewDamage()>=target.getMaxHealth()-.001f;
            MobEffectInstance effect=switch(a) {
                case WATCH -> first?new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,60,0):null;
                case SUPPRESS -> new MobEffectInstance(MobEffects.WEAKNESS,100,0);
                case AMBUSH -> first?new MobEffectInstance(MobEffects.WEAKNESS,60,1):null;
                case FIND_WEAKNESS -> target.hasEffect(MobEffects.GLOWING)?new MobEffectInstance(MobEffects.WEAKNESS,80,0):null;
                case SIGNAL -> new MobEffectInstance(MobEffects.GLOWING,120,0);
                case BLIZZARD -> new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,80,1);
                case HEEL_NIP -> new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,40,0);
                default -> null;
            };
            if (effect!=null && target.addEffect(effect,d)) spend(d,a);
        } else if (target instanceof Dog d && source.getEntity() instanceof LivingEntity enemy && enemy instanceof Enemy) {
            Ability a=active(d);
            if (a==null || !ready(d)) return;
            switch(a) {
                case DODGE -> {
                    if (d.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,100,1),d)) spend(d,a);
                }
                case WINTER_COAT -> {
                    if (d.getHealth()*2<=d.getMaxHealth() &&
                        d.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,120,0),d)) spend(d,a);
                }
                case SCENT -> {
                    if (enemy.isAlive()) enemy.addEffect(new MobEffectInstance(MobEffects.GLOWING,120,0),d);
                }
                case SNAP_BACK -> {
                    if (enemy.isAlive() && enemy.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,60,1),d)) spend(d,a);
                }
                default -> {}
            }
        }
    }

    private static boolean ready(Dog d) {
        return d.level().getGameTime()>=((Breed.Carrier)d).traildogs$readyAt();
    }
    private static void spend(Dog d,Ability a) {
        if (a.cooldown>0) ((Breed.Carrier)d).traildogs$readyAt(d.level().getGameTime()+20L*a.cooldown);
    }
}
