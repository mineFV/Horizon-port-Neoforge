package net.minecraft.world.level.levelgen.feature.configurations;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public record DiskConfiguration(net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedBlockStateProvider stateProvider, net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate target, net.minecraft.util.valueproviders.IntProvider radius, int halfHeight) implements net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration {
    public DiskConfiguration {
        if (true) throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.levelgen.feature.configurations.DiskConfiguration.<init>");
    }
}
