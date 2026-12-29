package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's MeleeAttackGoal: one goes to whom it is after and strikes, after Horizon's mobs/goals.rs (MIT; compared: probe/MindProbe). */
public class MeleeAttackGoal extends Goal {
    protected final PathfinderMob mob;
    private final double speedModifier;
    private final boolean followingTargetEvenIfNotSeen;
    private Path path;
    /** Where the other was as its way was last looked for. */
    private Vec3 went = Vec3.ZERO;
    private int ticksUntilNextPathRecalculation;
    private int ticksUntilNextAttack;
    private long lastCanUseCheck;

    public MeleeAttackGoal(PathfinderMob mob, double speedModifier, boolean followingTargetEvenIfNotSeen) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.followingTargetEvenIfNotSeen = followingTargetEvenIfNotSeen;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    /** Looked at once a second. */
    @Override
    public boolean canUse() {
        long now = mob.level().getGameTime();
        if (now - lastCanUseCheck < 20L) return false;
        lastCanUseCheck = now;
        LivingEntity target = mob.getTarget();
        if (target == null || !target.isAlive()) return false;
        path = mob.getNavigation().createPath(target, 0);
        return path != null || mob.isWithinMeleeAttackRange(target);
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity target = mob.getTarget();
        if (target == null || !target.isAlive()) return false;
        if (!followingTargetEvenIfNotSeen) return !mob.getNavigation().isDone();
        return mob.isWithinRestriction(target.blockPosition()) && !(target instanceof Player player && (player.isSpectator() || player.isCreative()));
    }

    @Override
    public void start() {
        mob.getNavigation().moveTo(path, speedModifier);
        mob.setAggressive(true);
        ticksUntilNextPathRecalculation = 0;
        ticksUntilNextAttack = 0;
    }

    @Override
    public void stop() {
        if (!EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(mob.getTarget())) mob.setTarget(null);
        mob.setAggressive(false);
        mob.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity target = mob.getTarget();
        if (target == null) return;
        mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
        ticksUntilNextPathRecalculation = Math.max(ticksUntilNextPathRecalculation - 1, 0);
        if ((followingTargetEvenIfNotSeen || mob.getSensing().hasLineOfSight(target)) && ticksUntilNextPathRecalculation <= 0
                && (went.equals(Vec3.ZERO) || target.distanceToSqr(went) >= 1.0 || mob.getRandom().nextFloat() < 0.05F)) {
            went = target.position();
            ticksUntilNextPathRecalculation = 4 + mob.getRandom().nextInt(7);
            double far = mob.distanceToSqr(target);
            if (far > 1024.0) ticksUntilNextPathRecalculation += 10;
            else if (far > 256.0) ticksUntilNextPathRecalculation += 5;
            if (!mob.getNavigation().moveTo(target, speedModifier)) ticksUntilNextPathRecalculation += 15;
            ticksUntilNextPathRecalculation = adjustedTickDelay(ticksUntilNextPathRecalculation);
        }
        ticksUntilNextAttack = Math.max(ticksUntilNextAttack - 1, 0);
        checkAndPerformAttack(target);
    }

    protected void checkAndPerformAttack(LivingEntity target) {
        if (!canPerformAttack(target)) return;
        resetAttackCooldown();
        mob.swing(InteractionHand.MAIN_HAND);
        mob.doHurtTarget(target);
    }

    protected void resetAttackCooldown() {
        ticksUntilNextAttack = adjustedTickDelay(20);
    }

    protected boolean isTimeToAttack() {
        return ticksUntilNextAttack <= 0;
    }

    protected boolean canPerformAttack(LivingEntity entity) {
        return isTimeToAttack() && mob.isWithinMeleeAttackRange(entity) && mob.getSensing().hasLineOfSight(entity);
    }

    protected int getTicksUntilNextAttack() {
        return ticksUntilNextAttack;
    }

    protected int getAttackInterval() {
        return adjustedTickDelay(20);
    }
}
