package net.minecraft.world.level.chunk;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class LevelChunk extends net.minecraft.world.level.chunk.ChunkAccess implements net.neoforged.neoforge.attachment.IAttachmentHolder {
    public LevelChunk(net.minecraft.world.level.Level p0, net.minecraft.world.level.ChunkPos p1) {
        super();
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.chunk.LevelChunk.<init>");
    }
    public net.minecraft.world.level.block.entity.BlockEntity getBlockEntity(net.minecraft.core.BlockPos p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.chunk.LevelChunk.getBlockEntity");
    }
    public net.minecraft.world.level.block.state.BlockState getBlockState(net.minecraft.core.BlockPos p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.chunk.LevelChunk.getBlockState");
    }
    public net.minecraft.world.level.material.FluidState getFluidState(net.minecraft.core.BlockPos p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.chunk.LevelChunk.getFluidState");
    }
}
