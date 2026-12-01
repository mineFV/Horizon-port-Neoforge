package net.minecraft.world.level.chunk;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class ChunkGenerator {
    protected ChunkGenerator() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.chunk.ChunkGenerator.<init>");
    }
    public java.util.function.Supplier featuresPerStep;
}
