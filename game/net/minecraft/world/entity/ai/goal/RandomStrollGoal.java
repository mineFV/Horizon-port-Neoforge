package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's RandomStrollGoal: now and then one walks somewhere, after Horizon's mobs/goals.rs (MIT; compared: probe/MindProbe). */
public class RandomStrollGoal extends Goal {
    public static final int DEFAULT_INTERVAL = 120;
    protected final PathfinderMob mob;
    protected double wantedX;
    protected double wantedY;
    protected double wantedZ;
    protected final double speedModifier;
    protected int interval;
    protected boolean forceTrigger;
    private final boolean checkNoActionTime;

    public RandomStrollGoal(PathfinderMob mob, double speedModifier) {
        this(mob, speedModifier, DEFAULT_INTERVAL);
    }

    public RandomStrollGoal(PathfinderMob mob, double speedModifier, int interval) {
        this(mob, speedModifier, interval, true);
    }

    public RandomStrollGoal(PathfinderMob mob, double speedModifier, int interval, boolean checkNoActionTime) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.interval = interval;
        this.checkNoActionTime = checkNoActionTime;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (mob.hasControllingPassenger()) return false;
        if (!forceTrigger && (checkNoActionTime && mob.getNoActionTime() >= 100 || mob.getRandom().nextInt(reducedTickDelay(interval)) != 0)) return false;
        Vec3 to = getPosition();
        if (to == null) return false;
        wantedX = to.x;
        wantedY = to.y;
        wantedZ = to.z;
        forceTrigger = false;
        return true;
    }

    protected Vec3 getPosition() {
        return DefaultRandomPos.getPos(mob, 10, 7);
    }

    @Override
    public boolean canContinueToUse() {
        return !mob.getNavigation().isDone() && !mob.hasControllingPassenger();
    }

    @Override
    public void start() {
        mob.getNavigation().moveTo(wantedX, wantedY, wantedZ, speedModifier);
    }

    @Override
    public void stop() {
        mob.getNavigation().stop();
        super.stop();
    }

    public void trigger() {
        forceTrigger = true;
    }

    public void setInterval(int newchance) {
        interval = newchance;
    }
}
