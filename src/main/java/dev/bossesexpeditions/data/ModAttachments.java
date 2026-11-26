package dev.bossesexpeditions.data;

import dev.bossesexpeditions.BossesExpeditions;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public final class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, BossesExpeditions.MODID);

    public static final Supplier<AttachmentType<PlayerExpeditionData>> PLAYER_DATA =
            ATTACHMENTS.register("player_data", () -> AttachmentType
                    .builder(() -> PlayerExpeditionData.EMPTY)
                    .serialize(PlayerExpeditionData.CODEC)
                    .copyOnDeath()
                    .build());

    private ModAttachments() {}
}
