package net.minecraft.world.level.pathfinder;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

/** The stand-in for the game's SwimNodeEvaluator: the places one that swims may go to from another (after Horizon's mobs/path.rs, MIT; compared: probe/PathProbe). */
public class SwimNodeEvaluator extends NodeEvaluator {
    private final boolean allowBreaching;
    private final Long2ObjectOpenHashMap<PathType> known = new Long2ObjectOpenHashMap<>();

    public SwimNodeEvaluator(boolean allowBreaching) {
        this.allowBreaching = allowBreaching;
    }

    @Override
    public void prepare(PathNavigationRegion level, Mob mob) {
        super.prepare(level, mob);
        known.clear();
    }

    @Override
    public void done() {
        super.done();
        known.clear();
    }

    @Override
    public Node getStart() {
        return getNode(Mth.floor(mob.getBoundingBox().minX), Mth.floor(mob.getBoundingBox().minY + 0.5), Mth.floor(mob.getBoundingBox().minZ));
    }

    @Override
    public Target getTarget(double x, double y, double z) {
        return getTargetNodeAt(x, y, z);
    }

    @Override
    public int getNeighbors(Node[] outputArray, Node node) {
        int found = 0;
        Map<Direction, Node> beside = new EnumMap<>(Direction.class);
        for (Direction way : Direction.values()) {
            Node next = findAcceptedNode(node.x + way.getStepX(), node.y + way.getStepY(), node.z + way.getStepZ());
            beside.put(way, next);
            if (isNodeValid(next)) outputArray[found++] = next;
        }
        for (Direction way : Direction.Plane.HORIZONTAL) {
            Direction turned = way.getClockWise();
            if (!passes(beside.get(way)) || !passes(beside.get(turned))) continue;
            Node next = findAcceptedNode(node.x + way.getStepX() + turned.getStepX(), node.y, node.z + way.getStepZ() + turned.getStepZ());
            if (isNodeValid(next)) outputArray[found++] = next;
        }
        return found;
    }

    protected boolean isNodeValid(Node node) {
        return node != null && !node.closed;
    }

    private static boolean passes(Node node) {
        return node != null && node.costMalus >= 0.0F;
    }

    protected Node findAcceptedNode(int x, int y, int z) {
        PathType type = getCachedBlockType(x, y, z);
        if (!(allowBreaching && type == PathType.BREACH) && type != PathType.WATER) return null;
        float malus = mob.getPathfindingMalus(type);
        if (malus < 0.0F) return null;
        Node node = getNode(x, y, z);
        node.type = type;
        node.costMalus = Math.max(node.costMalus, malus);
        if (currentContext.level().getFluidState(new BlockPos(x, y, z)).isEmpty()) node.costMalus += 8.0F;
        return node;
    }

    protected PathType getCachedBlockType(int x, int y, int z) {
        long key = BlockPos.asLong(x, y, z);
        PathType type = known.get(key);
        if (type == null) known.put(key, type = getPathType(currentContext, x, y, z));
        return type;
    }

    @Override
    public PathType getPathType(PathfindingContext context, int x, int y, int z) {
        return getPathTypeOfMob(context, x, y, z, mob);
    }

    @Override
    public PathType getPathTypeOfMob(PathfindingContext context, int x, int y, int z, Mob mob) {
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int ax = x; ax < x + entityWidth; ax++) for (int ay = y; ay < y + entityHeight; ay++) for (int az = z; az < z + entityDepth; az++) {
            BlockState state = context.getBlockState(at.set(ax, ay, az));
            FluidState fluid = state.getFluidState();
            if (fluid.isEmpty() && context.getBlockState(at.set(ax, ay - 1, az)).isPathfindable(PathComputationType.WATER) && state.isAir()) return PathType.BREACH;
            if (!fluid.is(FluidTags.WATER)) return PathType.BLOCKED;
        }
        return context.getBlockState(at.set(x + entityWidth - 1, y + entityHeight - 1, z + entityDepth - 1)).isPathfindable(PathComputationType.WATER) ? PathType.WATER : PathType.BLOCKED;
    }
}
