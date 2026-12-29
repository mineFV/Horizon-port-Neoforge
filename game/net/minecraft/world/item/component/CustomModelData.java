package net.minecraft.world.item.component;

import com.mojang.serialization.Codec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** The stand-in for the game's CustomModelData: the number a stack's model is chosen by (observed: ValueKindsProbe). */
public record CustomModelData(int value) {
    public static final CustomModelData DEFAULT = new CustomModelData(0);
    public static final Codec<CustomModelData> CODEC = Codec.INT.xmap(CustomModelData::new, CustomModelData::value);
    public static final StreamCodec<Object, CustomModelData> STREAM_CODEC = ByteBufCodecs.VAR_INT.map(CustomModelData::new, CustomModelData::value);
}
