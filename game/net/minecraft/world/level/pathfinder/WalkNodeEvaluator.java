package net.minecraft.world.level.pathfinder;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The stand-in for the game's WalkNodeEvaluator: the places one that walks may go to from another, and what each is to it: by the block there, the one under it and those around (after Horizon's
 * mobs/path.rs, MIT; each of the game's blocks observed: HorizonPlaces; the ways compared: probe/PathProbe).
 */
public class WalkNodeEvaluator extends NodeEvaluator {
    public static final double SPACE_BETWEEN_WALL_POSTS = 0.5;

    private final Long2ObjectOpenHashMap<PathType> typesOfMob = new Long2ObjectOpenHashMap<>();
    private final Object2BooleanOpenHashMap<AABB> collisions = new Object2BooleanOpenHashMap<>();
    private final Node[] beside = new Node[4];

    public WalkNodeEvaluator() {}

    @Override
    public void prepare(PathNavigationRegion level, Mob mob) {
        super.prepare(level, mob);
        mob.onPathfindingStart();
    }

    @Override
    public void done() {
        mob.onPathfindingDone();
        typesOfMob.clear();
        collisions.clear();
        super.done();
    }

    @Override
    public Node getStart() {
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        int y = mob.getBlockY();
        BlockState state = currentContext.getBlockState(at.set(mob.getX(), y, mob.getZ()));
        if (mob.canStandOnFluid(state.getFluidState())) {
            while (mob.canStandOnFluid(state.getFluidState())) state = currentContext.getBlockState(at.set(mob.getX(), ++y, mob.getZ()));
            y--;
        } else if (canFloat() && mob.isInWater()) {
            while (state.is(net.minecraft.world.level.block.Blocks.WATER) || state.getFluidState() == net.minecraft.world.level.material.Fluids.WATER.getSource(false)) {
                state = currentContext.getBlockState(at.set(mob.getX(), ++y, mob.getZ()));
            }
            y--;
        } else if (mob.onGround()) {
            y = Mth.floor(mob.getY() + 0.5);
        } else {
            at.set(mob.getX(), mob.getY() + 1.0, mob.getZ());
            while (at.getY() > currentContext.level().getMinBuildHeight()) {
                y = at.getY();
                at.setY(at.getY() - 1);
                BlockState under = currentContext.getBlockState(at);
                if (!under.isAir() && !under.isPathfindable(PathComputationType.LAND)) break;
            }
        }
        BlockPos here = mob.blockPosition();
        if (!canStartAt(at.set(here.getX(), y, here.getZ()))) {
            AABB box = mob.getBoundingBox();
            if (canStartAt(at.set(box.minX, y, box.minZ)) || canStartAt(at.set(box.minX, y, box.maxZ)) || canStartAt(at.set(box.maxX, y, box.minZ)) || canStartAt(at.set(box.maxX, y, box.maxZ))) return getStartNode(at);
        }
        return getStartNode(new BlockPos(here.getX(), y, here.getZ()));
    }

    protected Node getStartNode(BlockPos pos) {
        Node node = getNode(pos);
        node.type = getCachedPathType(node.x, node.y, node.z);
        node.costMalus = mob.getPathfindingMalus(node.type);
        return node;
    }

    protected boolean canStartAt(BlockPos pos) {
        PathType type = getCachedPathType(pos.getX(), pos.getY(), pos.getZ());
        return type != PathType.OPEN && mob.getPathfindingMalus(type) >= 0.0F;
    }

    @Override
    public Target getTarget(double x, double y, double z) {
        return getTargetNodeAt(x, y, z);
    }

    @Override
    public int getNeighbors(Node[] outputArray, Node node) {
        int found = 0, jump = 0;
        PathType above = getCachedPathType(node.x, node.y + 1, node.z), here = getCachedPathType(node.x, node.y, node.z);
        if (mob.getPathfindingMalus(above) >= 0.0F && here != PathType.STICKY_HONEY) jump = Mth.floor(Math.max(1.0F, mob.maxUpStep()));
        double floor = getFloorLevel(new BlockPos(node.x, node.y, node.z));
        for (Direction way : Direction.Plane.HORIZONTAL) {
            Node next = findAcceptedNode(node.x + way.getStepX(), node.y, node.z + way.getStepZ(), jump, floor, way, here);
            beside[way.get2DDataValue()] = next;
            if (isNeighborValid(next, node)) outputArray[found++] = next;
        }
        for (Direction way : Direction.Plane.HORIZONTAL) {
            Direction turned = way.getClockWise();
            if (!isDiagonalValid(node, beside[way.get2DDataValue()], beside[turned.get2DDataValue()])) continue;
            Node next = findAcceptedNode(node.x + way.getStepX() + turned.getStepX(), node.y, node.z + way.getStepZ() + turned.getStepZ(), jump, floor, way, here);
            if (isDiagonalValid(next)) outputArray[found++] = next;
        }
        return found;
    }

    protected boolean isNeighborValid(Node neighbor, Node node) {
        return neighbor != null && !neighbor.closed && (neighbor.costMalus >= 0.0F || node.costMalus < 0.0F);
    }

    protected boolean isDiagonalValid(Node root, Node xNode, Node zNode) {
        if (zNode == null || xNode == null || zNode.y > root.y || xNode.y > root.y) return false;
        if (xNode.type == PathType.WALKABLE_DOOR || zNode.type == PathType.WALKABLE_DOOR) return false;
        boolean between = zNode.type == PathType.FENCE && xNode.type == PathType.FENCE && mob.getBbWidth() < SPACE_BETWEEN_WALL_POSTS;
        return (zNode.y < root.y || zNode.costMalus >= 0.0F || between) && (xNode.y < root.y || xNode.costMalus >= 0.0F || between);
    }

    protected boolean isDiagonalValid(Node node) {
        return node != null && !node.closed && node.type != PathType.WALKABLE_DOOR && node.costMalus >= 0.0F;
    }

    private static boolean partial(PathType type) {
        return type == PathType.FENCE || type == PathType.DOOR_WOOD_CLOSED || type == PathType.DOOR_IRON_CLOSED;
    }

    /** Whether nothing stops it on its straight way there. */
    private boolean free(Node node) {
        AABB box = mob.getBoundingBox();
        Vec3 way = new Vec3(node.x - mob.getX() + box.getXsize() / 2.0, node.y - mob.getY() + box.getYsize() / 2.0, node.z - mob.getZ() + box.getZsize() / 2.0);
        int steps = Mth.ceil(way.length() / box.getSize());
        way = way.scale(1.0F / steps);
        for (int i = 1; i <= steps; i++) {
            box = box.move(way);
            if (collides(box)) return false;
        }
        return true;
    }

    protected double getFloorLevel(BlockPos pos) {
        BlockGetter level = currentContext.level();
        return (canFloat() || isAmphibious()) && level.getFluidState(pos).is(FluidTags.WATER) ? pos.getY() + 0.5 : getFloorLevel(level, pos);
    }

    public static double getFloorLevel(BlockGetter level, BlockPos pos) {
        BlockPos under = pos.below();
        VoxelShape shape = level.getBlockState(under).getCollisionShape(level, under);
        return under.getY() + (shape.isEmpty() ? 0.0 : shape.max(Direction.Axis.Y));
    }

    protected boolean isAmphibious() {
        return false;
    }

    /** The place it stands at once it has gone that way: up what it may jump on, down to the ground; null where it may not. */
    protected Node findAcceptedNode(int x, int y, int z, int verticalDeltaLimit, double nodeFloorLevel, Direction direction, PathType pathType) {
        if (getFloorLevel(new BlockPos(x, y, z)) - nodeFloorLevel > Math.max(1.125, mob.maxUpStep())) return null;
        PathType there = getCachedPathType(x, y, z);
        float malus = mob.getPathfindingMalus(there);
        Node node = malus >= 0.0F ? costing(x, y, z, there, malus) : null;
        if (partial(pathType) && node != null && node.costMalus >= 0.0F && !free(node)) node = null;
        if (there == PathType.WALKABLE || isAmphibious() && there == PathType.WATER) return node;
        if ((node == null || node.costMalus < 0.0F) && verticalDeltaLimit > 0 && (there != PathType.FENCE || canWalkOverFences()) && there != PathType.UNPASSABLE_RAIL && there != PathType.TRAPDOOR
                && there != PathType.POWDER_SNOW) {
            return upon(x, y, z, verticalDeltaLimit, nodeFloorLevel, direction, pathType);
        }
        if (!isAmphibious() && there == PathType.WATER && !canFloat()) return underWater(x, y, z, node);
        if (there == PathType.OPEN) return ground(x, y, z);
        if (!partial(there) || node != null) return node;
        Node shut = getNode(x, y, z);
        shut.closed = true;
        shut.type = there;
        shut.costMalus = there.getMalus();
        return shut;
    }

    private Node costing(int x, int y, int z, PathType type, float malus) {
        Node node = getNode(x, y, z);
        node.type = type;
        node.costMalus = Math.max(node.costMalus, malus);
        return node;
    }

    private Node blocked(int x, int y, int z) {
        Node node = getNode(x, y, z);
        node.type = PathType.BLOCKED;
        node.costMalus = -1.0F;
        return node;
    }

    private Node upon(int x, int y, int z, int limit, double floor, Direction way, PathType from) {
        Node node = findAcceptedNode(x, y + 1, z, limit - 1, floor, way, from);
        if (node == null || mob.getBbWidth() >= 1.0F || node.type != PathType.OPEN && node.type != PathType.WALKABLE) return node;
        double midX = x - way.getStepX() + 0.5, midZ = z - way.getStepZ() + 0.5, half = mob.getBbWidth() / 2.0;
        AABB over = new AABB(midX - half, getFloorLevel(BlockPos.containing(midX, y + 1, midZ)) + 0.001, midZ - half, midX + half,
                mob.getBbHeight() + getFloorLevel(new BlockPos(node.x, node.y, node.z)) - 0.002, midZ + half);
        return collides(over) ? null : node;
    }

    private Node underWater(int x, int y, int z, Node node) {
        y--;
        while (y > mob.level().getMinBuildHeight()) {
            PathType type = getCachedPathType(x, y, z);
            if (type != PathType.WATER) return node;
            node = costing(x, y, z, type, mob.getPathfindingMalus(type));
            y--;
        }
        return node;
    }

    private Node ground(int x, int y, int z) {
        for (int down = y - 1; down >= mob.level().getMinBuildHeight(); down--) {
            if (y - down > mob.getMaxFallDistance()) return blocked(x, down, z);
            PathType type = getCachedPathType(x, down, z);
            float malus = mob.getPathfindingMalus(type);
            if (type == PathType.OPEN) continue;
            return malus >= 0.0F ? costing(x, down, z, type, malus) : blocked(x, down, z);
        }
        return blocked(x, y, z);
    }

    private boolean collides(AABB box) {
        if (collisions.containsKey(box)) return collisions.getBoolean(box);
        boolean stopped = !currentContext.level().noCollision(mob, box);
        collisions.put(box, stopped);
        return stopped;
    }

    protected PathType getCachedPathType(int x, int y, int z) {
        long key = BlockPos.asLong(x, y, z);
        PathType type = typesOfMob.get(key);
        if (type == null) typesOfMob.put(key, type = getPathTypeOfMob(currentContext, x, y, z, mob));
        return type;
    }

    /** What a place is to a mob of that size: the worst of what it would be in. */
    @Override
    public PathType getPathTypeOfMob(PathfindingContext context, int x, int y, int z, Mob mob) {
        Set<PathType> in = getPathTypeWithinMobBB(context, x, y, z);
        if (in.contains(PathType.FENCE)) return PathType.FENCE;
        if (in.contains(PathType.UNPASSABLE_RAIL)) return PathType.UNPASSABLE_RAIL;
        PathType worst = PathType.BLOCKED;
        for (PathType type : in) {
            if (mob.getPathfindingMalus(type) < 0.0F) return type;
            if (mob.getPathfindingMalus(type) >= mob.getPathfindingMalus(worst)) worst = type;
        }
        return entityWidth <= 1 && worst != PathType.OPEN && mob.getPathfindingMalus(worst) == 0.0F && getPathType(context, x, y, z) == PathType.OPEN ? PathType.OPEN : worst;
    }

    public Set<PathType> getPathTypeWithinMobBB(PathfindingContext context, int x, int y, int z) {
        EnumSet<PathType> in = EnumSet.noneOf(PathType.class);
        for (int dx = 0; dx < entityWidth; dx++) for (int dy = 0; dy < entityHeight; dy++) for (int dz = 0; dz < entityDepth; dz++) {
            PathType type = getPathType(context, x + dx, y + dy, z + dz);
            BlockPos at = mob.blockPosition();
            boolean passes = canPassDoors();
            if (type == PathType.DOOR_WOOD_CLOSED && canOpenDoors() && passes) type = PathType.WALKABLE_DOOR;
            if (type == PathType.DOOR_OPEN && !passes) type = PathType.BLOCKED;
            if (type == PathType.RAIL && getPathType(context, at.getX(), at.getY(), at.getZ()) != PathType.RAIL && getPathType(context, at.getX(), at.getY() - 1, at.getZ()) != PathType.RAIL) type = PathType.UNPASSABLE_RAIL;
            in.add(type);
        }
        return in;
    }

    @Override
    public PathType getPathType(PathfindingContext context, int x, int y, int z) {
        return getPathTypeStatic(context, new BlockPos.MutableBlockPos(x, y, z));
    }

    public static PathType getPathTypeStatic(Mob mob, BlockPos pos) {
        return getPathTypeStatic(new PathfindingContext(mob.level(), mob), pos.mutable());
    }

    public static PathType getPathTypeStatic(PathfindingContext context, BlockPos.MutableBlockPos pos) {
        int x = pos.getX(), y = pos.getY(), z = pos.getZ();
        PathType here = context.getPathTypeFromState(x, y, z);
        if (here != PathType.OPEN || y < context.level().getMinBuildHeight() + 1) return here;
        return switch (context.getPathTypeFromState(x, y - 1, z)) {
            case OPEN, WATER, LAVA, WALKABLE -> PathType.OPEN;
            case DAMAGE_FIRE -> PathType.DAMAGE_FIRE;
            case DAMAGE_OTHER -> PathType.DAMAGE_OTHER;
            case STICKY_HONEY -> PathType.STICKY_HONEY;
            case POWDER_SNOW -> PathType.DANGER_POWDER_SNOW;
            case DAMAGE_CAUTIOUS -> PathType.DAMAGE_CAUTIOUS;
            case TRAPDOOR -> PathType.DANGER_TRAPDOOR;
            default -> checkNeighbourBlocks(context, x, y, z, PathType.WALKABLE);
        };
    }

    /** What is dangerous beside it, else what it is by itself. */
    public static PathType checkNeighbourBlocks(PathfindingContext context, int x, int y, int z, PathType pathType) {
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) for (int dz = -1; dz <= 1; dz++) {
            if (dx == 0 && dz == 0) continue;
            switch (context.getPathTypeFromState(x + dx, y + dy, z + dz)) {
                case DAMAGE_OTHER:
                    return PathType.DANGER_OTHER;
                case DAMAGE_FIRE:
                case LAVA:
                    return PathType.DANGER_FIRE;
                case WATER:
                    return PathType.WATER_BORDER;
                case DAMAGE_CAUTIOUS:
                    return PathType.DAMAGE_CAUTIOUS;
                default:
            }
            // NeoForge's: the fluid of a block that stops one is minded too.
            if (context.getBlockState(at.set(x + dx, y + dy, z + dz)).getFluidState().is(FluidTags.WATER)) return PathType.WATER_BORDER;
        }
        return pathType;
    }

    protected static PathType getPathTypeFromState(BlockGetter level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        PathType own = state.getBlock().getBlockPathType(state, level, pos, null);
        return own != null ? own : HorizonPlaces.of(state, level, pos);
    }
}
