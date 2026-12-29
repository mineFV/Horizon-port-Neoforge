package net.minecraft.world.entity.ai.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's DefaultRandomPos, after Horizon's mobs/goals.rs (MIT; compared: probe/MindProbe). */
public class DefaultRandomPos {
    public DefaultRandomPos() {}

    public static Vec3 getPos(PathfinderMob mob, int radius, int verticalDistance) {
        boolean near = GoalUtils.mobRestricted(mob, radius);
        return RandomPos.generateRandomPos(mob, () -> checked(mob, radius, near, RandomPos.generateRandomDirection(mob.getRandom(), radius, verticalDistance)));
    }

    public static Vec3 getPosTowards(PathfinderMob mob, int radius, int yRange, Vec3 vectorPosition, double amplifier) {
        return within(mob, radius, yRange, vectorPosition.subtract(mob.getX(), mob.getY(), mob.getZ()), amplifier);
    }

    public static Vec3 getPosAway(PathfinderMob mob, int radius, int yRange, Vec3 vectorPosition) {
        return within(mob, radius, yRange, mob.position().subtract(vectorPosition), (float) (Math.PI / 2));
    }

    private static Vec3 within(PathfinderMob mob, int radius, int yRange, Vec3 way, double angle) {
        boolean near = GoalUtils.mobRestricted(mob, radius);
        return RandomPos.generateRandomPos(mob, () -> {
            BlockPos to = RandomPos.generateRandomDirectionWithinRadians(mob.getRandom(), radius, yRange, 0, way.x, way.z, angle);
            return to == null ? null : checked(mob, radius, near, to);
        });
    }

    private static BlockPos checked(PathfinderMob mob, int radius, boolean near, BlockPos to) {
        BlockPos pos = RandomPos.generateRandomPosTowardDirection(mob, radius, mob.getRandom(), to);
        return GoalUtils.isOutsideLimits(pos, mob) || GoalUtils.isRestricted(near, mob, pos) || GoalUtils.isNotStable(mob.getNavigation(), pos) || GoalUtils.hasMalus(mob, pos) ? null : pos;
    }
}
