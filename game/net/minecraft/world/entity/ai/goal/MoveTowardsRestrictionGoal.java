package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's MoveTowardsRestrictionGoal: one that is out of its place goes back, after Horizon's mobs/trader.rs (MIT; compared: probe/MindProbe). */
public class MoveTowardsRestrictionGoal extends Goal {
    private final PathfinderMob mob;
    private Vec3 wanted;
    private final double speedModifier;

    public MoveTowardsRestrictionGoal(PathfinderMob mob, double speedModifier) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (mob.isWithinRestriction()) return false;
        Vec3 to = DefaultRandomPos.getPosTowards(mob, 16, 7, Vec3.atBottomCenterOf(mob.getRestrictCenter()), (float) (Math.PI / 2));
        if (to == null) return false;
        wanted = to;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return !mob.getNavigation().isDone();
    }

    @Override
    public void start() {
        mob.getNavigation().moveTo(wanted.x, wanted.y, wanted.z, speedModifier);
    }
}
