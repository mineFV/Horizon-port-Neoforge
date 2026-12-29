package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.event.EventHooks;

/** The stand-in for the game's EatBlockGoal: one eats the grass it stands on, or in, after Horizon's mobs/goals.rs (MIT; compared: probe/MindProbe). */
public class EatBlockGoal extends Goal {
    private static final int EAT_ANIMATION_TICKS = 40;
    private final Mob mob;
    private final Level level;
    private int eatAnimationTick;

    public EatBlockGoal(Mob mob) {
        this.mob = mob;
        this.level = mob.level();
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    private boolean tuft(BlockPos pos) {
        return level.getBlockState(pos).is(Blocks.SHORT_GRASS);
    }

    @Override
    public boolean canUse() {
        if (mob.getRandom().nextInt(mob.isBaby() ? 50 : 1000) != 0) return false;
        BlockPos at = mob.blockPosition();
        return tuft(at) || level.getBlockState(at.below()).is(Blocks.GRASS_BLOCK);
    }

    @Override
    public void start() {
        eatAnimationTick = adjustedTickDelay(EAT_ANIMATION_TICKS);
        level.broadcastEntityEvent(mob, (byte) 10);
        mob.getNavigation().stop();
    }

    @Override
    public void stop() {
        eatAnimationTick = 0;
    }

    @Override
    public boolean canContinueToUse() {
        return eatAnimationTick > 0;
    }

    public int getEatAnimationTick() {
        return eatAnimationTick;
    }

    @Override
    public void tick() {
        eatAnimationTick = Math.max(0, eatAnimationTick - 1);
        if (eatAnimationTick != adjustedTickDelay(4)) return;
        BlockPos at = mob.blockPosition(), under = at.below();
        if (tuft(at)) {
            if (EventHooks.canEntityGrief(level, mob)) level.destroyBlock(at, false);
            mob.ate();
        } else if (level.getBlockState(under).is(Blocks.GRASS_BLOCK)) {
            if (EventHooks.canEntityGrief(level, mob)) {
                level.levelEvent(2001, under, Block.getId(Blocks.GRASS_BLOCK.defaultBlockState()));
                level.setBlock(under, Blocks.DIRT.defaultBlockState(), 2);
            }
            mob.ate();
        }
    }
}
