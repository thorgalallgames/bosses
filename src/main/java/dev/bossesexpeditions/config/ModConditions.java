package dev.bossesexpeditions.config;

import com.mojang.serialization.MapCodec;
import dev.bossesexpeditions.BossesExpeditions;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public final class ModConditions {
    public static final DeferredRegister<MapCodec<? extends ICondition>> CODECS =
            DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, BossesExpeditions.MODID);

    public static final Supplier<MapCodec<HubAnchorRecipeCondition>> HUB_ANCHOR_RECIPE_ENABLED =
            CODECS.register("hub_anchor_recipe_enabled", () -> HubAnchorRecipeCondition.CODEC);

    private ModConditions() {}
}
