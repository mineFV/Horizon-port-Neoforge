package net.minecraft.world.item.component;

import com.mojang.serialization.Codec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** The stand-in for the game's MapItemColor: the colour of a map's marks as an item (observed: ValueKindsProbe). */
public record MapItemColor(int rgb) {
    public static final Codec<MapItemColor> CODEC = Codec.INT.xmap(MapItemColor::new, MapItemColor::rgb);
    public static final StreamCodec<Object, MapItemColor> STREAM_CODEC = ByteBufCodecs.INT.map(MapItemColor::new, MapItemColor::rgb);
    public static final MapItemColor DEFAULT = new MapItemColor(4603950);
}
