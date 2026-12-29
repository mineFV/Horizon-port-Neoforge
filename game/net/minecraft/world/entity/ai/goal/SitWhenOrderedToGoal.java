package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;

/** The stand-in for the game's SitWhenOrderedToGoal: a pet sits as it was told to, unless its owner is near and was struck, after Horizon's mobs/tame.rs (MIT; compared: probe/MindProbe). */
public class SitWhenOrderedToGoal extends Goal {
    private final TamableAnimal mob;

    public SitWhenOrderedToGoal(TamableAnimal mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.JUMP, Flag.MOVE));
    }

    @Override
    public boolean canContinueToUse() {
        return mob.isOrderedToSit();
    }

    @Override
    public boolean canUse() {
        if (!mob.isTame() || mob.isInWaterOrBubble() || !mob.onGround()) return false;
        LivingEntity owner = mob.getOwner();
        if (owner == null) return true;
        return (mob.distanceToSqr(owner) >= 144.0 || owner.getLastHurtByMob() == null) && mob.isOrderedToSit();
    }

    @Override
    public void start() {
        mob.getNavigation().stop();
        mob.setInSittingPose(true);
    }

    @Override
    public void stop() {
        mob.setInSittingPose(false);
    }
}
