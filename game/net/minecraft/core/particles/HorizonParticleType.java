package net.minecraft.core.particles;

import com.mojang.serialization.MapCodec;
import java.util.function.Function;
import net.minecraft.network.codec.StreamCodec;

/** Not the game's: one of its kinds of particles that take options, by what these are read with. */
final class HorizonParticleType<T extends ParticleOptions> extends ParticleType<T> {
    private final Function<ParticleType<T>, MapCodec<T>> codec;
    private final String name;

    HorizonParticleType(boolean overrideLimiter, Function<ParticleType<T>, MapCodec<T>> codec, String name) {
        super(overrideLimiter);
        this.codec = codec;
        this.name = name;
    }

    @Override
    public MapCodec<T> codec() {
        return codec.apply(this);
    }

    @Override
    public StreamCodec<Object, T> streamCodec() {
        return new net.minecraft.network.codec.HorizonStreamCodecs.Opaque<>("ParticleTypes." + name);
    }
}
