package dev.bossesexpeditions.expedition;

import dev.bossesexpeditions.BossesExpeditions;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

public final class ExpeditionEvents {

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        try {
            ExpeditionWorld.ensureHub(event.getServer());
        } catch (RuntimeException e) {
            BossesExpeditions.LOGGER.error("Impossible de préparer le hub des expéditions", e);
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        ExpeditionManager.clear();
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        ExpeditionManager.tick(event.getServer());
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ExpeditionManager.leave(player);
        }
    }

    /** Mourir dans une expédition n'est pas fatal : on soigne le joueur et on le renvoie au hub. */
    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!DimKind.isExpeditionDimension(player.level().dimension())) return;

        event.setCanceled(true);
        player.setHealth(player.getMaxHealth());
        player.getFoodData().eat(20, 1.0F);
        player.clearFire();
        player.removeAllEffects();
        player.fallDistance = 0.0F;
        player.connection.send(new ClientboundSetTitleTextPacket(
                Component.translatable("gui.bosses_expeditions.death_in_expedition")));
        ExpeditionManager.leave(player);
        ExpeditionWorld.teleportToHub(player);
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        ExpeditionCommand.register(event.getDispatcher());
    }

    private ExpeditionEvents() {}
}
