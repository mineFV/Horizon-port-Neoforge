package net.minecraft.server.level;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public record ColumnPos(int x, int z) {
    public ColumnPos {
        if (true) throw net.minecraft.HorizonRefused.of("net.minecraft.server.level.ColumnPos.<init>");
    }
    public net.minecraft.world.level.ChunkPos toChunkPos() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.level.ColumnPos.toChunkPos");
    }
}
