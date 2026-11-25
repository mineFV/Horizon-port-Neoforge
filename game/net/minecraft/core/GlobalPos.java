package net.minecraft.core;

/**
 * The stand-in for the game's GlobalPos: a level's key and a position in it, a record (equal by both, hashed as a
 * record is); its text observed. Its codecs are objects that don't run yet (HorizonCodecs).
 */
public record GlobalPos(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension, BlockPos pos) {
    public static final com.mojang.serialization.MapCodec<GlobalPos> MAP_CODEC = com.mojang.serialization.HorizonCodecs.gameMap("GlobalPos.MAP_CODEC");
    public static final com.mojang.serialization.Codec<GlobalPos> CODEC = com.mojang.serialization.HorizonCodecs.game("GlobalPos.CODEC");
    public static final net.minecraft.network.codec.StreamCodec<Object, GlobalPos> STREAM_CODEC = new net.minecraft.network.codec.HorizonStreamCodecs.Opaque<>("GlobalPos.STREAM_CODEC");

    public static GlobalPos of(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension, BlockPos pos) {
        return new GlobalPos(dimension, pos);
    }

    /** Observed: the key's text and the position's, a space between. */
    @Override
    public String toString() {
        return dimension + " " + pos;
    }
}
