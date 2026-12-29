package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's MoveTowardsTargetGoal: one goes somewhere towards whom it is after, after Horizon's mobs/golem.rs (MIT; compared: probe/MindProbe). */
public class MoveTowardsTargetGoal extends Goal {
    private final PathfinderMob mob;
    private LivingEntity target;
    private Vec3 wanted;
    private final double speedModifier;
    private final float within;

    public MoveTowardsTargetGoal(PathfinderMob mob, double speedModifier, float within) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.within = within;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        target = mob.getTarget();
        if (target == null || target.distanceToSqr(mob) > within * within) return false;
        Vec3 to = DefaultRandomPos.getPosTowards(mob, 16, 7, target.position(), (float) (Math.PI / 2));
        if (to == null) return false;
        wanted = to;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return !mob.getNavigation().isDone() && target.isAlive() && target.distanceToSqr(mob) < within * within;
    }

    @Override
    public void stop() {
        target = null;
        mob.getNavigation().stop();
    }

    @Override
    public void start() {
        mob.getNavigation().moveTo(wanted.x, wanted.y, wanted.z, speedModifier);
    }
}
