package net.minecraft.world.entity.ai.goal.target;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

/** The stand-in for the game's OwnerHurtTargetGoal: a pet goes after whom its owner strikes, after Horizon's mobs/tame.rs (MIT; compared: probe/MindProbe). */
public class OwnerHurtTargetGoal extends TargetGoal {
    private final TamableAnimal tameAnimal;
    private LivingEntity whom;
    private int timestamp;

    public OwnerHurtTargetGoal(TamableAnimal tameAnimal) {
        super(tameAnimal, false);
        this.tameAnimal = tameAnimal;
        setFlags(EnumSet.of(Goal.Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        if (!tameAnimal.isTame() || tameAnimal.isOrderedToSit()) return false;
        LivingEntity owner = tameAnimal.getOwner();
        if (owner == null) return false;
        whom = owner.getLastHurtMob();
        return owner.getLastHurtMobTimestamp() != timestamp && canAttack(whom, TargetingConditions.DEFAULT) && tameAnimal.wantsToAttack(whom, owner);
    }

    @Override
    public void start() {
        mob.setTarget(whom);
        LivingEntity owner = tameAnimal.getOwner();
        if (owner != null) timestamp = owner.getLastHurtMobTimestamp();
        super.start();
    }
}
