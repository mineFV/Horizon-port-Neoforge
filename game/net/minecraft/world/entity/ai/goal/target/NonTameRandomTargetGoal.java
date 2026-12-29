package net.minecraft.world.entity.ai.goal.target;

import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;

/** The stand-in for the game's NonTameRandomTargetGoal: a wild one goes after those of a kind (compared: probe/MindProbe). */
public class NonTameRandomTargetGoal<T extends LivingEntity> extends NearestAttackableTargetGoal<T> {
    private final TamableAnimal tamableMob;

    public NonTameRandomTargetGoal(TamableAnimal tamableMob, Class<T> targetType, boolean mustSee, Predicate<LivingEntity> targetPredicate) {
        super(tamableMob, targetType, 10, mustSee, false, targetPredicate);
        this.tamableMob = tamableMob;
    }

    @Override
    public boolean canUse() {
        return !tamableMob.isTame() && super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        return targetConditions != null ? targetConditions.test(mob, target) : super.canContinueToUse();
    }
}
