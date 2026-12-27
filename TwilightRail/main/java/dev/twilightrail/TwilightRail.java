package dev.twilightrail;

import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.*;

@Mod(TwilightRail.ID)
public final class TwilightRail {
    public static final String ID = "twilightrail";
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);
    public static final DeferredBlock<Block> STEAM = drive("steam", 80);
    public static final DeferredBlock<Block> DIESEL = drive("diesel", 120);
    public static final DeferredBlock<Block> ELECTRIC = drive("electric", 160);

    private static DeferredBlock<Block> drive(String name, int limit) {
        var block = BLOCKS.register(name, () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)
            .strength(3.5F, 6).noOcclusion()));
        ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()) {
            @Override public void appendHoverText(ItemStack stack, TooltipContext context,
                    List<Component> lines, TooltipFlag flag) {
                lines.add(Component.translatable("tooltip.twilightrail.limit", limit).withStyle(ChatFormatting.GOLD));
                lines.add(Component.translatable("tooltip.twilightrail.mount").withStyle(ChatFormatting.GRAY));
                lines.add(Component.translatable("tooltip.twilightrail.rule").withStyle(ChatFormatting.GRAY));
            }
        });
        return block;
    }

    public TwilightRail(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TABS.register("workshop", () -> CreativeModeTab.builder()
            .title(Component.translatable("tab.twilightrail.workshop"))
            .icon(() -> new ItemStack(STEAM.get()))
            .displayItems((parameters, out) -> {
                out.accept(STEAM.get()); out.accept(DIESEL.get()); out.accept(ELECTRIC.get());
                for (String key : List.of("track", "track_station", "railway_casing", "controls",
                        "brown_seat", "super_glue", "wrench", "schedule", "track_signal", "track_observer",
                        "train_door", "train_trapdoor", "steam_whistle", "display_board", "display_link")) {
                    var item = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("create", key));
                    if (item != Items.AIR) out.accept(item);
                }
            }).build());
        TABS.register(bus);
    }
}
