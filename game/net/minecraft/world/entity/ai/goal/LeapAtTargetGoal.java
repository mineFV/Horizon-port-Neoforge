package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's LeapAtTargetGoal: one jumps at whom it is after, after Horizon's mobs/goals.rs (MIT; compared: probe/MindProbe). */
public class LeapAtTargetGoal extends Goal {
    private final Mob mob;
    private LivingEntity target;
    private final float yd;

    public LeapAtTargetGoal(Mob mob, float yd) {
        this.mob = mob;
        this.yd = yd;
        setFlags(EnumSet.of(Flag.JUMP, Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (mob.hasControllingPassenger()) return false;
        target = mob.getTarget();
        if (target == null) return false;
        double far = mob.distanceToSqr(target);
        return far >= 4.0 && far <= 16.0 && mob.onGround() && mob.getRandom().nextInt(reducedTickDelay(5)) == 0;
    }

    @Override
    public boolean canContinueToUse() {
        return !mob.onGround();
    }

    @Override
    public void start() {
        Vec3 goes = mob.getDeltaMovement(), way = new Vec3(target.getX() - mob.getX(), 0.0, target.getZ() - mob.getZ());
        if (way.lengthSqr() > 1.0E-7) way = way.normalize().scale(0.4).add(goes.scale(0.2));
        mob.setDeltaMovement(way.x, yd, way.z);
    }
}
