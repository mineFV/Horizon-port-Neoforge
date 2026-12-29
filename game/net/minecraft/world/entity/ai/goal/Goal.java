package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;

/** The stand-in for the game's Goal: something a mob of the mod's sets itself to do (GoalSelector; observed: probe/OwnEntityProbe). */
public abstract class Goal {
    private final EnumSet<Flag> flags = EnumSet.noneOf(Flag.class);

    public abstract boolean canUse();

    public boolean canContinueToUse() {
        return canUse();
    }

    public boolean isInterruptable() {
        return true;
    }

    public void start() {}

    public void stop() {}

    public boolean requiresUpdateEveryTick() {
        return false;
    }

    public void tick() {}

    public void setFlags(EnumSet<Flag> flagSet) {
        flags.clear();
        flags.addAll(flagSet);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName();
    }

    public EnumSet<Flag> getFlags() {
        return flags;
    }

    /** That many ticks, as this one counts them: every second one, unless it asks for each. */
    protected int adjustedTickDelay(int adjustment) {
        return requiresUpdateEveryTick() ? adjustment : reducedTickDelay(adjustment);
    }

    protected static int reducedTickDelay(int reduction) {
        return -Math.floorDiv(-reduction, 2);
    }

    /** The stand-in for Goal.Flag: what of a mob a goal takes over; one at a time does each. */
    public enum Flag {
        MOVE,
        LOOK,
        JUMP,
        TARGET
    }
}
