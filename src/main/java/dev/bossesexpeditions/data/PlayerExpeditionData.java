package dev.bossesexpeditions.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Données attachées à chaque joueur : cooldowns (fin en epoch-secondes) et point de retour. */
public record PlayerExpeditionData(Map<String, Long> cooldownEnds, Optional<ReturnPoint> returnPoint) {
    public static final PlayerExpeditionData EMPTY = new PlayerExpeditionData(Map.of(), Optional.empty());

    public static final Codec<PlayerExpeditionData> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.unboundedMap(Codec.STRING, Codec.LONG).optionalFieldOf("cooldowns", Map.of())
                    .forGetter(PlayerExpeditionData::cooldownEnds),
            ReturnPoint.CODEC.optionalFieldOf("return_point").forGetter(PlayerExpeditionData::returnPoint)
    ).apply(i, PlayerExpeditionData::new));

    public PlayerExpeditionData withCooldown(String expeditionId, long endEpochSeconds) {
        Map<String, Long> copy = new HashMap<>(cooldownEnds);
        copy.put(expeditionId, endEpochSeconds);
        return new PlayerExpeditionData(copy, returnPoint);
    }

    public PlayerExpeditionData withoutCooldown(String expeditionId) {
        Map<String, Long> copy = new HashMap<>(cooldownEnds);
        copy.remove(expeditionId);
        return new PlayerExpeditionData(copy, returnPoint);
    }

    public PlayerExpeditionData withReturn(ReturnPoint point) {
        return new PlayerExpeditionData(cooldownEnds, Optional.ofNullable(point));
    }
}
