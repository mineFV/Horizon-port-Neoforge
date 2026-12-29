package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** The stand-in for the game's ClimbOnTopOfPowderSnowGoal: one that walks on powder snow jumps out of it, after Horizon's mobs/goals.rs (MIT). */
public class ClimbOnTopOfPowderSnowGoal extends Goal {
    private final Mob mob;
    private final Level level;

    public ClimbOnTopOfPowderSnowGoal(Mob mob, Level level) {
        this.mob = mob;
        this.level = level;
        setFlags(EnumSet.of(Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if (!mob.wasInPowderSnow && !mob.isInPowderSnow || !mob.getType().is(EntityTypeTags.POWDER_SNOW_WALKABLE_MOBS)) return false;
        BlockPos over = mob.blockPosition().above();
        BlockState state = level.getBlockState(over);
        return state.is(Blocks.POWDER_SNOW) || state.getCollisionShape(level, over).isEmpty();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        mob.getJumpControl().jump();
    }
}
