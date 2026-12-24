package net.minecraft.world.level.biome;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class FeatureSorter {
    public FeatureSorter() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.biome.FeatureSorter.<init>");
    }

    /** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
    public static record StepFeatureData(java.util.List features, java.util.function.ToIntFunction indexMapping) {
        public StepFeatureData {
            if (true) throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.biome.FeatureSorter$StepFeatureData.<init>");
        }
        public StepFeatureData(java.util.List p0) {
            this(net.minecraft.HorizonRefused.<java.util.List>value("net.minecraft.world.level.biome.FeatureSorter$StepFeatureData.<init>"), (java.util.function.ToIntFunction) null);
        }
    }
}
