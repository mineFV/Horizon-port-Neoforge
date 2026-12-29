package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

/** The stand-in for the game's LookAtPlayerGoal: now and then a mob looks at the nearest of that kind it sees (after Horizon's LookAtPlayer; observed: probe/OwnEntityProbe). */
public class LookAtPlayerGoal extends Goal {
    public static final float DEFAULT_PROBABILITY = 0.02F;
    protected final Mob mob;
    protected Entity lookAt;
    protected final float lookDistance;
    private int lookTime;
    protected final float probability;
    private final boolean onlyHorizontal;
    protected final Class<? extends LivingEntity> lookAtType;

    public LookAtPlayerGoal(Mob mob, Class<? extends LivingEntity> lookAtType, float lookDistance) {
        this(mob, lookAtType, lookDistance, DEFAULT_PROBABILITY);
    }

    public LookAtPlayerGoal(Mob mob, Class<? extends LivingEntity> lookAtType, float lookDistance, float probability) {
        this(mob, lookAtType, lookDistance, probability, false);
    }

    public LookAtPlayerGoal(Mob mob, Class<? extends LivingEntity> lookAtType, float lookDistance, float probability, boolean onlyHorizontal) {
        this.mob = mob;
        this.lookAtType = lookAtType;
        this.lookDistance = lookDistance;
        this.probability = probability;
        this.onlyHorizontal = onlyHorizontal;
        setFlags(EnumSet.of(Flag.LOOK));
    }

    /** One no farther than it looks (two blocks at least), alive, that it sees, and that it doesn't ride with. */
    private boolean seen(LivingEntity one) {
        double reach = Math.max(lookDistance, 2.0F);
        return one != mob && one.isAlive() && !one.isSpectator() && mob.distanceToSqr(one) <= reach * reach && !mob.isPassengerOfSameVehicle(one) && mob.hasLineOfSight(one);
    }

    @Override
    public boolean canUse() {
        if (mob.getRandom().nextFloat() >= probability) return false;
        if (mob.getTarget() != null) lookAt = mob.getTarget();
        java.util.List<? extends LivingEntity> near = lookAtType == Player.class ? mob.level().players()
                : mob.level().getEntitiesOfClass(lookAtType, mob.getBoundingBox().inflate(lookDistance, 3.0, lookDistance), e -> true);
        LivingEntity nearest = null;
        double best = -1.0;
        for (LivingEntity one : near) {
            if (!seen(one)) continue;
            double far = one.distanceToSqr(mob.getX(), mob.getEyeY(), mob.getZ());
            if (best != -1.0 && far >= best) continue;
            best = far;
            nearest = one;
        }
        lookAt = nearest;
        return lookAt != null;
    }

    @Override
    public boolean canContinueToUse() {
        return lookAt.isAlive() && mob.distanceToSqr(lookAt) <= lookDistance * lookDistance && lookTime > 0;
    }

    @Override
    public void start() {
        lookTime = adjustedTickDelay(40 + mob.getRandom().nextInt(40));
    }

    @Override
    public void stop() {
        lookAt = null;
    }

    @Override
    public void tick() {
        if (!lookAt.isAlive()) return;
        mob.getLookControl().setLookAt(lookAt.getX(), onlyHorizontal ? mob.getEyeY() : lookAt.getEyeY(), lookAt.getZ());
        lookTime--;
    }
}
