package net.neoforged.neoforge.common.extensions;

/** The stand-in for NeoForge's ILevelExtension: capabilities invalidated (a server's level's, ServerLevel). */
public interface ILevelExtension {
    /** Nothing here: a server's level runs its listeners (ServerLevel). */
    default void invalidateCapabilities(net.minecraft.core.BlockPos pos) {}

    /** Nothing here: a server's level runs its listeners (ServerLevel). */
    default void invalidateCapabilities(net.minecraft.world.level.ChunkPos pos) {}
}
