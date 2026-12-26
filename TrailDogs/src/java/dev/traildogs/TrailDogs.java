package dev.traildogs;

import doggytalents.DoggyEntityTypes;
import doggytalents.common.entity.Dog;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.entity.living.BabyEntitySpawnEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@Mod(TrailDogs.ID)
public final class TrailDogs {
    public static final String ID = "traildogs";
    static ResourceLocation key(String id) { return ResourceLocation.fromNamespaceAndPath(ID, id); }
    private static final ResourceLocation SNOW = key("snow_run");
    private static final ResourceLocation ICE = key("ice_run");

    public TrailDogs(IEventBus modBus) {
        modBus.addListener(RegisterSpawnPlacementsEvent.class, this::placements);
        var bus = NeoForge.EVENT_BUS;
        bus.addListener(FinalizeSpawnEvent.class, this::spawn);
        bus.addListener(EntityJoinLevelEvent.class, this::join);
        bus.addListener(BabyEntitySpawnEvent.class, this::pup);
        bus.addListener(LivingIncomingDamageEvent.class, this::damage);
        bus.addListener(LivingDamageEvent.Post.class, this::mark);
        bus.addListener(EntityTickEvent.Post.class, this::tick);
        bus.addListener(PlayerInteractEvent.EntityInteract.class, this::inspect);
    }

    private void placements(RegisterSpawnPlacementsEvent e) {
        e.register(DoggyEntityTypes.DOG.get(), SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (type, level, reason, pos, rnd) -> {
                if (reason != MobSpawnType.NATURAL && reason != MobSpawnType.CHUNK_GENERATION) return true;
                var ground = level.getBlockState(pos.below());
                boolean suitable = ground.is(Blocks.GRASS_BLOCK) || ground.is(Blocks.PODZOL)
                    || ground.is(Blocks.COARSE_DIRT) || ground.is(Blocks.SNOW_BLOCK)
                    || ground.is(Blocks.DIRT) || ground.is(Blocks.STONE) || ground.is(Blocks.GRAVEL);
                return suitable && level.getRawBrightness(pos, 0) > 8 && level.canSeeSky(pos.above())
                    && Breed.forBiome(level.getBiome(pos)) != null;
            }, RegisterSpawnPlacementsEvent.Operation.OR);
    }

    private void spawn(FinalizeSpawnEvent e) {
        if (!(e.getEntity() instanceof Dog d) || d.isTame() || d.hasCustomSkin()) return;
        if (e.getSpawnType()!=MobSpawnType.NATURAL && e.getSpawnType()!=MobSpawnType.CHUNK_GENERATION) return;
        Breed b = Breed.forBiome(e.getLevel().getBiome(BlockPos.containing(e.getX(), e.getY(), e.getZ())));
        if (b != null) b.assign(d,Coat.wildTier(d.getRandom().nextInt(100)));
    }

    private void join(EntityJoinLevelEvent e) {
        if (!e.getLevel().isClientSide && e.getEntity() instanceof Dog d) {
            Breed b = Breed.of(d);
            if (b != null) {
                b.applyStats(d);
                ((NatureGoals.Host)d.dogAi).traildogs$attach(d,Nature.of(d));
            }
        }
    }

    private void pup(BabyEntitySpawnEvent e) {
        if (!(e.getChild() instanceof Dog child) || !(e.getParentA() instanceof Dog a)
            || !(e.getParentB() instanceof Dog b) || child.level().isClientSide) return;
        Breed first = Breed.of(a), second = Breed.of(b);
        if(first==null||second==null)return;
        Dog parent = child.getRandom().nextBoolean()?a:b;
        Breed inherited = Breed.of(parent);
        Coat c=Coat.current(parent);
        int tier=c!=null&&c.breed()==inherited?c.tier():0;
        inherited.assign(child,Coat.inherit(tier,child.getRandom().nextInt(100)),Ability.of(parent));
    }

    private void damage(LivingIncomingDamageEvent e) {
        var target = e.getEntity();
        if (target.level().isClientSide) return;
        AbilityEffects.before(e);
        Nature.incoming(e);
        if (e.getSource().getDirectEntity() instanceof Dog attacker && attacker != target) {
            Breed b = Breed.of(attacker);
            if (b == Breed.WOLFDOG && target instanceof Enemy && attacker.level().isNight()
                    && e.getSource().is(DamageTypes.MOB_ATTACK)) e.setAmount(e.getAmount()*1.20f);
            if (b == Breed.SHEPHERD && target instanceof Enemy) e.setAmount(e.getAmount() * 1.25f);
            if (b == Breed.DOBERMAN && target.getHealth() >= target.getMaxHealth())
                e.setAmount(e.getAmount() * 1.50f);
            if (b == Breed.BORZOI && target.getHealth()*2 <= target.getMaxHealth())
                e.setAmount(e.getAmount() * 1.25f);
        }
        if (target instanceof Dog dog) {
            Breed b = Breed.of(dog);
            if (b == Breed.DACHSHUND && e.getSource().getEntity() instanceof Enemy
                    && !e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                    && !dog.level().canSeeSky(dog.blockPosition())) e.setAmount(e.getAmount()*.80f);
            if ((b == Breed.SAMOYED || b == Breed.HUSKY) && e.getSource().is(DamageTypes.FREEZE)) e.setCanceled(true);
            if (b == Breed.SHIBA && e.getSource().is(DamageTypeTags.IS_PROJECTILE)) e.setAmount(e.getAmount()*.60f);
            if ((b == Breed.SCHNAUZER || b == Breed.GIANT_SCHNAUZER) && e.getSource().is(DamageTypes.FALL)) e.setAmount(e.getAmount() * .25f);
        }
    }

    // Apply tracking and herding only after a successful hit on a hostile mob.
    private void mark(LivingDamageEvent.Post e) {
        var target=e.getEntity();
        if (target.level().isClientSide || e.getNewDamage()<=0) return;
        // Read existing marks before this hit adds a new one.
        AbilityEffects.after(e);
        Nature.battle(e);
        if (!(target instanceof Enemy) || !target.isAlive()
                || !(e.getSource().getDirectEntity() instanceof Dog attacker)) return;
        Breed b=Breed.of(attacker);
        if (b==Breed.BEAGLE || b==Breed.BORDER_COLLIE) {
            boolean track=b==Breed.BEAGLE;
            target.addEffect(new MobEffectInstance(track?MobEffects.GLOWING:MobEffects.MOVEMENT_SLOWDOWN,
                track?100:60,0,false,false,true),attacker);
        }
    }

    private void tick(EntityTickEvent.Post e) {
        if (!(e.getEntity() instanceof Dog d) || d.level().isClientSide || (d.tickCount+d.getId()) % 10 != 0) return;
        Breed b = Breed.of(d);
        if (b == Breed.GOLDEN && d.isTame() && d.isAlive() && !d.isDefeated()
            && (d.tickCount + d.getId()) % 120 == 0 && d.getTarget() == null
            && d.getLastHurtByMob() == null && d.getHealth() < d.getMaxHealth()) d.heal(1);
        if (b == Breed.SAMOYED || b == Breed.HUSKY) {
            var speed = d.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speed == null) return;
            boolean sled = b==Breed.HUSKY;
            boolean active = onTrail(d,sled);
            var key=sled?ICE:SNOW;
            if (active && !speed.hasModifier(key)) speed.addTransientModifier(new AttributeModifier(key,
                sled?.30:.20, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            if (!active && speed.hasModifier(key)) speed.removeModifier(key);
        }
    }

    static boolean onTrail(Dog d, boolean ice) {
        var under = d.level().getBlockState(d.blockPosition().below());
        var here = d.getBlockStateOn();
        return ice ? under.is(BlockTags.ICE) || here.is(BlockTags.ICE)
            : under.is(Blocks.SNOW_BLOCK) || under.is(Blocks.SNOW) || here.is(Blocks.SNOW)
            || d.getInBlockState().is(Blocks.SNOW) || d.isInPowderSnow;
    }

    // Paper is read-only, including while sneaking.
    private void inspect(PlayerInteractEvent.EntityInteract e) {
        if (e.getHand()!=InteractionHand.MAIN_HAND || !e.getItemStack().is(Items.PAPER)
            || !(e.getTarget() instanceof Dog dog)) return;
        e.setCancellationResult(InteractionResult.sidedSuccess(e.getLevel().isClientSide));
        e.setCanceled(true);
        if (e.getLevel().isClientSide) return;
        var p = e.getEntity();
        Breed b = Breed.of(dog);
        if (b == null) {
            p.sendSystemMessage(Component.literal("犬種未登録 ｜ 専用犬は野生で探すか、専用犬同士の繁殖で迎えられます。"));
            return;
        }
        var c=Coat.current(dog);
        boolean rare=RareBonus.active(dog);
        String rank=rare?"レア":c!=null&&c.tier()==1?"準レア":"通常";
        p.sendSystemMessage(Component.literal(rank+" ｜ "+b.nameJa+(c!=null?"（"+c.label()+"）":""))
            .withStyle(rare?ChatFormatting.GOLD:ChatFormatting.YELLOW));
        if(rare)p.sendSystemMessage(Component.literal("レア補正  最大HP +"+RareBonus.HP
            +"   攻撃 +"+RareBonus.ATTACK+"   防御 +"+RareBonus.ARMOR).withStyle(ChatFormatting.GOLD));
        p.sendSystemMessage(Component.literal("犬種の特徴  "+b.trait));
        if (b==Breed.WOLFDOG) {
            p.sendSystemMessage(Component.literal((dog.isTame()?"絆補正":"仲間になると")+"  HP+4 攻撃+2 防御+1 移動+3%")
                .withStyle(ChatFormatting.GOLD));
            if(!dog.isTame())p.sendSystemMessage(Component.literal(WildWolfdog.HINT).withStyle(ChatFormatting.YELLOW));
        }
        Ability ability=Ability.of(dog);
        if (ability!=null) {
            p.sendSystemMessage(ability.label().append(Component.literal("  "+ability.description)
                .withStyle(ChatFormatting.WHITE)));
        }
        var nature=Nature.of(dog);
        if(nature!=null){
            p.sendSystemMessage(Component.literal((dog.isTame()?"性格  ":"性格（仲間になると有効）  ")+nature.label+"  "+nature.stats)
                .withStyle(ChatFormatting.YELLOW));
            p.sendSystemMessage(Component.literal("行動  "+nature.behavior).withStyle(ChatFormatting.WHITE));
        }
        p.sendSystemMessage(Component.literal("犬種補正  HP+"+b.hp+" 攻撃+"+b.attack+" 防御+"+b.armor
            +" 移動"+(b.speed>0?"+":"")+b.speed+"% ノックバック耐性+"+b.resistance+"%").withStyle(ChatFormatting.AQUA));
        p.sendSystemMessage(Component.literal("個体差  HP "+Breed.hpOffset(dog)+"   攻撃 "+Breed.attackOffset(dog)
            +"   移動 "+Breed.speedOffset(dog)+"%   体格 "+(100+Breed.sizeOffset(dog))+"%"));
        p.sendSystemMessage(Component.literal("合計  最大HP "+Math.round(dog.getMaxHealth())+"   攻撃 "
            +Math.round(dog.getAttributeValue(Attributes.ATTACK_DAMAGE)*100)/100.0
            +"   防御 "+dog.getArmorValue()).withStyle(ChatFormatting.GREEN));
    }
}
