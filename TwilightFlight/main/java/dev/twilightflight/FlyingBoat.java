package dev.twilightflight;

import immersive_aircraft.entity.AirplaneEntity;
import immersive_aircraft.item.VehicleItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Single-step flying boat. IA still owns passenger sync, fuel, pushing and collision. */
public final class FlyingBoat extends AirplaneEntity {
    public static final ResourceLocation ID=ResourceLocation.parse("twilightflight:savoia_s21");
    private static final DeferredRegister<EntityType<?>> TYPES=DeferredRegister.create(Registries.ENTITY_TYPE,ID.getNamespace());
    private static final DeferredRegister<Item> ITEMS=DeferredRegister.create(Registries.ITEM,ID.getNamespace());
    public static final java.util.function.Supplier<EntityType<FlyingBoat>> TYPE=TYPES.register(ID.getPath(),()->
        EntityType.Builder.<FlyingBoat>of(FlyingBoat::new,MobCategory.MISC)
            .sized(1.65f,1.68f).clientTrackingRange(12).updateInterval(1).build(ID.toString()));
    public static final java.util.function.Supplier<VehicleItem> ITEM=ITEMS.register(ID.getPath(),()->
        new VehicleItem(new Item.Properties().stacksTo(1),level->new FlyingBoat(TYPE.get(),level),true));

    public static void register(IEventBus bus){
        TYPES.register(bus);
        ITEMS.register(bus);
        bus.addListener(BuildCreativeModeTabContentsEvent.class,event->{
            if(event.getTabKey().location().equals(ResourceLocation.withDefaultNamespace("tools_and_utilities")))event.accept(ITEM.get());
        });
    }

    public FlyingBoat(EntityType<? extends FlyingBoat> type,Level level){super(type,level,true);}
    @Override public Item asItem(){return ITEM.get();}
    @Override public double getZoom(){return 8.5;}
    @Override public boolean worksUnderWater(){return !isUnderWater();}

    // Measure depth at the keel. Only water below the hull counts, never a nearby dock or lava.
    private double waterDepth(){
        var p=BlockPos.containing(getX(),getY()-.025,getZ());
        var f=level().getFluidState(p);
        if(!f.is(FluidTags.WATER))return -1;
        var top=p.above();
        var above=level().getFluidState(top);
        if(above.is(FluidTags.WATER))return top.getY()+above.getHeight(level(),top)-getY();
        return p.getY()+f.getHeight(level(),p)-getY();
    }
    public boolean afloat(){return waterDepth()>=-.015;}
    double heave(double speed,double vy){
        // As the hull planes it rides higher. Damping prevents bouncing at the air/water transition.
        double draft=.43-.27*Mth.clamp(speed/.5,0,1);
        return Mth.clamp(vy*.54+(waterDepth()-draft)*.19,-.14,.19);
    }
    @Override protected void updateVelocity(){
        if(!(getControllingPassenger() instanceof Player) && !isNoGravity() && afloat()){
            var v=getDeltaMovement();
            double k=v.horizontalDistance()<.002?0:.905;
            setDeltaMovement(v.x*k,heave(v.horizontalDistance(),v.y),v.z*k);
            setXRot(getXRot()*.8f);
            lastY=getY();
            return;
        }
        super.updateVelocity();
    }
    private boolean wet;
    @Override public void tick(){
        super.tick();
        boolean now=afloat();
        if(now)fallDistance=0;
        if(level().isClientSide && now){
            var d=getDeltaMovement();
            double speed=d.horizontalDistance();
            if(speed>.10){
                boolean landing=!wet && tickCount>2;
                if(landing)level().playLocalSound(getX(),getY(),getZ(),SoundEvents.GENERIC_SPLASH,getSoundSource(),.85f,.82f,false);
                double s=Math.sin(Math.toRadians(getYRot())),c=Math.cos(Math.toRadians(getYRot()));
                double y=getY()+waterDepth()+.04;
                for(int i=0;i<(landing?22:2);i++){
                    double sign=(i%2==0?1:-1),z=random.nextDouble()*1.85-1.15;
                    level().addParticle(ParticleTypes.SPLASH,getX()+sign*c*.78-z*s,y,getZ()+sign*s*.78+z*c,
                        sign*c*.12-d.x*.12,landing?.28:.08,sign*s*.12-d.z*.12);
                }
            }
        }
        wet=now;
    }
}
