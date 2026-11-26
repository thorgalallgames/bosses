package dev.bossesexpeditions.block;

import com.mojang.serialization.MapCodec;
import dev.bossesexpeditions.expedition.ExpeditionWorld;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Clic droit : téléporte au hub des expéditions. */
public class HubAnchorBlock extends Block {
    public static final MapCodec<HubAnchorBlock> CODEC = simpleCodec(HubAnchorBlock::new);

    public HubAnchorBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            ExpeditionWorld.enterHub(sp);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
