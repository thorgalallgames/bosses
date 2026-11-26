package dev.bossesexpeditions.block;

import com.mojang.serialization.MapCodec;
import dev.bossesexpeditions.expedition.Expedition;
import dev.bossesexpeditions.expedition.ExpeditionManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/** Portail du hub : y entrer inscrit le joueur au lobby de l'expédition correspondante. */
public class ExpeditionPortalBlock extends Block {
    public static final MapCodec<ExpeditionPortalBlock> CODEC = simpleCodec(ExpeditionPortalBlock::new);
    public static final EnumProperty<Expedition> EXPEDITION = EnumProperty.create("expedition", Expedition.class);

    public ExpeditionPortalBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(EXPEDITION, Expedition.values()[0]));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(EXPEDITION);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide || !(entity instanceof ServerPlayer player)) return;
        // Évite de spammer les messages : une tentative toutes les 10 ticks
        if (player.tickCount % 10 != 0) return;
        ExpeditionManager.join(player, state.getValue(EXPEDITION));
    }
}
