package net.neoforged.neoforge.common.util;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** The stand-in for NeoForge's BlockSnapshot: a block as it was, to be put back (observed: probe/PlacingProbe). */
public class BlockSnapshot {
    private final ResourceKey<Level> dimension;
    private final BlockPos pos;
    private final int flags;
    private final BlockState block;
    private final LevelAccessor level;
    private final CompoundTag tag;

    private BlockSnapshot(ResourceKey<Level> dimension, LevelAccessor level, BlockPos pos, BlockState state, CompoundTag tag, int flags) {
        this.dimension = dimension;
        this.pos = pos.immutable();
        this.block = state;
        this.flags = flags;
        this.tag = tag;
        this.level = level;
    }

    public static BlockSnapshot create(ResourceKey<Level> dimension, LevelAccessor level, BlockPos pos, int flag) {
        BlockEntity there = level.getBlockEntity(pos);
        return new BlockSnapshot(dimension, level, pos, level.getBlockState(pos), there == null ? null : there.saveWithFullMetadata(level.registryAccess()), flag);
    }

    public static BlockSnapshot create(ResourceKey<Level> dimension, LevelAccessor level, BlockPos pos) {
        return create(dimension, level, pos, 3);
    }

    public ResourceKey<Level> getDimension() {
        return dimension;
    }

    public BlockPos getPos() {
        return pos;
    }

    public int getFlags() {
        return flags;
    }

    public CompoundTag getTag() {
        return tag;
    }

    public BlockState getState() {
        return block;
    }

    public LevelAccessor getLevel() {
        return level;
    }

    public BlockState getCurrentState() {
        return level.getBlockState(pos);
    }

    /** Whether anything changed: the block, then what its block entity held. */
    public boolean restore(int flags) {
        boolean changed = level.setBlock(pos, block, flags);
        BlockEntity there = tag == null ? null : level.getBlockEntity(pos);
        if (there != null) there.loadWithComponents(tag, level.registryAccess());
        return changed;
    }

    public boolean restore() {
        return restore(flags);
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof BlockSnapshot other && pos.equals(other.pos) && dimension == other.dimension && flags == other.flags && block == other.block && java.util.Objects.equals(tag, other.tag);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(dimension, pos, block, flags, tag);
    }

    @Override
    public String toString() {
        return "BlockSnapshot[" + dimension + ", " + pos + ", " + block + ", " + tag + ", " + flags + "]";
    }
}
