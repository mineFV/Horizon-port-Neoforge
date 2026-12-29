package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.LevelReader;

/** The stand-in for the game's MoveToBlockGoal: one looks for a block of a kind, goes there and stays a while, after Horizon's mobs/goals.rs (MIT; compared: probe/MindProbe). */
public abstract class MoveToBlockGoal extends Goal {
    protected final PathfinderMob mob;
    public final double speedModifier;
    protected int nextStartTick;
    protected int tryTicks;
    private int maxStayTicks;
    protected BlockPos blockPos = BlockPos.ZERO;
    private boolean reachedTarget;
    private final int searchRange;
    private final int verticalSearchRange;
    protected int verticalSearchStart;

    public MoveToBlockGoal(PathfinderMob mob, double speedModifier, int searchRange) {
        this(mob, speedModifier, searchRange, 1);
    }

    public MoveToBlockGoal(PathfinderMob mob, double speedModifier, int searchRange, int verticalSearchRange) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.searchRange = searchRange;
        this.verticalSearchRange = verticalSearchRange;
        setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if (nextStartTick > 0) {
            nextStartTick--;
            return false;
        }
        nextStartTick = nextStartTick(mob);
        return findNearestBlock();
    }

    protected int nextStartTick(PathfinderMob creature) {
        return reducedTickDelay(200 + creature.getRandom().nextInt(200));
    }

    @Override
    public boolean canContinueToUse() {
        return tryTicks >= -maxStayTicks && tryTicks <= 1200 && isValidTarget(mob.level(), blockPos);
    }

    @Override
    public void start() {
        moveMobToBlock();
        tryTicks = 0;
        maxStayTicks = mob.getRandom().nextInt(mob.getRandom().nextInt(1200) + 1200) + 1200;
    }

    protected void moveMobToBlock() {
        mob.getNavigation().moveTo(blockPos.getX() + 0.5, blockPos.getY() + 1, blockPos.getZ() + 0.5, speedModifier);
    }

    public double acceptedDistance() {
        return 1.0;
    }

    protected BlockPos getMoveToTarget() {
        return blockPos.above();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        BlockPos to = getMoveToTarget();
        reachedTarget = to.closerToCenterThan(mob.position(), acceptedDistance());
        if (reachedTarget) {
            tryTicks--;
            return;
        }
        tryTicks++;
        if (shouldRecalculatePath()) mob.getNavigation().moveTo(to.getX() + 0.5, to.getY(), to.getZ() + 0.5, speedModifier);
    }

    public boolean shouldRecalculatePath() {
        return tryTicks % 40 == 0;
    }

    protected boolean isReachedTarget() {
        return reachedTarget;
    }

    /** From near to far, by turns above and below, on either side. */
    protected boolean findNearestBlock() {
        BlockPos from = mob.blockPosition();
        for (int y = verticalSearchStart; y <= verticalSearchRange; y = next(y)) for (int far = 0; far < searchRange; far++) for (int x = 0; x <= far; x = next(x)) {
            for (int z = x < far && x > -far ? far : 0; z <= far; z = next(z)) {
                BlockPos pos = from.offset(x, y - 1, z);
                if (!mob.isWithinRestriction(pos) || !isValidTarget(mob.level(), pos)) continue;
                blockPos = pos;
                return true;
            }
        }
        return false;
    }

    private static int next(int at) {
        return at > 0 ? -at : 1 - at;
    }

    protected abstract boolean isValidTarget(LevelReader level, BlockPos pos);
}
