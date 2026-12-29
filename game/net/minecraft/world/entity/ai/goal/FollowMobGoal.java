package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.pathfinder.PathType;

/** The stand-in for the game's FollowMobGoal: one goes after another kind of mob and keeps its distance, after Horizon's mobs/goals.rs (MIT; compared: probe/MindProbe). */
public class FollowMobGoal extends Goal {
    private final Mob mob;
    private Mob followingMob;
    private final double speedModifier;
    private final PathNavigation navigation;
    private int timeToRecalcPath;
    private final float stopDistance;
    private float oldWaterCost;
    private final float areaSize;

    public FollowMobGoal(Mob mob, double speedModifier, float stopDistance, float areaSize) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.navigation = mob.getNavigation();
        this.stopDistance = stopDistance;
        this.areaSize = areaSize;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        if (!(navigation instanceof GroundPathNavigation) && !(navigation instanceof FlyingPathNavigation)) throw new IllegalArgumentException("Unsupported mob type for FollowMobGoal");
    }

    @Override
    public boolean canUse() {
        for (Mob other : mob.level().getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(areaSize), e -> e.getClass() != mob.getClass())) {
            if (other.isInvisible()) continue;
            followingMob = other;
            return true;
        }
        return false;
    }

    @Override
    public boolean canContinueToUse() {
        return followingMob != null && !navigation.isDone() && mob.distanceToSqr(followingMob) > stopDistance * stopDistance;
    }

    @Override
    public void start() {
        timeToRecalcPath = 0;
        oldWaterCost = mob.getPathfindingMalus(PathType.WATER);
        mob.setPathfindingMalus(PathType.WATER, 0.0F);
    }

    @Override
    public void stop() {
        followingMob = null;
        navigation.stop();
        mob.setPathfindingMalus(PathType.WATER, oldWaterCost);
    }

    /** Too near, or looked at by the one it follows, it goes back. */
    @Override
    public void tick() {
        if (followingMob == null || mob.isLeashed()) return;
        mob.getLookControl().setLookAt(followingMob, 10.0F, mob.getMaxHeadXRot());
        if (--timeToRecalcPath > 0) return;
        timeToRecalcPath = adjustedTickDelay(10);
        double x = mob.getX() - followingMob.getX(), y = mob.getY() - followingMob.getY(), z = mob.getZ() - followingMob.getZ(), far = x * x + y * y + z * z;
        if (far > stopDistance * stopDistance) {
            navigation.moveTo(followingMob, speedModifier);
            return;
        }
        navigation.stop();
        net.minecraft.world.entity.ai.control.LookControl looks = followingMob.getLookControl();
        if (far > stopDistance && (looks.getWantedX() != mob.getX() || looks.getWantedY() != mob.getY() || looks.getWantedZ() != mob.getZ())) return;
        navigation.moveTo(mob.getX() + x, mob.getY(), mob.getZ() + z, speedModifier);
    }
}
