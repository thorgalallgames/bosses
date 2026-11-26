package dev.bossesexpeditions;

import dev.bossesexpeditions.block.ExpeditionPortalBlock;
import dev.bossesexpeditions.expedition.Expedition;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(BossesExpeditions.MODID);

    public static final DeferredItem<BlockItem> HUB_ANCHOR = ITEMS.registerSimpleBlockItem(ModBlocks.HUB_ANCHOR);
    public static final DeferredItem<BlockItem> RETURN_ANCHOR = ITEMS.registerSimpleBlockItem(ModBlocks.RETURN_ANCHOR);
    public static final DeferredItem<BlockItem> EXPEDITION_ANCHOR = ITEMS.registerSimpleBlockItem(ModBlocks.EXPEDITION_ANCHOR);
    public static final DeferredItem<BlockItem> EXPEDITION_PORTAL = ITEMS.registerSimpleBlockItem(ModBlocks.EXPEDITION_PORTAL);

    public static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() != CreativeModeTabs.FUNCTIONAL_BLOCKS) return;
        event.accept(HUB_ANCHOR.get());
        event.accept(RETURN_ANCHOR.get());
        event.accept(EXPEDITION_ANCHOR.get());
        for (Expedition e : Expedition.values()) {
            ItemStack stack = new ItemStack(EXPEDITION_PORTAL.get());
            stack.set(DataComponents.BLOCK_STATE,
                    BlockItemStateProperties.EMPTY.with(ExpeditionPortalBlock.EXPEDITION, e));
            event.accept(stack);
        }
    }

    private ModItems() {}
}
