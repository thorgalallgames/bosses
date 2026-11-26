package dev.bossesexpeditions.expedition;

import dev.bossesexpeditions.BossesExpeditions;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

/** Les trois dimensions d'expédition : la plate (hub + surface), le Nether et l'océan. */
public enum DimKind {
    OVERWORLD("expedition_world"),
    NETHER("expedition_world_nether"),
    OCEAN("expedition_world_ocean");

    private final ResourceKey<Level> key;

    DimKind(String path) {
        this.key = ResourceKey.create(Registries.DIMENSION,
                ResourceLocation.fromNamespaceAndPath(BossesExpeditions.MODID, path));
    }

    public ResourceKey<Level> key() {
        return key;
    }

    public static boolean isExpeditionDimension(ResourceKey<Level> dimension) {
        for (DimKind kind : values()) {
            if (kind.key.equals(dimension)) return true;
        }
        return false;
    }
}
