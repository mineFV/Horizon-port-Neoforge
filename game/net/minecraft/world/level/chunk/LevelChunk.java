package net.minecraft.world.level.chunk;

/**
 * Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run, but a
 * level's loaded chunk, made with its level and position (Level.getChunk), which it gives back (observed).
 */
public class LevelChunk extends net.minecraft.world.level.chunk.ChunkAccess implements net.neoforged.neoforge.attachment.IAttachmentHolder {
    private final net.minecraft.world.level.Level level;

    public LevelChunk(net.minecraft.world.level.Level p0, net.minecraft.world.level.ChunkPos p1) {
        super(p1);
        this.level = p0;
    }

    public net.minecraft.world.level.Level getLevel() {
        return level;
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
