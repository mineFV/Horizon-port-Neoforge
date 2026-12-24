package net.minecraft.world.level.levelgen.feature.configurations;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class OreConfiguration implements net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration {
    public OreConfiguration(java.util.List p0, int p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration.<init>");
    }

    /** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
    public static class TargetBlockState {
        public static final com.mojang.serialization.Codec CODEC = com.mojang.serialization.HorizonCodecs.game("OreConfiguration$TargetBlockState.CODEC");
        public net.minecraft.world.level.block.state.BlockState state;
        public net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest target;
        public TargetBlockState(net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest p0, net.minecraft.world.level.block.state.BlockState p1) {
            throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration$TargetBlockState.<init>");
        }
    }
}
