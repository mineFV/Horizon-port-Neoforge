package net.minecraft.world.entity.ai.navigation;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;

/**
 * The stand-in for the game's PathNavigation: where a mob is to go, which its body in Horizon's world does, along the way Horizon's own
 * navigation finds (observed: probe/OwnMobProbe).
 */
public abstract class PathNavigation {
    protected final Mob mob;
    protected final Level level;
    private BlockPos targetPos;
    private boolean canFloat;

    public PathNavigation(Mob mob, Level level) {
        this.mob = mob;
        this.level = level;
    }

    /** The last it was sent to, once there too (observed). */
    public BlockPos getTargetPos() {
        return targetPos;
    }

    /** Whether it finds its way from where it is: on the ground, in a liquid or carried. */
    protected abstract boolean canUpdatePath();

    private Path way(BlockPos to) {
        return mob.getY() < level.getMinBuildHeight() || !canUpdatePath() ? null : new Path(to);
    }

    /** Null when it can't find one from where it is, or that place's chunk isn't loaded (observed); how far it goes isn't known before it is taken. */
    public Path createPath(BlockPos pos, int accuracy) {
        return level.isLoaded(pos) ? way(pos) : null;
    }

    public Path createPath(Entity entity, int accuracy) {
        return createPath(entity.blockPosition(), accuracy);
    }

    public boolean moveTo(double x, double y, double z, double speed) {
        return moveTo(createPath(BlockPos.containing(x, y, z), 1), speed);
    }

    public boolean moveTo(Entity entity, double speed) {
        Path way = createPath(entity, 1);
        return way != null && moveTo(way, speed);
    }

    public boolean moveTo(Path pathentity, double speed) {
        if (pathentity == null) return false;
        targetPos = pathentity.getTarget();
        return mob.horizonAsked("navto", (targetPos.getX() + 0.5) + " " + targetPos.getY() + " " + (targetPos.getZ() + 0.5) + " " + speed).equals("true");
    }

    /** Horizon's own answer; done before it is in its world. */
    public boolean isDone() {
        return !mob.horizonAsked("navdone", "").equals("false");
    }

    public boolean isInProgress() {
        return !isDone();
    }

    public void stop() {
        mob.horizonWants("navstop", "");
    }

    public void setCanFloat(boolean canSwim) {
        canFloat = canSwim;
        mob.horizonWants("navfloat", Boolean.toString(canSwim));
    }

    public boolean canFloat() {
        return canFloat;
    }
}
