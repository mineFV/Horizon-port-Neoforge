package net.minecraft.core.particles;

/** The stand-in for the game's SimpleParticleType: a kind of particle with no settings, its own options. */
public class SimpleParticleType extends ParticleType<SimpleParticleType> implements ParticleOptions {
    protected SimpleParticleType(boolean overrideLimiter) {
        super(overrideLimiter);
    }

    @Override
    public SimpleParticleType getType() {
        return this;
    }

    /** Nothing: it is its own options. */
    @Override
    public com.mojang.serialization.MapCodec<SimpleParticleType> codec() {
        return com.mojang.serialization.MapCodec.unit(this);
    }

    @Override
    public net.minecraft.network.codec.StreamCodec<Object, SimpleParticleType> streamCodec() {
        return net.minecraft.network.codec.StreamCodec.unit(this);
    }
}
