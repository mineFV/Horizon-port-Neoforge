package net.minecraft.world.entity.ai.util;

import java.util.function.ToDoubleFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's LandRandomPos, after Horizon's mobs/goals.rs (MIT; compared: probe/MindProbe). */
public class LandRandomPos {
    public LandRandomPos() {}

    public static Vec3 getPos(PathfinderMob mob, int radius, int verticalRange) {
        return getPos(mob, radius, verticalRange, mob::getWalkTargetValue);
    }

    public static Vec3 getPos(PathfinderMob mob, int radius, int yRange, ToDoubleFunction<BlockPos> toDoubleFunction) {
        boolean near = GoalUtils.mobRestricted(mob, radius);
        return RandomPos.generateRandomPos(() -> {
            BlockPos pos = generateRandomPosTowardDirection(mob, radius, near, RandomPos.generateRandomDirection(mob.getRandom(), radius, yRange));
            return pos == null ? null : movePosUpOutOfSolid(mob, pos);
        }, toDoubleFunction);
    }

    public static Vec3 getPosTowards(PathfinderMob mob, int radius, int yRange, Vec3 vectorPosition) {
        return within(mob, radius, yRange, vectorPosition.subtract(mob.getX(), mob.getY(), mob.getZ()), GoalUtils.mobRestricted(mob, radius));
    }

    public static Vec3 getPosAway(PathfinderMob mob, int radius, int yRange, Vec3 vectorPosition) {
        return within(mob, radius, yRange, mob.position().subtract(vectorPosition), GoalUtils.mobRestricted(mob, radius));
    }

    private static Vec3 within(PathfinderMob mob, int radius, int yRange, Vec3 way, boolean near) {
        return RandomPos.generateRandomPos(mob, () -> {
            BlockPos to = RandomPos.generateRandomDirectionWithinRadians(mob.getRandom(), radius, yRange, 0, way.x, way.z, (float) (Math.PI / 2));
            BlockPos pos = to == null ? null : generateRandomPosTowardDirection(mob, radius, near, to);
            return pos == null ? null : movePosUpOutOfSolid(mob, pos);
        });
    }

    public static BlockPos movePosUpOutOfSolid(PathfinderMob mob, BlockPos pos) {
        pos = RandomPos.moveUpOutOfSolid(pos, mob.level().getMaxBuildHeight(), at -> GoalUtils.isSolid(mob, at));
        return !GoalUtils.isWater(mob, pos) && !GoalUtils.hasMalus(mob, pos) ? pos : null;
    }

    public static BlockPos generateRandomPosTowardDirection(PathfinderMob mob, int radius, boolean shortCircuit, BlockPos pos) {
        BlockPos to = RandomPos.generateRandomPosTowardDirection(mob, radius, mob.getRandom(), pos);
        return !GoalUtils.isOutsideLimits(to, mob) && !GoalUtils.isRestricted(shortCircuit, mob, to) && !GoalUtils.isNotStable(mob.getNavigation(), to) ? to : null;
    }
}
