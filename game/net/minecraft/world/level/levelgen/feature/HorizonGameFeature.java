package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/** Not the game's: one of its own features, which Horizon places; none is placed from here. */
final class HorizonGameFeature extends Feature<FeatureConfiguration> {
    private final String name;

    HorizonGameFeature(String name) {
        super(com.mojang.serialization.HorizonCodecs.game("Feature." + name));
        this.name = name;
    }

    @Override
    public boolean place(FeaturePlaceContext<FeatureConfiguration> context) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.levelgen.feature.Feature." + name);
    }
}
