package net.minecraft.world.level.chunk;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class LevelChunkSection {
    public LevelChunkSection(net.minecraft.core.Registry p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.chunk.LevelChunkSection.<init>");
    }
    public net.minecraft.world.level.block.state.BlockState getBlockState(int p0, int p1, int p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.chunk.LevelChunkSection.getBlockState");
    }
    public net.minecraft.world.level.block.state.BlockState setBlockState(int p0, int p1, int p2, net.minecraft.world.level.block.state.BlockState p3, boolean p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.chunk.LevelChunkSection.setBlockState");
    }
}
