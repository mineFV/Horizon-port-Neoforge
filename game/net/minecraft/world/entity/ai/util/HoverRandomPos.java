package net.minecraft.world.entity.ai.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's HoverRandomPos, after Horizon's mobs/goals.rs (MIT; compared: probe/MindProbe). */
public class HoverRandomPos {
    public HoverRandomPos() {}

    public static Vec3 getPos(PathfinderMob mob, int radius, int yRange, double x, double z, float amplifier, int maxSwimUp, int minSwimUp) {
        boolean near = GoalUtils.mobRestricted(mob, radius);
        return RandomPos.generateRandomPos(mob, () -> {
            BlockPos to = RandomPos.generateRandomDirectionWithinRadians(mob.getRandom(), radius, yRange, 0, x, z, amplifier);
            if (to == null) return null;
            BlockPos pos = LandRandomPos.generateRandomPosTowardDirection(mob, radius, near, to);
            if (pos == null) return null;
            pos = RandomPos.moveUpToAboveSolid(pos, mob.getRandom().nextInt(maxSwimUp - minSwimUp + 1) + minSwimUp, mob.level().getMaxBuildHeight(), at -> GoalUtils.isSolid(mob, at));
            return !GoalUtils.isWater(mob, pos) && !GoalUtils.hasMalus(mob, pos) ? pos : null;
        });
    }
}
