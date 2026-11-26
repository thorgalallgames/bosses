package dev.bossesexpeditions;

import com.mojang.logging.LogUtils;
import dev.bossesexpeditions.config.ExpeditionConfig;
import dev.bossesexpeditions.config.ModConditions;
import dev.bossesexpeditions.data.ModAttachments;
import dev.bossesexpeditions.expedition.ExpeditionEvents;
import dev.bossesexpeditions.network.Networking;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(BossesExpeditions.MODID)
public class BossesExpeditions {
    public static final String MODID = "bosses_expeditions";
    public static final Logger LOGGER = LogUtils.getLogger();

    public BossesExpeditions(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, ExpeditionConfig.SPEC);

        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModAttachments.ATTACHMENTS.register(modBus);
        ModConditions.CODECS.register(modBus);

        modBus.addListener(ModItems::addToCreativeTab);
        modBus.addListener(Networking::register);

        NeoForge.EVENT_BUS.register(ExpeditionEvents.class);
        LOGGER.info("Bosses' Rise Expeditions initialized!");
    }
}
