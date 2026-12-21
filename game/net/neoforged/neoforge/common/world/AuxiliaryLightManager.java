package net.neoforged.neoforge.common.world;

/** The stand-in for NeoForge's AuxiliaryLightManager: a chunk's lights set by its block entities (none is made here). */
public interface AuxiliaryLightManager {
    void setLightAt(net.minecraft.core.BlockPos pos, int value);

    /** Observed (probe/LightProbe.java): its own setLightAt, with 0. */
    default void removeLightAt(net.minecraft.core.BlockPos pos) {
        setLightAt(pos, 0);
    }

    int getLightAt(net.minecraft.core.BlockPos pos);
}
