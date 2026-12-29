package net.minecraft.world.entity.ai.goal.target;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

/** The stand-in for the game's OwnerHurtByTargetGoal: a pet goes after what hurt its owner, after Horizon's mobs/tame.rs (MIT; compared: probe/MindProbe). */
public class OwnerHurtByTargetGoal extends TargetGoal {
    private final TamableAnimal tameAnimal;
    private LivingEntity whom;
    private int timestamp;

    public OwnerHurtByTargetGoal(TamableAnimal tameAnimal) {
        super(tameAnimal, false);
        this.tameAnimal = tameAnimal;
        setFlags(EnumSet.of(Goal.Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        if (!tameAnimal.isTame() || tameAnimal.isOrderedToSit()) return false;
        LivingEntity owner = tameAnimal.getOwner();
        if (owner == null) return false;
        whom = owner.getLastHurtByMob();
        return owner.getLastHurtByMobTimestamp() != timestamp && canAttack(whom, TargetingConditions.DEFAULT) && tameAnimal.wantsToAttack(whom, owner);
    }

    @Override
    public void start() {
        mob.setTarget(whom);
        LivingEntity owner = tameAnimal.getOwner();
        if (owner != null) timestamp = owner.getLastHurtByMobTimestamp();
        super.start();
    }
}
