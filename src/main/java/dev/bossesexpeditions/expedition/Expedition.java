package dev.bossesexpeditions.expedition;

import dev.bossesexpeditions.BossesExpeditions;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;

import javax.annotation.Nullable;

/** Une expédition = une structure de Bosses'Rise, générée à la demande dans une dimension dédiée. */
public enum Expedition implements StringRepresentable {
    // id (= nom de la structure BFB), dimension
    YETI_HIDEOUT("yeti_hideout", DimKind.OVERWORLD),
    SANDWORM_NEST("sandworm_nest", DimKind.OVERWORLD),
    DRAGON_TOWER("dragon_tower", DimKind.OVERWORLD),
    UNDERWORLD_ARENA("underworld_arena", DimKind.NETHER),
    KRAKEN_SHIP("kraken_ship", DimKind.OCEAN);

    private final String id;
    private final DimKind dimension;
    private final ResourceLocation structure;

    Expedition(String id, DimKind dimension) {
        this.id = id;
        this.dimension = dimension;
        this.structure = ResourceLocation.fromNamespaceAndPath("block_factorys_bosses", id);
    }

    public String getId() {
        return id;
    }

    public DimKind getDimension() {
        return dimension;
    }

    public ResourceLocation getStructureLocation() {
        return structure;
    }

    @Override
    public String getSerializedName() {
        return id;
    }

    public MutableComponent displayName() {
        return Component.translatable("expedition." + BossesExpeditions.MODID + "." + id)
                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
    }

    @Nullable
    public static Expedition byId(String id) {
        for (Expedition e : values()) {
            if (e.id.equals(id)) return e;
        }
        return null;
    }
}
