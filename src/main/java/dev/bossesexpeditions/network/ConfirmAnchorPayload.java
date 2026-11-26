package dev.bossesexpeditions.network;

import dev.bossesexpeditions.BossesExpeditions;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Client -> serveur : le joueur confirme vouloir quitter l'expédition via l'ancre en {@code pos}. */
public record ConfirmAnchorPayload(BlockPos pos) implements CustomPacketPayload {
    public static final Type<ConfirmAnchorPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(BossesExpeditions.MODID, "confirm_anchor"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ConfirmAnchorPayload> CODEC =
            StreamCodec.composite(BlockPos.STREAM_CODEC, ConfirmAnchorPayload::pos, ConfirmAnchorPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
