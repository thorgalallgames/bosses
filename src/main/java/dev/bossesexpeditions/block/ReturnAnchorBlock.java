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

/** Clic droit dans le hub : retour à l'endroit d'où le joueur est venu. */
public class ReturnAnchorBlock extends Block {
    public static final MapCodec<ReturnAnchorBlock> CODEC = simpleCodec(ReturnAnchorBlock::new);

    public ReturnAnchorBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            ExpeditionWorld.leaveHub(sp);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
