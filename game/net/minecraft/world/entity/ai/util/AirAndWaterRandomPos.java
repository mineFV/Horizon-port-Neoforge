package net.minecraft.world.entity.ai.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's AirAndWaterRandomPos, after Horizon's mobs/goals.rs (MIT; compared: probe/MindProbe). */
public class AirAndWaterRandomPos {
    public AirAndWaterRandomPos() {}

    public static Vec3 getPos(PathfinderMob mob, int maxDistance, int yRange, int y, double x, double z, double amplifier) {
        boolean near = GoalUtils.mobRestricted(mob, maxDistance);
        return RandomPos.generateRandomPos(mob, () -> generateRandomPos(mob, maxDistance, yRange, y, x, z, amplifier, near));
    }

    public static BlockPos generateRandomPos(PathfinderMob mob, int maxDistance, int yRange, int y, double x, double z, double amplifier, boolean shortCircuit) {
        BlockPos to = RandomPos.generateRandomDirectionWithinRadians(mob.getRandom(), maxDistance, yRange, y, x, z, amplifier);
        if (to == null) return null;
        BlockPos pos = RandomPos.generateRandomPosTowardDirection(mob, maxDistance, mob.getRandom(), to);
        if (GoalUtils.isOutsideLimits(pos, mob) || GoalUtils.isRestricted(shortCircuit, mob, pos)) return null;
        pos = RandomPos.moveUpOutOfSolid(pos, mob.level().getMaxBuildHeight(), at -> GoalUtils.isSolid(mob, at));
        return GoalUtils.hasMalus(mob, pos) ? null : pos;
    }
}
