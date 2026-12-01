package net.minecraft.world.level.chunk;

/** The stand-in for the game's ChunkSource: made for a level's chunk cache (ServerChunkCache); its members refusing. */
public abstract class ChunkSource implements net.minecraft.world.level.chunk.LightChunkGetter, java.lang.AutoCloseable {
    public ChunkSource() {}
}
