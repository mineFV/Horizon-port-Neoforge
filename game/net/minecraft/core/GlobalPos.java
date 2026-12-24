package net.minecraft.core;

/**
 * The stand-in for the game's GlobalPos: a level's key and a position in it, a record (equal by both, hashed as a
 * record is); its text and its codecs observed (CodecRunProbe).
 */
public record GlobalPos(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension, BlockPos pos) {
    public static final com.mojang.serialization.MapCodec<GlobalPos> MAP_CODEC = com.mojang.serialization.codecs.RecordCodecBuilder.mapCodec(
            of -> of.group(net.minecraft.resources.ResourceKey.codec(net.minecraft.resources.ResourceKey.<net.minecraft.world.level.Level>createRegistryKey(net.minecraft.core.registries.Registries.DIMENSION.location())).fieldOf("dimension").forGetter(GlobalPos::dimension),
                    BlockPos.CODEC.fieldOf("pos").forGetter(GlobalPos::pos)).apply(of, GlobalPos::of));
    public static final com.mojang.serialization.Codec<GlobalPos> CODEC = MAP_CODEC.codec();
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
