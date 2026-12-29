package net.minecraft.world.entity.ai.navigation;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's GroundPathNavigation: the way of one that walks (after Horizon's mobs/nav.rs, MIT; compared: probe/PathProbe). */
public class GroundPathNavigation extends PathNavigation {
    private boolean avoidSun;

    public GroundPathNavigation(Mob mob, Level level) {
        super(mob, level);
    }

    @Override
    protected PathFinder createPathFinder(int maxVisitedNodes) {
        nodeEvaluator = new WalkNodeEvaluator();
        nodeEvaluator.setCanPassDoors(true);
        return new PathFinder(nodeEvaluator, maxVisitedNodes);
    }

    @Override
    protected boolean canUpdatePath() {
        return mob.onGround() || mob.isInLiquid() || mob.isPassenger();
    }

    @Override
    protected Vec3 getTempMobPos() {
        return new Vec3(mob.getX(), getSurfaceY(), mob.getZ());
    }

    @Override
    public Path createPath(BlockPos pos, int accuracy) {
        if (!level.isLoaded(pos)) return null;
        if (level.getBlockState(pos).isAir()) {
            BlockPos at = pos.below();
            while (at.getY() > level.getMinBuildHeight() && level.getBlockState(at).isAir()) at = at.below();
            if (at.getY() > level.getMinBuildHeight()) return super.createPath(at.above(), accuracy);
            while (at.getY() < level.getMaxBuildHeight() && level.getBlockState(at).isAir()) at = at.above();
            pos = at;
        }
        if (!level.getBlockState(pos).isSolid()) return super.createPath(pos, accuracy);
        BlockPos at = pos.above();
        while (at.getY() < level.getMaxBuildHeight() && level.getBlockState(at).isSolid()) at = at.above();
        return super.createPath(at, accuracy);
    }

    @Override
    public Path createPath(Entity entity, int accuracy) {
        return createPath(entity.blockPosition(), accuracy);
    }

    private int getSurfaceY() {
        if (!mob.isInWater() || !canFloat()) return Mth.floor(mob.getY() + 0.5);
        int y = mob.getBlockY(), up = 0;
        BlockState state = level.getBlockState(BlockPos.containing(mob.getX(), y, mob.getZ()));
        while (state.is(Blocks.WATER)) {
            state = level.getBlockState(BlockPos.containing(mob.getX(), ++y, mob.getZ()));
            if (++up > 16) return mob.getBlockY();
        }
        return y;
    }

    @Override
    protected void trimPath() {
        super.trimPath();
        if (!avoidSun || level.canSeeSky(BlockPos.containing(mob.getX(), mob.getY() + 0.5, mob.getZ()))) return;
        for (int i = 0; i < path.getNodeCount(); i++) {
            Node node = path.getNode(i);
            if (!level.canSeeSky(new BlockPos(node.x, node.y, node.z))) continue;
            path.truncateNodes(i);
            return;
        }
    }

    protected boolean hasValidPathType(PathType pathType) {
        return pathType != PathType.WATER && pathType != PathType.LAVA && pathType != PathType.OPEN;
    }

    public void setCanOpenDoors(boolean canOpenDoors) {
        nodeEvaluator.setCanOpenDoors(canOpenDoors);
    }

    public boolean canPassDoors() {
        return nodeEvaluator.canPassDoors();
    }

    public void setCanPassDoors(boolean canPassDoors) {
        nodeEvaluator.setCanPassDoors(canPassDoors);
    }

    public boolean canOpenDoors() {
        return nodeEvaluator.canPassDoors();
    }

    public void setAvoidSun(boolean avoidSun) {
        this.avoidSun = avoidSun;
    }

    public void setCanWalkOverFences(boolean canWalkOverFences) {
        nodeEvaluator.setCanWalkOverFences(canWalkOverFences);
    }
}
