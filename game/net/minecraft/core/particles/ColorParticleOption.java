package net.minecraft.core.particles;

/** The stand-in for the game's ColorParticleOption: a kind of particle and its colour, opacity first (observed: LoadingProbe). */
public class ColorParticleOption implements ParticleOptions {
    private final ParticleType<ColorParticleOption> type;
    private final int color;

    public static com.mojang.serialization.MapCodec<ColorParticleOption> codec(ParticleType<ColorParticleOption> particleType) {
        return com.mojang.serialization.HorizonCodecs.gameMap("ColorParticleOption.codec");
    }

    public static net.minecraft.network.codec.StreamCodec<Object, ColorParticleOption> streamCodec(ParticleType<ColorParticleOption> type) {
        return new net.minecraft.network.codec.HorizonStreamCodecs.Opaque<>("ColorParticleOption.streamCodec");
    }

    private ColorParticleOption(ParticleType<ColorParticleOption> type, int color) {
        this.type = type;
        this.color = color;
    }

    @Override
    public ParticleType<ColorParticleOption> getType() {
        return type;
    }

    public float getRed() {
        return (color >> 16 & 255) / 255.0F;
    }

    public float getGreen() {
        return (color >> 8 & 255) / 255.0F;
    }

    public float getBlue() {
        return (color & 255) / 255.0F;
    }

    public float getAlpha() {
        return (color >>> 24) / 255.0F;
    }

    public static ColorParticleOption create(ParticleType<ColorParticleOption> type, int color) {
        return new ColorParticleOption(type, color);
    }

    public static ColorParticleOption create(ParticleType<ColorParticleOption> type, float red, float green, float blue) {
        return create(type, 255 << 24 | byteOf(red) << 16 | byteOf(green) << 8 | byteOf(blue));
    }

    private static int byteOf(float part) {
        return net.minecraft.util.Mth.floor(part * 255.0F);
    }
}
