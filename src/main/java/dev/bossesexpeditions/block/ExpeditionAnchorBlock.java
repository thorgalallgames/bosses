package dev.bossesexpeditions.block;

import com.mojang.serialization.MapCodec;
import dev.bossesexpeditions.client.ClientHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Clic droit dans une expédition : ouvre une confirmation pour retourner au hub. */
public class ExpeditionAnchorBlock extends Block {
    public static final MapCodec<ExpeditionAnchorBlock> CODEC = simpleCodec(ExpeditionAnchorBlock::new);

    public ExpeditionAnchorBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide) {
            ClientHooks.openLeaveConfirmation(pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
