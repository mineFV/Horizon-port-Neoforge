package net.minecraft.world.level.chunk;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class BulkSectionAccess implements java.lang.AutoCloseable {
    public BulkSectionAccess(net.minecraft.world.level.LevelAccessor p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.chunk.BulkSectionAccess.<init>");
    }
    public void close() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.chunk.BulkSectionAccess.close");
    }
    public net.minecraft.world.level.block.state.BlockState getBlockState(net.minecraft.core.BlockPos p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.chunk.BulkSectionAccess.getBlockState");
    }
    public net.minecraft.world.level.chunk.LevelChunkSection getSection(net.minecraft.core.BlockPos p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.chunk.BulkSectionAccess.getSection");
    }
}
