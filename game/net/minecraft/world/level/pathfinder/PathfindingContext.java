package net.minecraft.world.level.pathfinder;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.block.state.BlockState;

/** The stand-in for the game's PathfindingContext: the blocks a search reads, each place's kind worked out once. */
public class PathfindingContext {
    private final CollisionGetter level;
    private final BlockPos mobPosition;
    private final Long2ObjectOpenHashMap<PathType> known = new Long2ObjectOpenHashMap<>();
    private final BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();

    public PathfindingContext(CollisionGetter level, Mob mob) {
        this.level = level;
        this.mobPosition = mob.blockPosition();
    }

    public PathType getPathTypeFromState(int x, int y, int z) {
        long key = BlockPos.asLong(x, y, z);
        PathType type = known.get(key);
        if (type == null) known.put(key, type = WalkNodeEvaluator.getPathTypeFromState(level, at.set(x, y, z)));
        return type;
    }

    public BlockState getBlockState(BlockPos pos) {
        return level.getBlockState(pos);
    }

    public CollisionGetter level() {
        return level;
    }

    public BlockPos mobPosition() {
        return mobPosition;
    }
}
