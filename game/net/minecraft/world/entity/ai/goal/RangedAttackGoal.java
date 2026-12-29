package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.RangedAttackMob;

/** The stand-in for the game's RangedAttackGoal: one shoots at whom it is after, sooner the nearer they are, after Horizon's mobs/witch.rs (MIT; compared: probe/MindProbe). */
public class RangedAttackGoal extends Goal {
    private final Mob mob;
    private final RangedAttackMob rangedAttackMob;
    private LivingEntity target;
    private int attackTime = -1;
    private final double speedModifier;
    private int seeTime;
    private final int attackIntervalMin;
    private final int attackIntervalMax;
    private final float attackRadius;
    private final float attackRadiusSqr;

    public RangedAttackGoal(RangedAttackMob rangedAttackMob, double speedModifier, int attackInterval, float attackRadius) {
        this(rangedAttackMob, speedModifier, attackInterval, attackInterval, attackRadius);
    }

    public RangedAttackGoal(RangedAttackMob rangedAttackMob, double speedModifier, int attackIntervalMin, int attackIntervalMax, float attackRadius) {
        if (!(rangedAttackMob instanceof LivingEntity)) throw new IllegalArgumentException("ArrowAttackGoal requires Mob implements RangedAttackMob");
        this.rangedAttackMob = rangedAttackMob;
        this.mob = (Mob) rangedAttackMob;
        this.speedModifier = speedModifier;
        this.attackIntervalMin = attackIntervalMin;
        this.attackIntervalMax = attackIntervalMax;
        this.attackRadius = attackRadius;
        this.attackRadiusSqr = attackRadius * attackRadius;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity after = mob.getTarget();
        if (after == null || !after.isAlive()) return false;
        target = after;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return canUse() || target.isAlive() && !mob.getNavigation().isDone();
    }

    @Override
    public void stop() {
        target = null;
        seeTime = 0;
        attackTime = -1;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        double far = mob.distanceToSqr(target.getX(), target.getY(), target.getZ());
        boolean sees = mob.getSensing().hasLineOfSight(target);
        seeTime = sees ? seeTime + 1 : 0;
        if (far <= attackRadiusSqr && seeTime >= 5) mob.getNavigation().stop();
        else mob.getNavigation().moveTo(target, speedModifier);
        mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
        attackTime--;
        if (attackTime == 0) {
            if (!sees) return;
            float part = (float) Math.sqrt(far) / attackRadius;
            rangedAttackMob.performRangedAttack(target, Mth.clamp(part, 0.1F, 1.0F));
            attackTime = Mth.floor(part * (attackIntervalMax - attackIntervalMin) + attackIntervalMin);
        } else if (attackTime < 0) {
            attackTime = Mth.floor(Mth.lerp(Math.sqrt(far) / attackRadius, attackIntervalMin, attackIntervalMax));
        }
    }
}
