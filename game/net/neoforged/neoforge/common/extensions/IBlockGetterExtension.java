package net.neoforged.neoforge.common.extensions;

/** The stand-in for NeoForge's IBlockGetterExtension: a getter's auxiliary light manager, observed (probe/LightProbe.java). */
public interface IBlockGetterExtension {
    /** Observed: its own manager for the position's chunk, asked once. */
    default net.neoforged.neoforge.common.world.AuxiliaryLightManager getAuxLightManager(net.minecraft.core.BlockPos pos) {
        return getAuxLightManager(new net.minecraft.world.level.ChunkPos(pos));
    }

    /**
     * Observed: none, the getter asked nothing, for a getter that isn't the game's own level or chunk. A server's level
     * gives its chunk's (LevelChunkAuxiliaryLightManager, the same for a position and its chunk: seen once in a server,
     * 2026-12-21, LightProbe's "light aux level", since taken out of the probe as the stand-ins refuse it), which isn't
     * modelled: refused for a level or a chunk.
     */
    default net.neoforged.neoforge.common.world.AuxiliaryLightManager getAuxLightManager(net.minecraft.world.level.ChunkPos pos) {
        if (this instanceof net.minecraft.world.level.LevelReader || this instanceof net.minecraft.world.level.chunk.ChunkAccess)
            throw new UnsupportedOperationException("a level's auxiliary light (its chunks' LevelChunkAuxiliaryLightManager) isn't modelled (horizon-port-neoforge)");
        return null;
    }
}
