package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's BreathAirGoal: one short of air swims up to some, after Horizon's mobs/goals.rs (MIT; compared: probe/MindProbe). */
public class BreathAirGoal extends Goal {
    private final PathfinderMob mob;

    public BreathAirGoal(PathfinderMob mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return mob.getAirSupply() < 140;
    }

    @Override
    public boolean canContinueToUse() {
        return canUse();
    }

    @Override
    public boolean isInterruptable() {
        return false;
    }

    @Override
    public void start() {
        findAirPosition();
    }

    private void findAirPosition() {
        BlockPos found = null;
        for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(mob.getX() - 1.0), mob.getBlockY(), Mth.floor(mob.getZ() - 1.0), Mth.floor(mob.getX() + 1.0), Mth.floor(mob.getY() + 8.0), Mth.floor(mob.getZ() + 1.0))) {
            if (!givesAir(mob.level(), pos)) continue;
            found = pos;
            break;
        }
        if (found == null) found = BlockPos.containing(mob.getX(), mob.getY() + 8.0, mob.getZ());
        mob.getNavigation().moveTo(found.getX(), found.getY() + 1, found.getZ(), 1.0);
    }

    @Override
    public void tick() {
        findAirPosition();
        mob.moveRelative(0.02F, new Vec3(mob.xxa, mob.yya, mob.zza));
        mob.move(MoverType.SELF, mob.getDeltaMovement());
    }

    private static boolean givesAir(LevelReader level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return (level.getFluidState(pos).isEmpty() || state.is(Blocks.BUBBLE_COLUMN)) && state.isPathfindable(PathComputationType.LAND);
    }
}
