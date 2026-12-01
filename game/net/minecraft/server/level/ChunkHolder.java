package net.minecraft.server.level;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class ChunkHolder extends net.minecraft.server.level.GenerationChunkHolder {
    protected ChunkHolder() {
        super(net.minecraft.HorizonRefused.<net.minecraft.world.level.ChunkPos>value("net.minecraft.server.level.ChunkHolder.<init>"));
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.level.ChunkHolder.<init>");
    }

    /** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
    public static interface PlayerProvider {
    }
}
