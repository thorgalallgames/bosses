package dev.bossesexpeditions.config;

import dev.bossesexpeditions.expedition.Expedition;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

import java.util.EnumMap;
import java.util.Map;

public final class ExpeditionConfig {
    public static final ExpeditionConfig CONFIG;
    public static final ModConfigSpec SPEC;

    static {
        Pair<ExpeditionConfig, ModConfigSpec> pair = new ModConfigSpec.Builder().configure(ExpeditionConfig::new);
        CONFIG = pair.getLeft();
        SPEC = pair.getRight();
    }

    public final ModConfigSpec.IntValue maxPlayers;
    public final ModConfigSpec.IntValue lobbySeconds;
    public final ModConfigSpec.IntValue cooldownSeconds;
    public final ModConfigSpec.BooleanValue resetCooldownWhenLeavingLobby;
    public final ModConfigSpec.IntValue structureDistanceChunks;
    public final ModConfigSpec.BooleanValue hubAnchorRecipeEnabled;
    public final ModConfigSpec.IntValue generationBatchSize;
    public final ModConfigSpec.IntValue boundaryMargin;
    public final Map<Expedition, ModConfigSpec.ConfigValue<String>> spawnOffsets = new EnumMap<>(Expedition.class);

    private ExpeditionConfig(ModConfigSpec.Builder b) {
        maxPlayers = b.comment("Nombre maximal de joueurs dans une expédition.")
                .defineInRange("maxExpeditionPlayerCount", 4, 1, 100);
        lobbySeconds = b.comment("Secondes pendant lesquelles le lobby reste ouvert aux autres joueurs. À 0, personne ne peut rejoindre.")
                .defineInRange("expeditionLobbyDuration", 30, 0, Integer.MAX_VALUE);
        cooldownSeconds = b.comment("Secondes d'attente avant de pouvoir refaire la même expédition (0 = pas de cooldown).\n"
                        + "Le cooldown continue de s'écouler quand le joueur est hors ligne ou le serveur arrêté.")
                .defineInRange("expeditionCooldown", 3600, 0, Integer.MAX_VALUE);
        resetCooldownWhenLeavingLobby = b.comment("Réinitialise le cooldown si le joueur quitte le lobby avant le départ.")
                .define("resetExpeditionCooldownWhenLeavingDuringLobby", true);
        structureDistanceChunks = b.comment("Distance, en chunks, entre deux structures d'expédition.")
                .defineInRange("distanceBetweenExpeditionStructures", 100, 10, Integer.MAX_VALUE);
        hubAnchorRecipeEnabled = b.comment("Active la recette de l'ancre du hub. Désactive-la si tu fournis un autre moyen d'accéder au hub.")
                .define("hubAnchorRecipeEnabled", true);
        generationBatchSize = b.comment("Nombre de chunks de structure générés par tick. Plus haut = chargement plus court mais pics de lag.")
                .defineInRange("structureGenerationBatchSize", 4, 1, 64);
        boundaryMargin = b.comment("Marge (en blocs) entre la structure et la barrière mortelle qui l'entoure.")
                .defineInRange("structureBoundaryMargin", 24, 4, 256);

        b.comment("Point d'arrivée des joueurs dans chaque expédition.\n"
                + "'auto' = recherche automatique d'un sol sûr près du bord sud de la structure.\n"
                + "Ou 'dx dy dz yaw' : décalage depuis le coin minimum de la boîte englobante de la structure.").push("teleportOffsets");
        for (Expedition e : Expedition.values()) {
            spawnOffsets.put(e, b.define(e.getId(), "auto", o -> o instanceof String s && SpawnOffset.isValid(s)));
        }
        b.pop();
    }
}
