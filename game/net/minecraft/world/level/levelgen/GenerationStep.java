package net.minecraft.world.level.levelgen;

import net.minecraft.util.StringRepresentable;

/** The stand-in for the game's GenerationStep: the steps the world is made in. */
public class GenerationStep {
    private GenerationStep() {}

    /** The stand-in for GenerationStep.Decoration: those its features are put in at, in their order (observed: probe/ShownProbe). */
    public enum Decoration implements StringRepresentable {
        RAW_GENERATION,
        LAKES,
        LOCAL_MODIFICATIONS,
        UNDERGROUND_STRUCTURES,
        SURFACE_STRUCTURES,
        STRONGHOLDS,
        UNDERGROUND_ORES,
        UNDERGROUND_DECORATION,
        FLUID_SPRINGS,
        VEGETAL_DECORATION,
        TOP_LAYER_MODIFICATION;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }

        public String getName() {
            return getSerializedName();
        }
    }
}
