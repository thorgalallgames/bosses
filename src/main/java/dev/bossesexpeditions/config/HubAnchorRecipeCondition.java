package dev.bossesexpeditions.config;

import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.common.conditions.ICondition;

public record HubAnchorRecipeCondition() implements ICondition {
    public static final MapCodec<HubAnchorRecipeCondition> CODEC = MapCodec.unit(new HubAnchorRecipeCondition());

    @Override
    public boolean test(IContext context) {
        return ExpeditionConfig.CONFIG.hubAnchorRecipeEnabled.get();
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
