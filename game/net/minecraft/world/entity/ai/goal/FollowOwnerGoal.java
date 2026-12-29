package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.pathfinder.PathType;

/** The stand-in for the game's FollowOwnerGoal: a pet goes after its owner, and is there at once when they are far, after Horizon's mobs/tame.rs (MIT; compared: probe/MindProbe). */
public class FollowOwnerGoal extends Goal {
    private final TamableAnimal tamable;
    private LivingEntity owner;
    private final double speedModifier;
    private final PathNavigation navigation;
    private int timeToRecalcPath;
    private final float stopDistance;
    private final float startDistance;
    private float oldWaterCost;

    public FollowOwnerGoal(TamableAnimal tamable, double speedModifier, float startDistance, float stopDistance) {
        this.tamable = tamable;
        this.speedModifier = speedModifier;
        this.navigation = tamable.getNavigation();
        this.startDistance = startDistance;
        this.stopDistance = stopDistance;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        if (!(navigation instanceof GroundPathNavigation) && !(navigation instanceof FlyingPathNavigation)) throw new IllegalArgumentException("Unsupported mob type for FollowOwnerGoal");
    }

    @Override
    public boolean canUse() {
        LivingEntity whose = tamable.getOwner();
        if (whose == null || tamable.unableToMoveToOwner() || tamable.distanceToSqr(whose) < startDistance * startDistance) return false;
        owner = whose;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return !navigation.isDone() && !tamable.unableToMoveToOwner() && tamable.distanceToSqr(owner) > stopDistance * stopDistance;
    }

    @Override
    public void start() {
        timeToRecalcPath = 0;
        oldWaterCost = tamable.getPathfindingMalus(PathType.WATER);
        tamable.setPathfindingMalus(PathType.WATER, 0.0F);
    }

    @Override
    public void stop() {
        owner = null;
        navigation.stop();
        tamable.setPathfindingMalus(PathType.WATER, oldWaterCost);
    }

    @Override
    public void tick() {
        boolean far = tamable.shouldTryTeleportToOwner();
        if (!far) tamable.getLookControl().setLookAt(owner, 10.0F, tamable.getMaxHeadXRot());
        if (--timeToRecalcPath > 0) return;
        timeToRecalcPath = adjustedTickDelay(10);
        if (far) tamable.tryToTeleportToOwner();
        else navigation.moveTo(owner, speedModifier);
    }
}
