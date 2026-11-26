package dev.bossesexpeditions.expedition;

import dev.bossesexpeditions.config.ExpeditionConfig;
import dev.bossesexpeditions.data.ModAttachments;
import dev.bossesexpeditions.data.PlayerExpeditionData;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import javax.annotation.Nullable;
import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Map;

/** Gère les lobbies actifs (un par expédition à la fois) et les cooldowns des joueurs. */
public final class ExpeditionManager {
    private static final Map<Expedition, ExpeditionLobby> LOBBIES = new EnumMap<>(Expedition.class);

    @Nullable
    public static ExpeditionLobby lobbyOf(ServerPlayer player) {
        for (ExpeditionLobby l : LOBBIES.values()) {
            if (l.contains(player)) return l;
        }
        return null;
    }

    public static void join(ServerPlayer player, Expedition expedition) {
        join(player, expedition, false);
    }

    public static void join(ServerPlayer player, Expedition expedition, boolean ignoreCooldown) {
        MinecraftServer server = player.getServer();
        if (server == null) return;

        ExpeditionLobby current = lobbyOf(player);
        if (current != null) {
            if (current.expedition() != expedition) {
                player.displayClientMessage(Component.translatable("error.bosses_expeditions.already_in_lobby"), true);
            }
            return;
        }

        if (!ignoreCooldown) {
            long remaining = cooldownRemaining(player, expedition);
            if (remaining > 0) {
                player.displayClientMessage(Component.translatable("error.bosses_expeditions.expedition_cooldown")
                        .append(formatDuration(remaining)), true);
                return;
            }
        }

        ExpeditionLobby lobby = LOBBIES.get(expedition);
        if (lobby != null) {
            if (!lobby.isOpen() || lobby.size() >= ExpeditionConfig.CONFIG.maxPlayers.get()) {
                player.displayClientMessage(Component.translatable("error.bosses_expeditions.lobby_closed"), true);
                return;
            }
        } else {
            try {
                lobby = new ExpeditionLobby(expedition, server);
            } catch (ExpeditionException e) {
                player.sendSystemMessage(e.component());
                return;
            }
            LOBBIES.put(expedition, lobby);
        }

        lobby.add(player);
        int cooldown = ExpeditionConfig.CONFIG.cooldownSeconds.get();
        if (cooldown > 0 && !ignoreCooldown) {
            PlayerExpeditionData d = player.getData(ModAttachments.PLAYER_DATA);
            player.setData(ModAttachments.PLAYER_DATA,
                    d.withCooldown(expedition.getId(), Instant.now().getEpochSecond() + cooldown));
        }
    }

    /** Retire le joueur de son lobby éventuel. */
    public static void leave(ServerPlayer player) {
        ExpeditionLobby lobby = lobbyOf(player);
        if (lobby == null) return;
        lobby.remove(player);
        if (ExpeditionConfig.CONFIG.resetCooldownWhenLeavingLobby.get()) {
            refundCooldown(player, lobby.expedition());
        }
    }

    public static void refundCooldown(ServerPlayer player, Expedition expedition) {
        PlayerExpeditionData d = player.getData(ModAttachments.PLAYER_DATA);
        player.setData(ModAttachments.PLAYER_DATA, d.withoutCooldown(expedition.getId()));
    }

    public static long cooldownRemaining(ServerPlayer player, Expedition expedition) {
        Long end = player.getData(ModAttachments.PLAYER_DATA).cooldownEnds().get(expedition.getId());
        if (end == null) return 0;
        return Math.max(0, end - Instant.now().getEpochSecond());
    }

    public static void tick(MinecraftServer server) {
        if (LOBBIES.isEmpty()) return;
        for (Expedition e : new ArrayList<>(LOBBIES.keySet())) {
            ExpeditionLobby lobby = LOBBIES.get(e);
            try {
                if (lobby.tick()) LOBBIES.remove(e);
            } catch (RuntimeException ex) {
                dev.bossesexpeditions.BossesExpeditions.LOGGER.error("Erreur dans le lobby {}", e.getId(), ex);
                LOBBIES.remove(e);
            }
        }
    }

    public static void clear() {
        LOBBIES.clear();
    }

    private static String formatDuration(long seconds) {
        return String.format("%02d:%02d:%02d", seconds / 3600, (seconds / 60) % 60, seconds % 60);
    }

    private ExpeditionManager() {}
}
