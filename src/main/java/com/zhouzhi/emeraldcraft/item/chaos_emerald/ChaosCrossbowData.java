package com.zhouzhi.emeraldcraft.item.chaos_emerald;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record ChaosCrossbowData(float baseDamage, int durabilityBonus) {
    public static final Codec<ChaosCrossbowData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.FLOAT.fieldOf("base_damage").forGetter(ChaosCrossbowData::baseDamage),
            Codec.INT.fieldOf("durability_bonus").forGetter(ChaosCrossbowData::durabilityBonus)
    ).apply(instance, ChaosCrossbowData::new));

    public static final StreamCodec<ByteBuf, ChaosCrossbowData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, ChaosCrossbowData::baseDamage,
            ByteBufCodecs.VAR_INT, ChaosCrossbowData::durabilityBonus,
            ChaosCrossbowData::new);
}
