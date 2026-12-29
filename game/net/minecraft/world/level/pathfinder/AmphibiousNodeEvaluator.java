package net.minecraft.world.level.pathfinder;

import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.PathNavigationRegion;

/** The stand-in for the game's AmphibiousNodeEvaluator: the places one that walks and swims may go to from another (after Horizon's mobs/path.rs, MIT; compared: probe/PathProbe). */
public class AmphibiousNodeEvaluator extends WalkNodeEvaluator {
    private final boolean prefersShallowSwimming;
    private float walkable;
    private float border;

    public AmphibiousNodeEvaluator(boolean prefersShallowSwimming) {
        this.prefersShallowSwimming = prefersShallowSwimming;
    }

    @Override
    public void prepare(PathNavigationRegion level, Mob mob) {
        super.prepare(level, mob);
        mob.setPathfindingMalus(PathType.WATER, 0.0F);
        walkable = mob.getPathfindingMalus(PathType.WALKABLE);
        mob.setPathfindingMalus(PathType.WALKABLE, 6.0F);
        border = mob.getPathfindingMalus(PathType.WATER_BORDER);
        mob.setPathfindingMalus(PathType.WATER_BORDER, 4.0F);
    }

    @Override
    public void done() {
        mob.setPathfindingMalus(PathType.WALKABLE, walkable);
        mob.setPathfindingMalus(PathType.WATER_BORDER, border);
        super.done();
    }

    @Override
    public Node getStart() {
        return !mob.isInWater() ? super.getStart()
                : getStartNode(new net.minecraft.core.BlockPos(Mth.floor(mob.getBoundingBox().minX), Mth.floor(mob.getBoundingBox().minY + 0.5), Mth.floor(mob.getBoundingBox().minZ)));
    }

    @Override
    public Target getTarget(double x, double y, double z) {
        return getTargetNodeAt(x, y + 0.5, z);
    }

    @Override
    public int getNeighbors(Node[] outputArray, Node node) {
        int found = super.getNeighbors(outputArray, node), jump = 0;
        PathType above = getCachedPathType(node.x, node.y + 1, node.z), here = getCachedPathType(node.x, node.y, node.z);
        if (mob.getPathfindingMalus(above) >= 0.0F && here != PathType.STICKY_HONEY) jump = Mth.floor(Math.max(1.0F, mob.maxUpStep()));
        double floor = getFloorLevel(new net.minecraft.core.BlockPos(node.x, node.y, node.z));
        Node up = findAcceptedNode(node.x, node.y + 1, node.z, Math.max(0, jump - 1), floor, Direction.UP, here);
        Node down = findAcceptedNode(node.x, node.y - 1, node.z, jump, floor, Direction.DOWN, here);
        if (vertical(up, node)) outputArray[found++] = up;
        if (vertical(down, node) && here != PathType.TRAPDOOR) outputArray[found++] = down;
        for (int i = 0; i < found; i++) {
            Node next = outputArray[i];
            if (next.type == PathType.WATER && prefersShallowSwimming && next.y < mob.level().getSeaLevel() - 10) next.costMalus++;
        }
        return found;
    }

    private boolean vertical(Node next, Node node) {
        return isNeighborValid(next, node) && next.type == PathType.WATER;
    }

    @Override
    protected boolean isAmphibious() {
        return true;
    }

    @Override
    public PathType getPathType(PathfindingContext context, int x, int y, int z) {
        PathType type = context.getPathTypeFromState(x, y, z);
        if (type != PathType.WATER) return super.getPathType(context, x, y, z);
        for (Direction way : Direction.values()) if (context.getPathTypeFromState(x + way.getStepX(), y + way.getStepY(), z + way.getStepZ()) == PathType.BLOCKED) return PathType.WATER_BORDER;
        return PathType.WATER;
    }
}
