package net.minecraft.world.level.levelgen.placement;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class PlacementContext extends net.minecraft.world.level.levelgen.WorldGenerationContext {
    public PlacementContext(net.minecraft.world.level.WorldGenLevel p0, net.minecraft.world.level.chunk.ChunkGenerator p1, java.util.Optional p2) {
        // no constructor of the superclass to call
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.levelgen.placement.PlacementContext.<init>");
    }
}
