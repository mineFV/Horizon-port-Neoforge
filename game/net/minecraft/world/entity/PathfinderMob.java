package net.minecraft.world.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;

/** The stand-in for the game's PathfinderMob: one that finds its way (after Horizon's mobs/ai/walk_target.rs; compared: probe/MindProbe). */
public abstract class PathfinderMob extends Mob {
    protected static final float DEFAULT_WALK_TARGET_VALUE = 0.0F;

    protected PathfinderMob(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
    }

    /** Not the game's: one of Horizon's world's (HorizonEntities). */
    protected PathfinderMob(HorizonFacts facts) {
        super(facts);
    }

    /** How much it likes to walk there. */
    public float getWalkTargetValue(BlockPos pos) {
        return getWalkTargetValue(pos, level());
    }

    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        return DEFAULT_WALK_TARGET_VALUE;
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, MobSpawnType spawnReason) {
        return getWalkTargetValue(blockPosition(), level) >= 0.0F;
    }

    public boolean isPathFinding() {
        return !getNavigation().isDone();
    }

    /** Whether it runs for its life: one of its goals that do is at it. */
    public boolean isPanicking() {
        if (goalSelector == null) return "true".equals(net.minecraft.world.level.HorizonAsk.ask("panics " + horizonKey()));
        for (WrappedGoal goal : goalSelector.getAvailableGoals()) if (goal.isRunning() && goal.getGoal() instanceof PanicGoal) return true;
        return false;
    }

    protected boolean shouldStayCloseToLeashHolder() {
        return true;
    }

    protected double followLeashSpeed() {
        return 1.0;
    }
}
