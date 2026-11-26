package dev.bossesexpeditions.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;

/** Où ramener un joueur quand il quitte le hub. */
public record ReturnPoint(ResourceLocation dimension, double x, double y, double z, float yRot) {
    public static final Codec<ReturnPoint> CODEC = RecordCodecBuilder.create(i -> i.group(
            ResourceLocation.CODEC.fieldOf("dimension").forGetter(ReturnPoint::dimension),
            Codec.DOUBLE.fieldOf("x").forGetter(ReturnPoint::x),
            Codec.DOUBLE.fieldOf("y").forGetter(ReturnPoint::y),
            Codec.DOUBLE.fieldOf("z").forGetter(ReturnPoint::z),
            Codec.FLOAT.fieldOf("yRot").forGetter(ReturnPoint::yRot)
    ).apply(i, ReturnPoint::new));
}
