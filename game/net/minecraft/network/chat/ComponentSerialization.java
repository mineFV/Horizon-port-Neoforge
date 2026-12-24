package net.minecraft.network.chat;

import com.mojang.serialization.Codec;

/**
 * The stand-in for the game's ComponentSerialization: a text's codecs, by its structure (CODEC) and as its JSON in a string
 * (FLAT_CODEC, what 1.21.1 saves a stack's name with): HorizonTextCodecs. The network's is made, not run.
 */
public class ComponentSerialization {
    public static final Codec<Component> CODEC = HorizonTextCodecs.text();
    public static final Codec<Component> FLAT_CODEC = flatCodec(Integer.MAX_VALUE);
    public static final net.minecraft.network.codec.StreamCodec<Object, Component> STREAM_CODEC = new net.minecraft.network.codec.HorizonStreamCodecs.Opaque<>("ComponentSerialization.STREAM_CODEC");

    public static final net.minecraft.network.codec.StreamCodec<Object, Component> TRUSTED_STREAM_CODEC = new net.minecraft.network.codec.HorizonStreamCodecs.Opaque<>("ComponentSerialization.TRUSTED_STREAM_CODEC");

    public ComponentSerialization() {}

    public static Codec<Component> flatCodec(int maxSize) {
        return new HorizonTextCodecs.Flat(maxSize);
    }
}
