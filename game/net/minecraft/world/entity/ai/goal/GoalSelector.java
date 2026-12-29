package net.minecraft.world.entity.ai.goal;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * The stand-in for the game's GoalSelector: which of a mob's goals run, after Horizon's own (its mobs/goals.rs; observed:
 * probe/OwnEntityProbe). A mob of the mod's has the mod's goals run here, in its Java, and what they want of its body told to Horizon.
 */
public class GoalSelector {
    /** Who holds each flag. */
    private final Map<Goal.Flag, WrappedGoal> locked = new EnumMap<>(Goal.Flag.class);
    private final Set<WrappedGoal> goals = new LinkedHashSet<>();
    private final Set<Goal.Flag> disabled = EnumSet.noneOf(Goal.Flag.class);

    public GoalSelector(Supplier<net.minecraft.util.profiling.ProfilerFiller> profiler) {}

    /** Observed: one added twice is there once, at its first rank. */
    public void addGoal(int priority, Goal goal) {
        goals.add(new WrappedGoal(priority, goal));
    }

    /** Observed: those that run aren't stopped. */
    public void removeAllGoals(Predicate<Goal> filter) {
        goals.removeIf(w -> filter.test(w.getGoal()));
    }

    public void removeGoal(Goal goal) {
        for (WrappedGoal w : goals) if (w.getGoal() == goal && w.isRunning()) w.stop();
        goals.removeIf(w -> w.getGoal() == goal);
    }

    private boolean disabled(WrappedGoal goal) {
        for (Goal.Flag f : goal.getFlags()) if (disabled.contains(f)) return true;
        return false;
    }

    private boolean replaces(WrappedGoal goal) {
        for (Goal.Flag f : goal.getFlags()) {
            WrappedGoal holder = locked.get(f);
            if (holder != null && !holder.canBeReplacedBy(goal)) return false;
        }
        return true;
    }

    public void tick() {
        for (WrappedGoal w : goals) if (w.isRunning() && (disabled(w) || !w.canContinueToUse())) w.stop();
        locked.entrySet().removeIf(e -> !e.getValue().isRunning());
        for (WrappedGoal w : goals) {
            if (w.isRunning() || disabled(w) || !replaces(w) || !w.canUse()) continue;
            for (Goal.Flag f : w.getFlags()) {
                WrappedGoal holder = locked.get(f);
                if (holder != null) holder.stop();
                locked.put(f, w);
            }
            w.start();
        }
        tickRunningGoals(true);
    }

    public void tickRunningGoals(boolean tickAllRunning) {
        for (WrappedGoal w : goals) if (w.isRunning() && (tickAllRunning || w.requiresUpdateEveryTick())) w.tick();
    }

    public Set<WrappedGoal> getAvailableGoals() {
        return goals;
    }

    public void disableControlFlag(Goal.Flag flag) {
        disabled.add(flag);
    }

    public void enableControlFlag(Goal.Flag flag) {
        disabled.remove(flag);
    }

    public void setControlFlag(Goal.Flag flag, boolean enabled) {
        if (enabled) enableControlFlag(flag);
        else disableControlFlag(flag);
    }
}
