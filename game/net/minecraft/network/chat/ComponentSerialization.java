package net.minecraft.network.chat;

/**
 * The stand-in for the game's ComponentSerialization: a text's codecs, made, not run (HorizonCodecs.game and the
 * network's HorizonStreamCodecs refuse when they run: a text's JSON isn't modelled, as Component.Serializer's).
 */
public class ComponentSerialization {
    public static final com.mojang.serialization.Codec<Component> CODEC = com.mojang.serialization.HorizonCodecs.game("ComponentSerialization.CODEC");
    public static final com.mojang.serialization.Codec<Component> FLAT_CODEC = com.mojang.serialization.HorizonCodecs.game("ComponentSerialization.FLAT_CODEC");
    public static final net.minecraft.network.codec.StreamCodec<Object, Component> STREAM_CODEC = new net.minecraft.network.codec.HorizonStreamCodecs.Opaque<>("ComponentSerialization.STREAM_CODEC");

    public ComponentSerialization() {}
}
