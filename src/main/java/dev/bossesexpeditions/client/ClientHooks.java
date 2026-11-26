package dev.bossesexpeditions.client;

import dev.bossesexpeditions.network.ConfirmAnchorPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/** Code exclusivement client (appelé uniquement quand level.isClientSide). */
public final class ClientHooks {
    public static void openLeaveConfirmation(BlockPos anchorPos) {
        Minecraft mc = Minecraft.getInstance();
        mc.setScreen(new ConfirmScreen(
                confirmed -> {
                    mc.setScreen(null);
                    if (confirmed) {
                        PacketDistributor.sendToServer(new ConfirmAnchorPayload(anchorPos));
                    }
                },
                Component.translatable("gui.bosses_expeditions.expedition_anchor.confirm.title"),
                Component.translatable("gui.bosses_expeditions.expedition_anchor.confirm.message")));
    }

    private ClientHooks() {}
}
