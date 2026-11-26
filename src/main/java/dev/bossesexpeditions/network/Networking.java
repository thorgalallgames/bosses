package dev.bossesexpeditions.network;

import dev.bossesexpeditions.block.ExpeditionAnchorBlock;
import dev.bossesexpeditions.expedition.DimKind;
import dev.bossesexpeditions.expedition.ExpeditionWorld;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class Networking {
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(ConfirmAnchorPayload.TYPE, ConfirmAnchorPayload.CODEC, Networking::handleConfirm);
    }

    private static void handleConfirm(ConfirmAnchorPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            if (!DimKind.isExpeditionDimension(player.level().dimension())) return;

            BlockPos pos = payload.pos();
            if (!pos.closerThan(player.blockPosition(), 8.0)) {
                player.displayClientMessage(Component.translatable("error.bosses_expeditions.expedition_anchor.too_far"), true);
                return;
            }
            if (!(player.level().getBlockState(pos).getBlock() instanceof ExpeditionAnchorBlock)) {
                player.displayClientMessage(Component.translatable("error.bosses_expeditions.expedition_anchor.not_anchor"), true);
                return;
            }
            ExpeditionWorld.teleportToHub(player);
        });
    }

    private Networking() {}
}
