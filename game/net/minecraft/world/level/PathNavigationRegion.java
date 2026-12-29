package net.minecraft.world.level;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;

/** The stand-in for the game's PathNavigationRegion: the blocks around a mob as they are when it looks for its way, read by cubes of eight at once ("cube"). */
public class PathNavigationRegion implements BlockGetter, CollisionGetter {
    protected final Level level;
    private final Long2ObjectOpenHashMap<BlockState[]> cubes = new Long2ObjectOpenHashMap<>();

    public PathNavigationRegion(Level level, BlockPos centerPos, BlockPos offsetPos) {
        this.level = level;
    }

    @Override
    public BlockEntity getBlockEntity(BlockPos pos) {
        return level.getBlockEntity(pos);
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        int x = pos.getX(), y = pos.getY(), z = pos.getZ();
        if (level.isOutsideBuildHeight(y)) return Blocks.AIR.defaultBlockState();
        long key = BlockPos.asLong(x >> 3, y >> 3, z >> 3);
        BlockState[] cube = cubes.get(key);
        if (cube == null) cubes.put(key, cube = HorizonWorld.cube(level, x >> 3, y >> 3, z >> 3));
        return cube.length == 0 ? level.getBlockState(pos) : cube[(y & 7) << 6 | (z & 7) << 3 | x & 7];
    }

    @Override
    public FluidState getFluidState(BlockPos pos) {
        return getBlockState(pos).getFluidState();
    }

    @Override
    public boolean noCollision(Entity entity, AABB collisionBox) {
        Boolean met = HorizonWorld.collides(level, collisionBox);
        return met != null ? !met : CollisionGetter.super.noCollision(entity, collisionBox);
    }

    @Override
    public int getMinBuildHeight() {
        return level.getMinBuildHeight();
    }

    @Override
    public int getHeight() {
        return level.getHeight();
    }
}
