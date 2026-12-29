package net.minecraft.world.level.levelgen.feature.configurations;

/** The stand-in for the game's NoneFeatureConfiguration: that of a feature that takes none. */
public class NoneFeatureConfiguration implements FeatureConfiguration {
    public static final NoneFeatureConfiguration INSTANCE = new NoneFeatureConfiguration();
    public static final com.mojang.serialization.Codec<NoneFeatureConfiguration> CODEC = com.mojang.serialization.Codec.unit(() -> INSTANCE);
}
