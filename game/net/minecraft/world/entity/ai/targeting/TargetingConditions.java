package net.minecraft.world.entity.ai.targeting;

import java.util.function.Predicate;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

/** The stand-in for the game's TargetingConditions: whom one may look for, after Horizon's mobs/goals.rs (MIT; compared: probe/MindProbe). */
public class TargetingConditions {
    public static final TargetingConditions DEFAULT = forCombat();
    private final boolean isCombat;
    private double range = -1.0;
    private boolean checkLineOfSight = true;
    private boolean testInvisible = true;
    private Predicate<LivingEntity> selector;

    private TargetingConditions(boolean isCombat) {
        this.isCombat = isCombat;
    }

    public static TargetingConditions forCombat() {
        return new TargetingConditions(true);
    }

    public static TargetingConditions forNonCombat() {
        return new TargetingConditions(false);
    }

    public TargetingConditions copy() {
        TargetingConditions same = new TargetingConditions(isCombat);
        same.range = range;
        same.checkLineOfSight = checkLineOfSight;
        same.testInvisible = testInvisible;
        same.selector = selector;
        return same;
    }

    public TargetingConditions range(double distance) {
        range = distance;
        return this;
    }

    public TargetingConditions ignoreLineOfSight() {
        checkLineOfSight = false;
        return this;
    }

    public TargetingConditions ignoreInvisibilityTesting() {
        testInvisible = false;
        return this;
    }

    public TargetingConditions selector(Predicate<LivingEntity> customPredicate) {
        selector = customPredicate;
        return this;
    }

    public boolean test(LivingEntity attacker, LivingEntity target) {
        if (attacker == target || !target.canBeSeenByAnyone() || selector != null && !selector.test(target)) return false;
        if (attacker == null) return !isCombat || target.canBeSeenAsEnemy() && target.level().getDifficulty() != Difficulty.PEACEFUL;
        if (isCombat && (!attacker.canAttack(target) || !attacker.canAttackType(target.getType()) || attacker.isAlliedTo(target))) return false;
        if (range > 0.0) {
            double far = Math.max(range * (testInvisible ? target.getVisibilityPercent(attacker) : 1.0), 2.0);
            if (attacker.distanceToSqr(target.getX(), target.getY(), target.getZ()) > far * far) return false;
        }
        return !checkLineOfSight || !(attacker instanceof Mob mob) || mob.getSensing().hasLineOfSight(target);
    }
}
