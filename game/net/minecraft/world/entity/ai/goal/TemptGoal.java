package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's TemptGoal: one comes to a player who holds what it likes, after Horizon's mobs/goals/tempt.rs (MIT; compared: probe/MindProbe). */
public class TemptGoal extends Goal {
    private static final TargetingConditions TEMPT_TARGETING = TargetingConditions.forNonCombat().range(10.0).ignoreLineOfSight();
    private final TargetingConditions targetingConditions;
    protected final PathfinderMob mob;
    private final double speedModifier;
    /** Where the player was, and how they were turned. */
    private Vec3 stood = Vec3.ZERO;
    private float pitch;
    private float yaw;
    protected Player player;
    private int calmDown;
    private boolean isRunning;
    private final Predicate<ItemStack> items;
    private final boolean canScare;

    public TemptGoal(PathfinderMob mob, double speedModifier, Predicate<ItemStack> items, boolean canScare) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.items = items;
        this.canScare = canScare;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        targetingConditions = TEMPT_TARGETING.copy().selector(this::shouldFollow);
    }

    @Override
    public boolean canUse() {
        if (calmDown > 0) {
            calmDown--;
            return false;
        }
        player = mob.level().getNearestPlayer(targetingConditions, mob);
        return player != null;
    }

    private boolean shouldFollow(LivingEntity entity) {
        return items.test(entity.getMainHandItem()) || items.test(entity.getOffhandItem());
    }

    /** One that takes fright leaves a player who moves, or turns, near it. */
    @Override
    public boolean canContinueToUse() {
        if (canScare()) {
            if (mob.distanceToSqr(player) < 36.0) {
                if (player.distanceToSqr(stood) > 0.010000000000000002 || Math.abs(player.getXRot() - pitch) > 5.0 || Math.abs(player.getYRot() - yaw) > 5.0) return false;
            } else {
                stood = player.position();
            }
            pitch = player.getXRot();
            yaw = player.getYRot();
        }
        return canUse();
    }

    protected boolean canScare() {
        return canScare;
    }

    @Override
    public void start() {
        stood = player.position();
        isRunning = true;
    }

    @Override
    public void stop() {
        player = null;
        mob.getNavigation().stop();
        calmDown = reducedTickDelay(100);
        isRunning = false;
    }

    @Override
    public void tick() {
        mob.getLookControl().setLookAt(player, mob.getMaxHeadYRot() + 20, mob.getMaxHeadXRot());
        if (mob.distanceToSqr(player) < 6.25) mob.getNavigation().stop();
        else mob.getNavigation().moveTo(player, speedModifier);
    }

    public boolean isRunning() {
        return isRunning;
    }
}
