package dev.bossesexpeditions.expedition;

import dev.bossesexpeditions.config.ExpeditionConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Salle d'attente d'une expédition : la structure se génère dès la création, les joueurs ont
 * {@code expeditionLobbyDuration} secondes pour rejoindre, puis tout le monde est téléporté.
 */
public final class ExpeditionLobby {
    private final Expedition expedition;
    private final MinecraftServer server;
    private final GenerationJob job;
    private final Set<UUID> players = new LinkedHashSet<>();
    private final ServerBossEvent bar;
    private int ticksLeft;
    private int tickCounter = 0;
    private boolean generated = false;

    public ExpeditionLobby(Expedition expedition, MinecraftServer server) throws ExpeditionException {
        this.expedition = expedition;
        this.server = server;
        this.job = GenerationJob.create(server, expedition);
        this.ticksLeft = ExpeditionConfig.CONFIG.lobbySeconds.get() * 20;
        this.bar = new ServerBossEvent(Component.translatable("gui.bosses_expeditions.expedition_loading"),
                BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS);
        this.bar.setProgress(0.0F);
    }

    public Expedition expedition() {
        return expedition;
    }

    public boolean contains(ServerPlayer p) {
        return players.contains(p.getUUID());
    }

    public int size() {
        return players.size();
    }

    /** Le lobby accepte de nouveaux joueurs tant que le délai n'est pas écoulé. */
    public boolean isOpen() {
        return ticksLeft > 0;
    }

    public void add(ServerPlayer p) {
        players.add(p.getUUID());
        if (!generated) bar.addPlayer(p);
        refreshDisplay();
    }

    public void remove(ServerPlayer p) {
        players.remove(p.getUUID());
        bar.removePlayer(p);
        refreshDisplay();
    }

    /** @return true quand le lobby est terminé (lancé, abandonné ou en échec) et doit être supprimé. */
    public boolean tick() {
        players.removeIf(id -> server.getPlayerList().getPlayer(id) == null);
        if (players.isEmpty()) {
            close();
            return true;
        }

        if (!generated) {
            job.tick();
            bar.setProgress(job.progress());
            if (job.isFailed()) {
                for (UUID id : players) {
                    ServerPlayer p = server.getPlayerList().getPlayer(id);
                    if (p != null) {
                        p.sendSystemMessage(Component.translatable("error.bosses_expeditions.structure_generation_failed"));
                        ExpeditionManager.refundCooldown(p, expedition);
                    }
                }
                close();
                return true;
            }
            if (job.isDone()) {
                generated = true;
                bar.removeAllPlayers();
                bar.setVisible(false);
            }
        }

        if (ticksLeft > 0) ticksLeft--;
        if (++tickCounter % 20 == 0) refreshDisplay();

        if (generated && ticksLeft <= 0 && job.spawn() != null) {
            launch();
            return true;
        }
        return false;
    }

    private void launch() {
        SpawnPoint s = job.spawn();
        for (UUID id : players) {
            ServerPlayer p = server.getPlayerList().getPlayer(id);
            if (p != null) {
                p.teleportTo(job.level(), s.x(), s.y(), s.z(), s.yaw(), 0.0F);
            }
        }
        players.clear();
        close();
    }

    private void close() {
        bar.removeAllPlayers();
        bar.setVisible(false);
        job.release();
        ExpeditionWorld.setDisplay(server, expedition, idleText(expedition));
    }

    // ------------------------------------------------------------------ texte flottant

    public static Component idleText(Expedition e) {
        return Component.empty()
                .append(e.displayName())
                .append("\n")
                .append(Component.translatable("display.bosses_expeditions.step_in").withStyle(ChatFormatting.GRAY));
    }

    private void refreshDisplay() {
        MutableComponent text = Component.empty().append(expedition.displayName()).append("\n");
        text.append(Component.translatable("display.bosses_expeditions.players",
                players.size(), ExpeditionConfig.CONFIG.maxPlayers.get()).withStyle(ChatFormatting.YELLOW));
        for (UUID id : players) {
            ServerPlayer p = server.getPlayerList().getPlayer(id);
            if (p != null) {
                text.append(Component.literal("\n - ").withStyle(ChatFormatting.DARK_GRAY))
                        .append(p.getName().copy().withStyle(ChatFormatting.WHITE));
            }
        }
        text.append("\n");
        if (!generated) {
            text.append(Component.translatable("display.bosses_expeditions.generating").withStyle(ChatFormatting.LIGHT_PURPLE));
        } else if (ticksLeft > 0) {
            text.append(Component.translatable("display.bosses_expeditions.starting_in", (ticksLeft + 19) / 20)
                    .withStyle(ChatFormatting.GREEN));
        }
        ExpeditionWorld.setDisplay(server, expedition, text);
    }
}
