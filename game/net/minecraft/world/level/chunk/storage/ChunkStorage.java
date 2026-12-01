package net.minecraft.world.level.chunk.storage;

/** The stand-in for the game's ChunkStorage: made for a level's chunk map (ChunkMap); its members refusing. */
public class ChunkStorage implements java.lang.AutoCloseable {
    protected ChunkStorage() {}
    public void close() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.chunk.storage.ChunkStorage.close");
    }
}
