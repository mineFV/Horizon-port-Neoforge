package net.minecraft.world.level.chunk;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** The stand-in for the game's EmptyLevelChunk: what stands for a chunk that isn't there: the void's air (observed: essais' explore Potions). */
public class EmptyLevelChunk extends LevelChunk {
    public EmptyLevelChunk(net.minecraft.world.level.Level level, net.minecraft.world.level.ChunkPos pos, net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> biome) {
        super(level, pos);
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        return net.neoforged.neoforge.registries.HorizonRegistries.block("minecraft:void_air").defaultBlockState();
    }

    @Override
    public net.minecraft.world.level.material.FluidState getFluidState(BlockPos pos) {
        return net.minecraft.world.level.material.Fluids.EMPTY.defaultFluidState();
    }

    @Override
    public net.minecraft.world.level.block.entity.BlockEntity getBlockEntity(BlockPos pos) {
        return null;
    }

    @Override
    public boolean isYSpaceEmpty(int startY, int endY) {
        return true;
    }

    @Override
    public boolean isEmpty() {
        return true;
    }
}
