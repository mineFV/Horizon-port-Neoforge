package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.world.entity.Mob;

/** The stand-in for the game's FloatGoal: a mob in deep water or lava swims up (after Horizon's Float); its paths may go on water once it is made (observed). */
public class FloatGoal extends Goal {
    private final Mob mob;

    public FloatGoal(Mob mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.JUMP));
        mob.getNavigation().setCanFloat(true);
    }

    @Override
    public boolean canUse() {
        return mob.horizonFloats();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (mob.getRandom().nextFloat() < 0.8F) mob.getJumpControl().jump();
    }
}
