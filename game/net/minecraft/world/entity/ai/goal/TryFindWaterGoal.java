package net.minecraft.world.entity.ai.goal;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.PathfinderMob;

/** The stand-in for the game's TryFindWaterGoal: one on land goes to water that is near (compared: probe/MindProbe). */
public class TryFindWaterGoal extends Goal {
    private final PathfinderMob mob;

    public TryFindWaterGoal(PathfinderMob mob) {
        this.mob = mob;
    }

    @Override
    public boolean canUse() {
        return mob.onGround() && !mob.level().getFluidState(mob.blockPosition()).is(FluidTags.WATER);
    }

    @Override
    public void start() {
        BlockPos found = null;
        for (BlockPos pos : BlockPos.betweenClosed(net.minecraft.util.Mth.floor(mob.getX() - 2.0), net.minecraft.util.Mth.floor(mob.getY() - 2.0), net.minecraft.util.Mth.floor(mob.getZ() - 2.0),
                net.minecraft.util.Mth.floor(mob.getX() + 2.0), mob.getBlockY(), net.minecraft.util.Mth.floor(mob.getZ() + 2.0))) {
            if (!mob.level().getFluidState(pos).is(FluidTags.WATER)) continue;
            found = pos;
            break;
        }
        if (found != null) mob.getMoveControl().setWantedPosition(found.getX(), found.getY(), found.getZ(), 1.0);
    }
}
