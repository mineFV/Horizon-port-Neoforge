package net.minecraft.core.particles;

/** The stand-in for the game's ParticleType: whether it ignores the client's particle limit, and what its options are read and written with (observed: ChunkProbe, LoadingProbe). */
public abstract class ParticleType<T extends ParticleOptions> {
    private final boolean overrideLimiter;

    protected ParticleType(boolean overrideLimiter) {
        this.overrideLimiter = overrideLimiter;
    }

    public boolean getOverrideLimiter() {
        return overrideLimiter;
    }

    public abstract com.mojang.serialization.MapCodec<T> codec();

    public abstract net.minecraft.network.codec.StreamCodec<Object, T> streamCodec();
}
