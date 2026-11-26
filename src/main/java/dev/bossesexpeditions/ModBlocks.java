package dev.bossesexpeditions;

import dev.bossesexpeditions.block.ExpeditionAnchorBlock;
import dev.bossesexpeditions.block.ExpeditionPortalBlock;
import dev.bossesexpeditions.block.HubAnchorBlock;
import dev.bossesexpeditions.block.ReturnAnchorBlock;
import dev.bossesexpeditions.block.VoidDeathBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(BossesExpeditions.MODID);

    /** Ancre craftable : permet d'entrer dans le hub. */
    public static final DeferredBlock<HubAnchorBlock> HUB_ANCHOR = BLOCKS.registerBlock("hub_anchor",
            HubAnchorBlock::new,
            BlockBehaviour.Properties.of().strength(5.0F, 1200.0F).requiresCorrectToolForDrops()
                    .sound(SoundType.STONE).lightLevel(s -> 10));

    /** Dans le hub : ramène le joueur là où il était avant d'entrer. */
    public static final DeferredBlock<ReturnAnchorBlock> RETURN_ANCHOR = BLOCKS.registerBlock("return_anchor",
            ReturnAnchorBlock::new,
            BlockBehaviour.Properties.of().strength(-1.0F, 3600000.0F).noLootTable()
                    .sound(SoundType.STONE).lightLevel(s -> 10));

    /** Dans une expédition : permet d'abandonner et de retourner au hub. */
    public static final DeferredBlock<ExpeditionAnchorBlock> EXPEDITION_ANCHOR = BLOCKS.registerBlock("expedition_anchor",
            ExpeditionAnchorBlock::new,
            BlockBehaviour.Properties.of().strength(-1.0F, 3600000.0F).noLootTable()
                    .sound(SoundType.STONE).lightLevel(s -> 12));

    /** Portail du hub, un par expédition (propriété "expedition"). */
    public static final DeferredBlock<ExpeditionPortalBlock> EXPEDITION_PORTAL = BLOCKS.registerBlock("expedition_portal",
            ExpeditionPortalBlock::new,
            BlockBehaviour.Properties.of().strength(-1.0F, 3600000.0F).noLootTable()
                    .noCollission().noOcclusion().lightLevel(s -> 11));

    /** Barrière invisible qui renvoie au hub quiconque la touche. */
    public static final DeferredBlock<VoidDeathBlock> VOID_DEATH = BLOCKS.registerBlock("void_death_block",
            VoidDeathBlock::new,
            BlockBehaviour.Properties.of().strength(-1.0F, 3600000.0F).noLootTable()
                    .noCollission().noOcclusion());

    private ModBlocks() {}
}
