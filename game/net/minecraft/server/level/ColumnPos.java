package net.minecraft.server.level;

/** The stand-in for the game's ColumnPos: a column of blocks (observed: essais' explore Commands1). */
public record ColumnPos(int x, int z) {
    public net.minecraft.world.level.ChunkPos toChunkPos() {
        return new net.minecraft.world.level.ChunkPos(x >> 4, z >> 4);
    }

    @Override
    public String toString() {
        return "[" + x + ", " + z + "]";
    }
}
