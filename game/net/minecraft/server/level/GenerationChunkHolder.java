package net.minecraft.server.level;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class GenerationChunkHolder {
    public GenerationChunkHolder(net.minecraft.world.level.ChunkPos p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.level.GenerationChunkHolder.<init>");
    }
}
