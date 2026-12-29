package net.minecraft.world.entity.ai.navigation;

import com.google.common.collect.ImmutableSet;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's PathNavigation: how a mob finds its way and keeps to it, after Horizon's mobs/nav.rs (MIT; compared: probe/PathProbe). */
public abstract class PathNavigation {
    protected final Mob mob;
    protected final Level level;
    protected Path path;
    protected double speedModifier;
    protected int tick;
    protected int lastStuckCheck;
    protected Vec3 lastStuckCheckPos = Vec3.ZERO;
    protected Vec3i timeoutCachedNode = Vec3i.ZERO;
    protected long timeoutTimer;
    protected long lastTimeoutCheck;
    protected double timeoutLimit;
    protected float maxDistanceToWaypoint = 0.5F;
    protected boolean hasDelayedRecomputation;
    protected long timeLastRecompute;
    protected NodeEvaluator nodeEvaluator;
    private BlockPos targetPos;
    private int reachRange;
    private float maxVisitedNodesMultiplier = 1.0F;
    private final PathFinder pathFinder;
    private boolean isStuck;

    public PathNavigation(Mob mob, Level level) {
        this.mob = mob;
        this.level = level;
        this.pathFinder = createPathFinder(Mth.floor(mob.horizonFollowRange() * 16.0));
    }

    public void resetMaxVisitedNodesMultiplier() {
        maxVisitedNodesMultiplier = 1.0F;
    }

    public void setMaxVisitedNodesMultiplier(float multiplier) {
        maxVisitedNodesMultiplier = multiplier;
    }

    public BlockPos getTargetPos() {
        return targetPos;
    }

    protected abstract PathFinder createPathFinder(int maxVisitedNodes);

    public void setSpeedModifier(double speed) {
        speedModifier = speed;
    }

    public void recomputePath() {
        if (level.getGameTime() - timeLastRecompute <= 20L) {
            hasDelayedRecomputation = true;
        } else if (targetPos != null) {
            path = null;
            path = createPath(targetPos, reachRange);
            timeLastRecompute = level.getGameTime();
            hasDelayedRecomputation = false;
        }
    }

    public final Path createPath(double x, double y, double z, int accuracy) {
        return createPath(BlockPos.containing(x, y, z), accuracy);
    }

    public Path createPath(Stream<BlockPos> targets, int accuracy) {
        return createPath(targets.collect(Collectors.toSet()), 8, false, accuracy);
    }

    public Path createPath(Set<BlockPos> positions, int distance) {
        return createPath(positions, 8, false, distance);
    }

    public Path createPath(BlockPos pos, int accuracy) {
        return createPath(ImmutableSet.of(pos), 8, false, accuracy);
    }

    public Path createPath(BlockPos pos, int regionOffset, int accuracy) {
        return createPath(ImmutableSet.of(pos), 8, false, regionOffset, accuracy);
    }

    public Path createPath(Entity entity, int accuracy) {
        return createPath(ImmutableSet.of(entity.blockPosition()), 16, true, accuracy);
    }

    protected Path createPath(Set<BlockPos> targets, int regionOffset, boolean offsetUpward, int accuracy) {
        return createPath(targets, regionOffset, offsetUpward, accuracy, (float) mob.getAttributeValue(Attributes.FOLLOW_RANGE));
    }

    protected Path createPath(Set<BlockPos> targets, int regionOffset, boolean offsetUpward, int accuracy, float followRange) {
        if (targets.isEmpty() || mob.getY() < level.getMinBuildHeight() || !canUpdatePath()) return null;
        if (path != null && !path.isDone() && targets.contains(targetPos)) return path;
        BlockPos from = offsetUpward ? mob.blockPosition().above() : mob.blockPosition();
        int far = (int) (followRange + regionOffset);
        PathNavigationRegion region = new PathNavigationRegion(level, from.offset(-far, -far, -far), from.offset(far, far, far));
        Path found = pathFinder.findPath(region, mob, targets, followRange, accuracy, maxVisitedNodesMultiplier);
        if (found != null && found.getTarget() != null) {
            targetPos = found.getTarget();
            reachRange = accuracy;
            resetStuckTimeout();
        }
        return found;
    }

    public boolean moveTo(double x, double y, double z, double speed) {
        return moveTo(createPath(x, y, z, 1), speed);
    }

    public boolean moveTo(double x, double y, double z, int accuracy, double speed) {
        return moveTo(createPath(x, y, z, accuracy), speed);
    }

    public boolean moveTo(Entity entity, double speed) {
        Path way = createPath(entity, 1);
        return way != null && moveTo(way, speed);
    }

    public boolean moveTo(Path pathentity, double speed) {
        if (pathentity == null) {
            path = null;
            return false;
        }
        if (!pathentity.sameAs(path)) path = pathentity;
        if (isDone()) return false;
        trimPath();
        if (path.getNodeCount() <= 0) return false;
        speedModifier = speed;
        lastStuckCheck = tick;
        lastStuckCheckPos = getTempMobPos();
        return true;
    }

    public Path getPath() {
        return path;
    }

    public void tick() {
        tick++;
        if (hasDelayedRecomputation) recomputePath();
        if (isDone()) return;
        if (canUpdatePath()) {
            followThePath();
        } else if (path != null && !path.isDone()) {
            Vec3 here = getTempMobPos(), next = path.getNextEntityPos(mob);
            if (here.y > next.y && !mob.onGround() && Mth.floor(here.x) == Mth.floor(next.x) && Mth.floor(here.z) == Mth.floor(next.z)) path.advance();
        }
        if (isDone()) return;
        Vec3 next = path.getNextEntityPos(mob);
        mob.getMoveControl().setWantedPosition(next.x, getGroundY(next), next.z, speedModifier);
    }

    protected double getGroundY(Vec3 vec) {
        BlockPos at = BlockPos.containing(vec);
        return level.getBlockState(at.below()).isAir() ? vec.y : WalkNodeEvaluator.getFloorLevel(level, at);
    }

    protected void followThePath() {
        Vec3 here = getTempMobPos();
        maxDistanceToWaypoint = mob.getBbWidth() > 0.75F ? mob.getBbWidth() / 2.0F : 0.75F - mob.getBbWidth() / 2.0F;
        Vec3i next = path.getNextNodePos();
        double x = Math.abs(mob.getX() - (next.getX() + 0.5)), y = Math.abs(mob.getY() - next.getY()), z = Math.abs(mob.getZ() - (next.getZ() + 0.5));
        boolean there = x < maxDistanceToWaypoint && z < maxDistanceToWaypoint && y < horizonNear();
        if (there || canCutCorner(path.getNextNode().type) && shouldTargetNextNodeInDirection(here)) path.advance();
        doStuckDetection(here);
    }

    /** How near its height it must be to a place to have reached it. */
    double horizonNear() {
        return 1.0;
    }

    private boolean shouldTargetNextNodeInDirection(Vec3 here) {
        if (path.getNextNodeIndex() + 1 >= path.getNodeCount()) return false;
        Vec3 next = Vec3.atBottomCenterOf(path.getNextNodePos());
        if (!here.closerThan(next, 2.0)) return false;
        if (canMoveDirectly(here, path.getNextEntityPos(mob))) return true;
        Vec3 after = Vec3.atBottomCenterOf(path.getNodePos(path.getNextNodeIndex() + 1)), toNext = next.subtract(here), toAfter = after.subtract(here);
        double one = toNext.lengthSqr(), two = toAfter.lengthSqr();
        if (!(two < one) && !(one < 0.5)) return false;
        return toAfter.normalize().dot(toNext.normalize()) < 0.0;
    }

    protected void doStuckDetection(Vec3 positionVec3) {
        if (tick - lastStuckCheck > 100) {
            float speed = mob.getSpeed() >= 1.0F ? mob.getSpeed() : mob.getSpeed() * mob.getSpeed();
            float far = speed * 100.0F * 0.25F;
            if (positionVec3.distanceToSqr(lastStuckCheckPos) < far * far) {
                isStuck = true;
                stop();
            } else {
                isStuck = false;
            }
            lastStuckCheck = tick;
            lastStuckCheckPos = positionVec3;
        }
        if (path == null || path.isDone()) return;
        Vec3i next = path.getNextNodePos();
        long now = level.getGameTime();
        if (next.equals(timeoutCachedNode)) {
            timeoutTimer += now - lastTimeoutCheck;
        } else {
            timeoutCachedNode = next;
            double far = positionVec3.distanceTo(Vec3.atBottomCenterOf(timeoutCachedNode));
            timeoutLimit = mob.getSpeed() > 0.0F ? far / mob.getSpeed() * 20.0 : 0.0;
        }
        if (timeoutLimit > 0.0 && timeoutTimer > timeoutLimit * 3.0) {
            resetStuckTimeout();
            stop();
        }
        lastTimeoutCheck = now;
    }

    private void resetStuckTimeout() {
        timeoutCachedNode = Vec3i.ZERO;
        timeoutTimer = 0L;
        timeoutLimit = 0.0;
        isStuck = false;
    }

    public boolean isDone() {
        return path == null || path.isDone();
    }

    public boolean isInProgress() {
        return !isDone();
    }

    public void stop() {
        path = null;
    }

    protected abstract Vec3 getTempMobPos();

    protected abstract boolean canUpdatePath();

    /** A place on a cauldron is over its rim, and the next with it. */
    protected void trimPath() {
        if (path == null) return;
        for (int i = 0; i < path.getNodeCount(); i++) {
            Node node = path.getNode(i), next = i + 1 < path.getNodeCount() ? path.getNode(i + 1) : null;
            BlockState state = level.getBlockState(new BlockPos(node.x, node.y, node.z));
            if (!state.is(BlockTags.CAULDRONS)) continue;
            path.replaceNode(i, node.cloneAndMove(node.x, node.y + 1, node.z));
            if (next != null && node.y >= next.y) path.replaceNode(i + 1, node.cloneAndMove(next.x, node.y + 1, next.z));
        }
    }

    protected boolean canMoveDirectly(Vec3 posVec31, Vec3 posVec32) {
        return false;
    }

    public boolean canCutCorner(PathType pathType) {
        return pathType != PathType.DANGER_FIRE && pathType != PathType.DANGER_OTHER && pathType != PathType.WALKABLE_DOOR;
    }

    protected static boolean isClearForMovementBetween(Mob mob, Vec3 pos1, Vec3 pos2, boolean allowSwimming) {
        Vec3 to = new Vec3(pos2.x, pos2.y + mob.getBbHeight() * 0.5, pos2.z);
        return mob.level().clip(new ClipContext(pos1, to, ClipContext.Block.COLLIDER, allowSwimming ? ClipContext.Fluid.ANY : ClipContext.Fluid.NONE, mob)).getType() == HitResult.Type.MISS;
    }

    public boolean isStableDestination(BlockPos pos) {
        BlockPos under = pos.below();
        return level.getBlockState(under).isSolidRender(level, under);
    }

    public NodeEvaluator getNodeEvaluator() {
        return nodeEvaluator;
    }

    public void setCanFloat(boolean canSwim) {
        nodeEvaluator.setCanFloat(canSwim);
    }

    public boolean canFloat() {
        return nodeEvaluator.canFloat();
    }

    public boolean shouldRecomputePath(BlockPos pos) {
        if (hasDelayedRecomputation || path == null || path.isDone() || path.getNodeCount() == 0) return false;
        Node end = path.getEndNode();
        Vec3 middle = new Vec3((end.x + mob.getX()) / 2.0, (end.y + mob.getY()) / 2.0, (end.z + mob.getZ()) / 2.0);
        return pos.closerToCenterThan(middle, path.getNodeCount() - path.getNextNodeIndex());
    }

    public float getMaxDistanceToWaypoint() {
        return maxDistanceToWaypoint;
    }

    public boolean isStuck() {
        return isStuck;
    }
}
