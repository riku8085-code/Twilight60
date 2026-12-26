package dev.warppipes;

import buildcraft.lib.internal.mj.MjCapabilities;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.common.world.chunk.*;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.capabilities.*;
import net.neoforged.neoforge.registries.*;

@Mod(WarpPipes.ID)
public final class WarpPipes {
    public static final String ID="warppipes";
    static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks(ID);
    static final DeferredRegister.Items ITEMS=DeferredRegister.createItems(ID);
    static final DeferredRegister<BlockEntityType<?>> TYPES=DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE,ID);
    static final DeferredRegister<MenuType<?>> MENUS=DeferredRegister.create(Registries.MENU,ID);
    public static final DeferredBlock<PipeBlock> ITEM=BLOCKS.register("item_warp_pipe",PipeBlock::new);
    public static final DeferredBlock<PipeBlock> POWER=BLOCKS.register("mj_warp_pipe",PipeBlock::new);
    static final DeferredItem<BlockItem> CARGO=ITEMS.registerSimpleBlockItem("item_warp_pipe",ITEM);
    static final DeferredItem<BlockItem> ENERGY=ITEMS.registerSimpleBlockItem("mj_warp_pipe",POWER);
    static final DeferredHolder<BlockEntityType<?>,BlockEntityType<Port>> TILE=
        TYPES.register("warp_pipe",()->BlockEntityType.Builder.of(Port::new, ITEM.get(), POWER.get()).build(null));
    public static final DeferredHolder<MenuType<?>,MenuType<WarpMenu>> MENU=
        MENUS.register("warp_pipe",()->IMenuTypeExtension.create(WarpMenu::new));
    static final TicketController TICKETS=new TicketController(ResourceLocation.fromNamespaceAndPath(ID,"endpoints"),Links::validate);

    public WarpPipes(IEventBus bus) {
        BLOCKS.register(bus); ITEMS.register(bus); TYPES.register(bus); MENUS.register(bus);
        bus.addListener(RegisterTicketControllersEvent.class,e->e.register(TICKETS));
        bus.addListener(BuildCreativeModeTabContentsEvent.class,e->{
            if(e.getTabKey().location().getPath().equals("functional_blocks")){e.accept(CARGO.get()); e.accept(ENERGY.get());}
        });
        bus.addListener(RegisterCapabilitiesEvent.class,e->{
            var t=TILE.get();
            e.registerBlockEntity(Capabilities.ItemHandler.BLOCK,t,(p,d)->p.power?null:p.goods);
            // BCCE 8.0.35 uses API v2 for engines and its MJ capabilities for kinesis pipes.
            e.registerBlockEntity(MjCapabilities.CAP_CONNECTOR,t,(p,d)->p.power?p.bridge:null);
            e.registerBlockEntity(MjCapabilities.CAP_RECEIVER,t,(p,d)->p.canInsert()?p.bridge:null);
            e.registerBlockEntity(MjCapabilities.CAP_REDSTONE_RECEIVER,t,(p,d)->p.canInsert()?p.bridge:null);
        });
        NeoForge.EVENT_BUS.addListener(LevelTickEvent.Post.class,e->{
            if(e.getLevel() instanceof ServerLevel l){
                var links=Links.get(l);
                if(l.getGameTime()%100==0)links.audit(l);
                links.refresh(l);
            }
        });
    }

    public static final class PipeBlock extends Block implements EntityBlock {
        static final VoxelShape SHAPE=Shapes.or(box(2,2,2,14,14,14),box(0,4,4,16,12,12),
                box(4,0,4,12,16,12),box(4,4,0,12,12,16));
        PipeBlock(){super(Properties.of().strength(2.5f,6).sound(SoundType.COPPER)
                .pushReaction(PushReaction.BLOCK).noOcclusion().lightLevel(s->5));}
        @Override protected VoxelShape getShape(BlockState s,BlockGetter w,BlockPos p,CollisionContext c){return SHAPE;}
        @Override public Port newBlockEntity(BlockPos pos,BlockState s){return new Port(pos,s);}
        @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l,BlockState s,BlockEntityType<T> t){
            return !l.isClientSide && t==TILE.get() ? (world,pos,state,tile)->((Port)tile).tick((ServerLevel)world):null;
        }
        @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos pos,Player p,BlockHitResult hit){
            if(!l.isClientSide && l.getBlockEntity(pos) instanceof Port tile && tile.usable(p))
                p.openMenu(tile,buf->buf.writeBoolean(tile.power).writeInt(tile.selection()));
            return InteractionResult.sidedSuccess(l.isClientSide);
        }
        @Override protected void onRemove(BlockState old,Level l,BlockPos pos,BlockState now,boolean moving){
            if(!old.is(now.getBlock()) && l instanceof ServerLevel sl && l.getBlockEntity(pos) instanceof Port tile)
                tile.detach(sl);
            super.onRemove(old,l,pos,now,moving);
        }
    }
}
