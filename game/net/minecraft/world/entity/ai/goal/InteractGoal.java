package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

/** The stand-in for the game's InteractGoal: a look for which one stands still. */
public class InteractGoal extends LookAtPlayerGoal {
    public InteractGoal(Mob mob, Class<? extends LivingEntity> lookAtType, float lookDistance) {
        super(mob, lookAtType, lookDistance);
        setFlags(EnumSet.of(Flag.LOOK, Flag.MOVE));
    }

    public InteractGoal(Mob mob, Class<? extends LivingEntity> lookAtType, float lookDistance, float probability) {
        super(mob, lookAtType, lookDistance, probability);
        setFlags(EnumSet.of(Flag.LOOK, Flag.MOVE));
    }
}
