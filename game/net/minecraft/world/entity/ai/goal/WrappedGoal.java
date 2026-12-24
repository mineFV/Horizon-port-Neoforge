package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;

/** The stand-in for the game's WrappedGoal: a goal of a GoalSelector's, its rank there, and whether it runs. */
public class WrappedGoal extends Goal {
    private final Goal goal;
    private final int priority;
    private boolean isRunning;

    public WrappedGoal(int priority, Goal goal) {
        this.priority = priority;
        this.goal = goal;
    }

    public boolean canBeReplacedBy(WrappedGoal other) {
        return isInterruptable() && other.getPriority() < getPriority();
    }

    @Override
    public boolean canUse() {
        return goal.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        return goal.canContinueToUse();
    }

    @Override
    public boolean isInterruptable() {
        return goal.isInterruptable();
    }

    @Override
    public void start() {
        if (isRunning) return;
        isRunning = true;
        goal.start();
    }

    @Override
    public void stop() {
        if (!isRunning) return;
        isRunning = false;
        goal.stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return goal.requiresUpdateEveryTick();
    }

    @Override
    protected int adjustedTickDelay(int adjustment) {
        return goal.adjustedTickDelay(adjustment);
    }

    @Override
    public void tick() {
        goal.tick();
    }

    @Override
    public void setFlags(EnumSet<Flag> flagSet) {
        goal.setFlags(flagSet);
    }

    @Override
    public EnumSet<Flag> getFlags() {
        return goal.getFlags();
    }

    public boolean isRunning() {
        return isRunning;
    }

    public int getPriority() {
        return priority;
    }

    public Goal getGoal() {
        return goal;
    }

    /** Observed: by its goal alone, whatever its rank. */
    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof WrappedGoal w && goal.equals(w.goal);
    }

    @Override
    public int hashCode() {
        return goal.hashCode();
    }
}
