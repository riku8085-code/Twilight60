package dev.twilightflight;

import doggytalents.common.entity.Dog;
import immersive_aircraft.config.Config;
import immersive_aircraft.entity.EngineVehicle;
import java.util.Comparator;
import java.util.HashMap;
import net.conczin.man_of_many_planes.entity.EconomyPlaneEntity;
import net.conczin.man_of_many_planes.entity.ScarletBiplaneEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@Mod("twilightflight")
public final class TwilightFlight {
    public static final ResourceLocation SCARLET=ResourceLocation.parse("man_of_many_planes:scarlet_biplane");
    public static final ResourceLocation ECONOMY=ResourceLocation.parse("man_of_many_planes:economy_plane");
    public static final String LIGHT="buildcraftenergy:fuel_light/cool_bucket";
    public static final String DENSE="buildcraftenergy:fuel_dense/cool_bucket";

    public TwilightFlight(IEventBus modBus) {
        FlyingBoat.register(modBus);
        if(net.neoforged.fml.loading.FMLEnvironment.dist.isClient())dev.twilightflight.client.FlightClient.install(modBus);
        modBus.addListener(FMLCommonSetupEvent.class,this::setup);
        NeoForge.EVENT_BUS.addListener(PlayerInteractEvent.EntityInteract.class,this::interact);
        NeoForge.EVENT_BUS.addListener(ItemTooltipEvent.class,this::tooltip);
    }
    private void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(()-> {
            var cfg=Config.getInstance();
            var fuel=new HashMap<>(cfg.fuelList);
            fuel.putIfAbsent(LIGHT,4800);
            fuel.putIfAbsent(DENSE,8000);
            cfg.fuelList=fuel;
        });
    }
    public static boolean supported(Object object) {
        return object instanceof FlyingBoat || object instanceof EconomyPlaneEntity || object instanceof ScarletBiplaneEntity;
    }
    private void tooltip(ItemTooltipEvent event) {
        var item=BuiltInRegistries.ITEM.getKey(event.getItemStack().getItem());
        if (!SCARLET.equals(item) && !ECONOMY.equals(item) && !FlyingBoat.ID.equals(item)) return;
        var lines=event.getToolTip();
        lines.add(Component.literal("後席 1匹　荷室 27枠　燃料・装備は別枠").withStyle(ChatFormatting.GOLD));
        if(FlyingBoat.ID.equals(item))lines.add(Component.literal("水面に設置　水上で加速して離水").withStyle(ChatFormatting.BLUE));
        lines.add(Component.literal("岸や地上で骨を持って右クリック　飼い犬を乗せる・降ろす").withStyle(ChatFormatting.AQUA));
        lines.add(Component.literal("空手でスニーク＋右クリック　荷物・給油・装備").withStyle(ChatFormatting.GRAY));
    }
    private void interact(PlayerInteractEvent.EntityInteract event) {
        if (event.getHand()!=InteractionHand.MAIN_HAND || !event.getItemStack().is(Items.BONE)) return;
        var player=event.getEntity();
        Entity clicked=event.getTarget();
        if (clicked instanceof TamableAnimal && supported(clicked.getVehicle())) clicked=clicked.getVehicle();
        if (!supported(clicked) || player.isSpectator()) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(player.level().isClientSide));
        if (player instanceof ServerPlayer owner) toggle(owner,(EngineVehicle)clicked);
    }
    private static void tell(ServerPlayer p,String message) {
        p.displayClientMessage(Component.literal(message),true);
    }
    private static boolean available(TamableAnimal d, ServerPlayer owner, EngineVehicle plane) {
        return (d instanceof Wolf || d instanceof Dog) && d.isTame() && d.isOwnedBy(owner)
            && d.isAlive() && !d.isPassenger() && !d.isVehicle() && !d.isLeashed()
            && !(d instanceof Dog dog && dog.isDefeated())
            && d.distanceToSqr(owner)<=36 && d.distanceToSqr(plane)<=64 && owner.hasLineOfSight(d);
    }
    private static boolean parked(EngineVehicle plane) {
        if (plane.getDeltaMovement().lengthSqr()>.0025 || plane.getEngineTarget()>.01f)
            return false;
        if(plane instanceof FlyingBoat b && b.afloat())return true;
        if(plane.isInWater())return false;
        // An idle, newly placed aircraft may never have run collision resolution.
        // Check actual support below the fuselage, including half blocks.
        var pos=plane.position();
        var ground=new AABB(pos.x-.55,pos.y-.32,pos.z-.55,pos.x+.55,pos.y+.01,pos.z+.55);
        return plane.level().getBlockCollisions(plane,ground).iterator().hasNext();
    }
    private static void toggle(ServerPlayer p, EngineVehicle plane) {
        if (!p.isAlive() || !plane.isAlive() || p.level()!=plane.level() || p.distanceToSqr(plane)>100) return;
        if (p.isPassenger() || !parked(plane)) {
            tell(p,"着陸してエンジンを切り、機体から降りて操作してください"); return;
        }
        if (plane.getPassengerInSeat(0)!=null) { tell(p,"操縦席から降りてください"); return; }
        Entity seated=plane.getPassengerInSeat(1);
        if (seated instanceof TamableAnimal d && (d instanceof Dog || d instanceof Wolf)) {
            if (!d.isOwnedBy(p)) { tell(p,"この犬を降ろせるのは飼い主だけです"); return; }
            Vec3 exit=landingSpot(p,d);
            if (exit==null) { tell(p,"降ろせる平らな場所に移動してください"); return; }
            d.stopRiding();
            if (d.isPassenger()) { tell(p,"犬を降ろせませんでした"); return; }
            d.teleportTo(exit.x,exit.y,exit.z);
            d.setDeltaMovement(Vec3.ZERO);
            d.fallDistance=0;
            d.setInSittingPose(d.isOrderedToSit());
            tell(p,d.getName().getString()+" を降ろしました");
            return;
        }
        if (seated!=null || !plane.getPassengers().isEmpty() || plane.getPassengerSpace()!=2) {
            tell(p,"後席が空いていません"); return;
        }
        var nearest=p.level().getEntitiesOfClass(TamableAnimal.class,p.getBoundingBox().inflate(6),
                d->available(d,p,plane)).stream().min(Comparator.comparingDouble(d->p.distanceToSqr(d)));
        if (nearest.isEmpty()) { tell(p,"6ブロック以内に自分の犬を連れてきて、リードを外してください"); return; }
        var dog=nearest.get();
        // The only explicit boarding path. IA assigns seat 1 for non-player passengers.
        if (!dog.startRiding(plane,true) || plane.getSeatIndex(dog)!=1) {
            if (dog.getVehicle()==plane) dog.stopRiding();
            tell(p,"犬を乗せられませんでした"); return;
        }
        dog.getNavigation().stop();
        dog.setInSittingPose(true);
        dog.fallDistance=0;
        tell(p,dog.getName().getString()+" が後席に乗りました");
    }
    private static Vec3 landingSpot(ServerPlayer p,TamableAnimal d) {
        var level=p.serverLevel();
        for (BlockPos at : BlockPos.withinManhattan(p.blockPosition(),2,1,2)) {
            var floor=at.below();
            if (!level.getWorldBorder().isWithinBounds(at) || !level.getBlockState(floor).isFaceSturdy(level,floor,Direction.UP)
                    || WalkNodeEvaluator.getPathTypeStatic(d,at)!=PathType.WALKABLE) continue;
            var point=Vec3.atBottomCenterOf(at);
            var box=d.getDimensions(d.getPose()).makeBoundingBox(point);
            if (!level.containsAnyLiquid(box) && level.noCollision(d,box) && !p.getBoundingBox().intersects(box)
                    && !d.getVehicle().getBoundingBox().intersects(box)) return point;
        }
        return null;
    }
}
