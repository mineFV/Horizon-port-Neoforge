package net.minecraft.core.particles;

/** The stand-in for the game's ScalableParticleOptionsBase: a particle's scale, observed in a server. */
public abstract class ScalableParticleOptionsBase implements ParticleOptions {
    public static final float MIN_SCALE = 0.01F;
    public static final float MAX_SCALE = 4.0F;
    /** Refused in the game's words out of its range (observed: LoadingProbe). */
    protected static final com.mojang.serialization.Codec<Float> SCALE = com.mojang.serialization.Codec.FLOAT.validate(scale -> scale >= MIN_SCALE && scale <= MAX_SCALE ? com.mojang.serialization.DataResult.success(scale)
            : com.mojang.serialization.DataResult.error(() -> "Value must be within range [0.01;4.0]: " + scale));
    private final float scale;

    public ScalableParticleOptionsBase(float scale) {
        this.scale = net.minecraft.util.Mth.clamp(scale, MIN_SCALE, MAX_SCALE);
    }

    public float getScale() {
        return scale;
    }
}
