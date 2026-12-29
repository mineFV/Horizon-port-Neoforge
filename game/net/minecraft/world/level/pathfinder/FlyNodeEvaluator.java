package net.minecraft.world.level.pathfinder;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.phys.AABB;

/** The stand-in for the game's FlyNodeEvaluator: the places one that flies may go to from another (after Horizon's mobs/path.rs, MIT; compared: probe/PathProbe). */
public class FlyNodeEvaluator extends WalkNodeEvaluator {
    private final Long2ObjectOpenHashMap<PathType> known = new Long2ObjectOpenHashMap<>();
    /** The six beside it, the eight up and down of them, the four at its corners, the eight over and under those; each corner's two or three neighbours that must let it through. */
    private static final int[][] WAYS = {{0, 0, 1}, {-1, 0, 0}, {1, 0, 0}, {0, 0, -1}, {0, 1, 0}, {0, -1, 0},
        {0, 1, 1}, {-1, 1, 0}, {1, 1, 0}, {0, 1, -1}, {0, -1, 1}, {-1, -1, 0}, {1, -1, 0}, {0, -1, -1},
        {1, 0, -1}, {1, 0, 1}, {-1, 0, -1}, {-1, 0, 1},
        {1, 1, -1}, {1, 1, 1}, {-1, 1, -1}, {-1, 1, 1}, {1, -1, -1}, {1, -1, 1}, {-1, -1, -1}, {-1, -1, 1}};

    public FlyNodeEvaluator() {}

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
        int y;
        if (canFloat() && mob.isInWater()) {
            y = mob.getBlockY();
            BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos(mob.getX(), y, mob.getZ());
            while (currentContext.getBlockState(at).is(net.minecraft.world.level.block.Blocks.WATER)) at.set(mob.getX(), ++y, mob.getZ());
        } else {
            y = Mth.floor(mob.getY() + 0.5);
        }
        BlockPos here = BlockPos.containing(mob.getX(), y, mob.getZ());
        if (!canStartAt(here)) {
            AABB box = mob.getBoundingBox();
            int under = mob.getBlockY();
            for (double[] corner : new double[][] {{box.minX, box.minZ}, {box.minX, box.maxZ}, {box.maxX, box.minZ}, {box.maxX, box.maxZ}}) {
                BlockPos at = BlockPos.containing(corner[0], under, corner[1]);
                if (canStartAt(at)) return getStartNode(at);
            }
        }
        return getStartNode(here);
    }

    @Override
    protected boolean canStartAt(BlockPos pos) {
        return mob.getPathfindingMalus(getCachedPathType(pos.getX(), pos.getY(), pos.getZ())) >= 0.0F;
    }

    @Override
    public Target getTarget(double x, double y, double z) {
        return getTargetNodeAt(x, y, z);
    }

    private static int cell(int x, int y, int z) {
        return (x + 1) * 9 + (y + 1) * 3 + z + 1;
    }

    private static boolean open(Node node) {
        return node != null && !node.closed;
    }

    private static boolean passes(Node node) {
        return node != null && node.costMalus >= 0.0F;
    }

    @Override
    public int getNeighbors(Node[] outputArray, Node node) {
        int found = 0;
        Node[] beside = new Node[27];
        for (int[] w : WAYS) {
            Node next = findAcceptedNode(node.x + w[0], node.y + w[1], node.z + w[2]);
            beside[cell(w[0], w[1], w[2])] = next;
            if (!open(next)) continue;
            // Each place that has a part of its way, but the whole of it.
            boolean free = true;
            for (int x = Math.min(0, w[0]); x <= Math.max(0, w[0]) && free; x++) for (int y = Math.min(0, w[1]); y <= Math.max(0, w[1]) && free; y++) for (int z = Math.min(0, w[2]); z <= Math.max(0, w[2]) && free; z++) {
                if (x == 0 && y == 0 && z == 0 || x == w[0] && y == w[1] && z == w[2]) continue;
                free = passes(beside[cell(x, y, z)]);
            }
            if (free) outputArray[found++] = next;
        }
        return found;
    }

    protected Node findAcceptedNode(int x, int y, int z) {
        PathType type = getCachedPathType(x, y, z);
        float malus = mob.getPathfindingMalus(type);
        if (malus < 0.0F) return null;
        Node node = getNode(x, y, z);
        node.type = type;
        node.costMalus = Math.max(node.costMalus, malus);
        if (type == PathType.WALKABLE) node.costMalus++;
        return node;
    }

    @Override
    protected PathType getCachedPathType(int x, int y, int z) {
        long key = BlockPos.asLong(x, y, z);
        PathType type = known.get(key);
        if (type == null) known.put(key, type = getPathTypeOfMob(currentContext, x, y, z, mob));
        return type;
    }

    @Override
    public PathType getPathType(PathfindingContext context, int x, int y, int z) {
        PathType type = context.getPathTypeFromState(x, y, z);
        if (type == PathType.OPEN && y >= context.level().getMinBuildHeight() + 1) {
            PathType under = context.getPathTypeFromState(x, y - 1, z);
            if (under == PathType.DAMAGE_FIRE || under == PathType.LAVA) type = PathType.DAMAGE_FIRE;
            else if (under == PathType.DAMAGE_OTHER || under == PathType.COCOA) type = under;
            else if (under == PathType.FENCE) type = new BlockPos(x, y - 1, z).equals(context.mobPosition()) ? type : PathType.FENCE;
            else if (under != PathType.WALKABLE && under != PathType.OPEN && under != PathType.WATER) type = PathType.WALKABLE;
        }
        return type == PathType.WALKABLE || type == PathType.OPEN ? checkNeighbourBlocks(context, x, y, z, type) : type;
    }
}
