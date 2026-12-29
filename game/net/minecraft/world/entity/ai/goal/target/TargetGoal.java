package net.minecraft.world.entity.ai.goal.target;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;

/** The stand-in for the game's TargetGoal: one stays after another as long as it may and sees it, after Horizon's mobs/goals.rs (MIT; compared: probe/MindProbe). */
public abstract class TargetGoal extends Goal {
    protected final Mob mob;
    protected final boolean mustSee;
    private final boolean mustReach;
    /** Whether the last looked at could be reached: 0 before one looked, 1 yes, 2 no; and for how long that holds. */
    private int reachCache;
    private int reachCacheTime;
    private int unseenTicks;
    protected LivingEntity targetMob;
    protected int unseenMemoryTicks = 60;

    public TargetGoal(Mob mob, boolean mustSee) {
        this(mob, mustSee, false);
    }

    public TargetGoal(Mob mob, boolean mustSee, boolean mustReach) {
        this.mob = mob;
        this.mustSee = mustSee;
        this.mustReach = mustReach;
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity target = mob.getTarget();
        if (target == null) target = targetMob;
        if (target == null || !mob.canAttack(target) || mob.isAlliedTo(target)) return false;
        double most = getFollowDistance();
        if (mob.distanceToSqr(target) > most * most) return false;
        if (mustSee) {
            if (mob.getSensing().hasLineOfSight(target)) unseenTicks = 0;
            else if (++unseenTicks > reducedTickDelay(unseenMemoryTicks)) return false;
        }
        mob.setTarget(target);
        return true;
    }

    protected double getFollowDistance() {
        return mob.getAttributeValue(Attributes.FOLLOW_RANGE);
    }

    @Override
    public void start() {
        reachCache = 0;
        reachCacheTime = 0;
        unseenTicks = 0;
    }

    @Override
    public void stop() {
        mob.setTarget(null);
        targetMob = null;
    }

    protected boolean canAttack(LivingEntity potentialTarget, TargetingConditions targetPredicate) {
        if (potentialTarget == null || !targetPredicate.test(mob, potentialTarget) || !mob.isWithinRestriction(potentialTarget.blockPosition())) return false;
        if (!mustReach) return true;
        if (--reachCacheTime <= 0) reachCache = 0;
        if (reachCache == 0) reachCache = canReach(potentialTarget) ? 1 : 2;
        return reachCache != 2;
    }

    /** Whether its way ends within a block and a half of it. */
    private boolean canReach(LivingEntity target) {
        reachCacheTime = reducedTickDelay(10 + mob.getRandom().nextInt(5));
        Path path = mob.getNavigation().createPath(target, 0);
        Node end = path == null ? null : path.getEndNode();
        if (end == null) return false;
        int x = end.x - target.getBlockX(), z = end.z - target.getBlockZ();
        return x * x + z * z <= 2.25;
    }

    public TargetGoal setUnseenMemoryTicks(int unseenMemoryTicks) {
        this.unseenMemoryTicks = unseenMemoryTicks;
        return this;
    }
}
