package dev.bossesexpeditions.expedition;

import net.minecraft.network.chat.Component;

/** Erreur de démarrage d'expédition, porteuse d'une clé de traduction. */
public class ExpeditionException extends Exception {
    private final String translationKey;

    public ExpeditionException(String translationKey) {
        super(translationKey);
        this.translationKey = translationKey;
    }

    public Component component() {
        return Component.translatable(translationKey);
    }
}
