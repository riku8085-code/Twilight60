package dev.dropgather;

import java.util.*;
import dev.dropgather.mixin.ItemMerge;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@Mod("frontdrops")
public final class FrontDrops {
    // Vanilla has already broken the first block by the time the chain request arrives.
    // Remember its actual drops briefly, never query the surrounding area for item entities.
    private record Key(ServerLevel level, ServerPlayer player, BlockPos pos) {}
    private record Recent(Block block, int tick, List<ItemEntity> items) {}
    private static final LinkedHashMap<Key,Recent> RECENT=new LinkedHashMap<>();
    private static final int WINDOW=40;
    private static final class Chain {
        final Key first;
        final Block block;
        final List<ItemEntity> extras=new ArrayList<>();
        boolean extended;
        Chain(Key k,Block b){first=k;block=b;}
    }
    private static Chain active;

    public FrontDrops(){
        var bus=NeoForge.EVENT_BUS;
        bus.addListener(EventPriority.LOWEST,BlockDropsEvent.class,FrontDrops::drops);
        bus.addListener(ServerTickEvent.Post.class,event->{
            active=null;
            int tick=event.getServer().getTickCount();
            var it=RECENT.values().iterator();
            while(it.hasNext()){
                if(tick-it.next().tick<=WINDOW)break;
                it.remove();
            }
        });
        bus.addListener(ServerStoppedEvent.class,e->{RECENT.clear();active=null;});
    }

    private static void drops(BlockDropsEvent e){
        if(!(e.getBreaker() instanceof ServerPlayer p)||e.getDrops()==null||p.isSpectator())return;
        var level=e.getLevel();
        if(!level.getServer().isSameThread())return;
        if(active!=null && active.first.level==level && active.first.player==p){
            if(!e.getPos().equals(active.first.pos))active.extended=true;
            active.extras.addAll(e.getDrops());
        }else if(!e.getDrops().isEmpty()){
            Key key=new Key(level,p,e.getPos().immutable());
            RECENT.remove(key);
            RECENT.put(key,new Recent(e.getState().getBlock(),level.getServer().getTickCount(),List.copyOf(e.getDrops())));
        }
    }

    public static void begin(Level l,Player p,BlockPos origin,Block block){
        if(l instanceof ServerLevel level && p instanceof ServerPlayer player && p.level()==l
                && level.getServer().isSameThread() && origin!=null){
            active=new Chain(new Key(level,player,origin.immutable()),block);
        }
    }

    public static void finish(Level l,Player p){
        Chain batch=active;
        active=null;
        if(batch==null||batch.first.level!=l||batch.first.player!=p||!p.isAlive()||p.level()!=l)return;
        var first=RECENT.remove(batch.first);
        if(!batch.extended)return;
        var sl=batch.first.level;
        if(first!=null&&first.block==batch.block&&sl.getServer().getTickCount()-first.tick<=WINDOW)
            batch.extras.addAll(first.items);
        if(batch.extras.isEmpty())return;
        var destination=landing(sl,p);
        if(destination==null)return;
        var stacks=new IdentityHashMap<Item,ItemEntity>();
        for(ItemEntity entity:batch.extras){
            if(!entity.isAlive()||entity.level()!=l||sl.getEntity(entity.getId())!=entity||entity.getItem().isEmpty())continue;
            entity.setPos(destination);
            entity.setDeltaMovement(Vec3.ZERO);
            entity.fallDistance=0;
            entity.hurtMarked=true;
            // Use Minecraft's merge rules for stack size, item components, owner, age and pickup delay.
            if(!((ItemMerge)entity).frontdrops$canMerge())continue;
            var type=entity.getItem().getItem();
            var other=stacks.get(type);
            if(other!=null && other!=entity && other.isAlive() && ((ItemMerge)other).frontdrops$canMerge())
                ((ItemMerge)other).frontdrops$merge(entity);
            if(entity.isAlive())stacks.put(type,entity);
        }
    }

    private static Vec3 landing(ServerLevel level,Player player){
        Vec3 dir=Vec3.directionFromRotation(0,player.getYRot());
        Vec3 feet=player.position().add(0,.06,0);
        // Move closer when a wall, a ledge or a damaging block occupies the preferred spot.
        for(double distance:new double[]{.95,.60,.32,0}){
            var target=feet.add(dir.scale(distance));
            var box=new AABB(target.x-.15,target.y,target.z-.15,target.x+.15,target.y+.29,target.z+.15);
            if(!level.getWorldBorder().isWithinBounds(box)||!level.hasChunkAt(BlockPos.containing(target)))continue;
            if(!level.noCollision(box.expandTowards(feet.subtract(target))))continue;
            // The centre has to stand on solid ground, not just overlap the rim of a shaft.
            var support=box.deflate(.13,0,.13);
            double offset=Shapes.collide(Direction.Axis.Y,support,level.getBlockCollisions(null,support.expandTowards(0,-.4,0)),-.4);
            if(offset<=-.4)continue;
            boolean safe=true;
            for(var pos:BlockPos.betweenClosed(BlockPos.containing(box.minX,box.minY+offset-.02,box.minZ),
                    BlockPos.containing(box.maxX,box.maxY,box.maxZ))){
                var state=level.getBlockState(pos);
                if(!state.getFluidState().isEmpty()||state.is(BlockTags.FIRE)||state.is(BlockTags.CAMPFIRES)
                        ||state.is(Blocks.CACTUS)||state.is(Blocks.MAGMA_BLOCK)||state.is(Blocks.POWDER_SNOW)
                        ||state.is(Blocks.NETHER_PORTAL)||state.is(Blocks.END_PORTAL)||state.is(Blocks.END_GATEWAY)){
                    safe=false;break;
                }
            }
            if(safe)return target;
        }
        return null;
    }
}
