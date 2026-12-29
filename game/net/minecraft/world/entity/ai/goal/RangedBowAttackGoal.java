package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.BowItem;

/** The stand-in for the game's RangedBowAttackGoal: one goes round whom it is after, a bow drawn, after Horizon's mobs/undead.rs (MIT; compared: probe/MindProbe). */
public class RangedBowAttackGoal<T extends Mob & RangedAttackMob> extends Goal {
    private final T mob;
    private final double speedModifier;
    private int attackIntervalMin;
    private final float attackRadiusSqr;
    private int attackTime = -1;
    private int seeTime;
    private boolean strafingClockwise;
    private boolean strafingBackwards;
    private int strafingTime = -1;

    @SuppressWarnings("unchecked")
    public <M extends Monster & RangedAttackMob> RangedBowAttackGoal(M mob, double speedModifier, int attackIntervalMin, float attackRadius) {
        this((T) mob, speedModifier, attackIntervalMin, attackRadius);
    }

    public RangedBowAttackGoal(T mob, double speedModifier, int attackIntervalMin, float attackRadius) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.attackIntervalMin = attackIntervalMin;
        this.attackRadiusSqr = attackRadius * attackRadius;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    public void setMinAttackInterval(int attackCooldown) {
        attackIntervalMin = attackCooldown;
    }

    @Override
    public boolean canUse() {
        return mob.getTarget() != null && isHoldingBow();
    }

    protected boolean isHoldingBow() {
        return mob.isHolding(stack -> stack.getItem() instanceof BowItem);
    }

    @Override
    public boolean canContinueToUse() {
        return (canUse() || !mob.getNavigation().isDone()) && isHoldingBow();
    }

    @Override
    public void start() {
        super.start();
        mob.setAggressive(true);
    }

    @Override
    public void stop() {
        super.stop();
        mob.setAggressive(false);
        seeTime = 0;
        attackTime = -1;
        mob.stopUsingItem();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity target = mob.getTarget();
        if (target == null) return;
        double far = mob.distanceToSqr(target.getX(), target.getY(), target.getZ());
        boolean sees = mob.getSensing().hasLineOfSight(target);
        if (sees != seeTime > 0) seeTime = 0;
        seeTime += sees ? 1 : -1;
        if (far <= attackRadiusSqr && seeTime >= 20) {
            mob.getNavigation().stop();
            strafingTime++;
        } else {
            mob.getNavigation().moveTo(target, speedModifier);
            strafingTime = -1;
        }
        if (strafingTime >= 20) {
            if (mob.getRandom().nextFloat() < 0.3) strafingClockwise = !strafingClockwise;
            if (mob.getRandom().nextFloat() < 0.3) strafingBackwards = !strafingBackwards;
            strafingTime = 0;
        }
        if (strafingTime > -1) {
            if (far > attackRadiusSqr * 0.75F) strafingBackwards = false;
            else if (far < attackRadiusSqr * 0.25F) strafingBackwards = true;
            mob.getMoveControl().strafe(strafingBackwards ? -0.5F : 0.5F, strafingClockwise ? 0.5F : -0.5F);
            if (mob.getControlledVehicle() instanceof Mob ridden) ridden.lookAt(target, 30.0F, 30.0F);
            mob.lookAt(target, 30.0F, 30.0F);
        } else {
            mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
        }
        if (mob.isUsingItem()) {
            if (!sees && seeTime < -60) {
                mob.stopUsingItem();
            } else if (sees && mob.getTicksUsingItem() >= 20) {
                int drawn = mob.getTicksUsingItem();
                mob.stopUsingItem();
                mob.performRangedAttack(target, BowItem.getPowerForTime(drawn));
                attackTime = attackIntervalMin;
            }
        } else if (--attackTime <= 0 && seeTime >= -60) {
            mob.startUsingItem(ProjectileUtil.getWeaponHoldingHand(mob, item -> item instanceof BowItem));
        }
    }
}
