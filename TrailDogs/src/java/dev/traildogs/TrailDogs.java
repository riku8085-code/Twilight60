package dev.traildogs;

import doggytalents.DoggyEntityTypes;
import doggytalents.common.entity.Dog;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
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
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@Mod(TrailDogs.ID)
public final class TrailDogs {
    public static final String ID = "traildogs";
    static ResourceLocation key(String id) { return ResourceLocation.fromNamespaceAndPath(ID, id); }
    private static final ResourceLocation SNOW = key("snow_run");

    public TrailDogs(IEventBus modBus) {
        modBus.addListener(RegisterSpawnPlacementsEvent.class, this::placements);
        var bus = NeoForge.EVENT_BUS;
        bus.addListener(FinalizeSpawnEvent.class, this::spawn);
        bus.addListener(EntityJoinLevelEvent.class, this::join);
        bus.addListener(BabyEntitySpawnEvent.class, this::pup);
        bus.addListener(LivingIncomingDamageEvent.class, this::damage);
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
        if (b != null) b.assign(d, true, b==Breed.GIANT_SCHNAUZER && d.getRandom().nextBoolean());
    }

    private void join(EntityJoinLevelEvent e) {
        if (!e.getLevel().isClientSide && e.getEntity() instanceof Dog d) {
            Breed b = Breed.of(d);
            if (b != null) b.applyStats(d);
        }
    }

    private void pup(BabyEntitySpawnEvent e) {
        if (!(e.getChild() instanceof Dog child) || !(e.getParentA() instanceof Dog a)
            || !(e.getParentB() instanceof Dog b) || child.level().isClientSide) return;
        Breed first = Breed.of(a), second = Breed.of(b);
        Dog parent = first == null ? b : second == null || child.getRandom().nextBoolean() ? a : b;
        Breed inherited = Breed.of(parent);
        if (inherited != null) inherited.assign(child, true, inherited==Breed.GIANT_SCHNAUZER && Breed.isGrayGiant(parent));
    }

    private void damage(LivingIncomingDamageEvent e) {
        var target = e.getEntity();
        if (target.level().isClientSide) return;
        if (e.getSource().getDirectEntity() instanceof Dog attacker && attacker != target) {
            Breed b = Breed.of(attacker);
            if (b == Breed.SHEPHERD && target instanceof Enemy) e.setAmount(e.getAmount() * 1.25f);
            if (b == Breed.DOBERMAN && target.getHealth() >= target.getMaxHealth())
                e.setAmount(e.getAmount() * 1.50f);
        }
        if (target instanceof Dog dog) {
            Breed b = Breed.of(dog);
            if (b == Breed.SAMOYED && e.getSource().is(DamageTypes.FREEZE)) e.setCanceled(true);
            if ((b == Breed.SCHNAUZER || b == Breed.GIANT_SCHNAUZER) && e.getSource().is(DamageTypes.FALL)) e.setAmount(e.getAmount() * .25f);
        }
    }

    private void tick(EntityTickEvent.Post e) {
        if (!(e.getEntity() instanceof Dog d) || d.level().isClientSide || (d.tickCount+d.getId()) % 10 != 0) return;
        Breed b = Breed.of(d);
        if (b == Breed.GOLDEN && d.isTame() && d.isAlive() && !d.isDefeated()
            && (d.tickCount + d.getId()) % 120 == 0 && d.getTarget() == null
            && d.getLastHurtByMob() == null && d.getHealth() < d.getMaxHealth()) d.heal(1);
        if (b == Breed.SAMOYED) {
            var speed = d.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speed == null) return;
            var under = d.level().getBlockState(d.blockPosition().below());
            var here = d.getBlockStateOn();
            boolean snow = under.is(Blocks.SNOW_BLOCK) || under.is(Blocks.SNOW) || here.is(Blocks.SNOW)
                || d.getInBlockState().is(Blocks.SNOW) || d.isInPowderSnow;
            if (snow && !speed.hasModifier(SNOW)) speed.addTransientModifier(new AttributeModifier(SNOW,
                .20, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            if (!snow && speed.hasModifier(SNOW)) speed.removeModifier(SNOW);
        }
    }

    // Only an owner can register an existing companion. Paper is an inspection tool, never consumed.
    private void inspect(PlayerInteractEvent.EntityInteract e) {
        if (e.getHand()!=InteractionHand.MAIN_HAND || !e.getItemStack().is(Items.PAPER)
            || !(e.getTarget() instanceof Dog dog)) return;
        e.setCancellationResult(InteractionResult.sidedSuccess(e.getLevel().isClientSide));
        e.setCanceled(true);
        if (e.getLevel().isClientSide) return;
        var p = e.getEntity();
        Breed b = Breed.of(dog);
        if (b == null) {
            var chosen = Breed.forSkin(dog);
            if (!dog.isTame() || !p.getUUID().equals(dog.getOwnerUUID())) {
                p.sendSystemMessage(Component.literal("犬種未登録。飼い主だけが登録できます。"));
                return;
            }
            if (chosen == null) {
                p.sendSystemMessage(Component.literal("スタイルで Trail Dogs のスキンを選び、紙を持って Shift＋右クリックで犬種を登録できます。"));
                return;
            }
            if (!p.isShiftKeyDown()) {
                p.sendSystemMessage(Component.literal("未登録  ｜  "+chosen.nameJa+"にするには紙で Shift＋右クリック（登録は一度だけ）"));
                return;
            }
            chosen.assign(dog, false);
            b = chosen;
            p.sendSystemMessage(Component.literal("犬種を登録しました。今後の着せ替えで能力は変わりません。"));
        }
        p.sendSystemMessage(Component.literal("◆ "+b.nameJa+"  ｜  "+b.trait).withStyle(ChatFormatting.GOLD));
        p.sendSystemMessage(Component.literal("犬種補正  HP +"+b.hp+"   攻撃 +"+b.attack+"   防御 +"+b.armor
            +"   移動 "+(b.speed>0?"+":"")+b.speed+"%   ノックバック耐性 +"+b.resistance+"%").withStyle(ChatFormatting.AQUA));
        p.sendSystemMessage(Component.literal("現在の最大HP "+Math.round(dog.getMaxHealth())+"   攻撃 "
            +Math.round(dog.getAttributeValue(Attributes.ATTACK_DAMAGE))+"   防御 "+dog.getArmorValue()));
    }
}
