package net.minecraft.world.entity.ai.navigation;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.FlyNodeEvaluator;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's FlyingPathNavigation: the way of one that flies (after Horizon's mobs/nav.rs, MIT; compared: probe/PathProbe). */
public class FlyingPathNavigation extends PathNavigation {
    public FlyingPathNavigation(Mob mob, Level level) {
        super(mob, level);
    }

    @Override
    protected PathFinder createPathFinder(int maxVisitedNodes) {
        nodeEvaluator = new FlyNodeEvaluator();
        nodeEvaluator.setCanPassDoors(true);
        return new PathFinder(nodeEvaluator, maxVisitedNodes);
    }

    @Override
    protected boolean canMoveDirectly(Vec3 posVec31, Vec3 posVec32) {
        return isClearForMovementBetween(mob, posVec31, posVec32, true);
    }

    @Override
    protected boolean canUpdatePath() {
        return canFloat() && mob.isInLiquid() || !mob.isPassenger();
    }

    @Override
    protected Vec3 getTempMobPos() {
        return mob.position();
    }

    @Override
    public Path createPath(Entity entity, int accuracy) {
        return createPath(entity.blockPosition(), accuracy);
    }

    @Override
    public void tick() {
        tick++;
        if (hasDelayedRecomputation) recomputePath();
        if (isDone()) return;
        if (canUpdatePath()) {
            followThePath();
        } else if (path != null && !path.isDone()) {
            Vec3 next = path.getNextEntityPos(mob);
            if (mob.getBlockX() == net.minecraft.util.Mth.floor(next.x) && mob.getBlockY() == net.minecraft.util.Mth.floor(next.y) && mob.getBlockZ() == net.minecraft.util.Mth.floor(next.z)) path.advance();
        }
        if (isDone()) return;
        Vec3 next = path.getNextEntityPos(mob);
        mob.getMoveControl().setWantedPosition(next.x, next.y, next.z, speedModifier);
    }

    public void setCanOpenDoors(boolean canOpenDoors) {
        nodeEvaluator.setCanOpenDoors(canOpenDoors);
    }

    public boolean canPassDoors() {
        return nodeEvaluator.canPassDoors();
    }

    public void setCanPassDoors(boolean canEnterDoors) {
        nodeEvaluator.setCanPassDoors(canEnterDoors);
    }

    public boolean canOpenDoors() {
        return nodeEvaluator.canPassDoors();
    }

    @Override
    public boolean isStableDestination(BlockPos pos) {
        return level.getBlockState(pos).entityCanStandOn(level, pos, mob);
    }
}
