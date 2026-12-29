package net.minecraft.world.entity.ai.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's AirRandomPos, after Horizon's mobs/goals.rs (MIT; compared: probe/MindProbe). */
public class AirRandomPos {
    public AirRandomPos() {}

    public static Vec3 getPosTowards(PathfinderMob mob, int radius, int yRange, int y, Vec3 vectorPosition, double amplifier) {
        Vec3 way = vectorPosition.subtract(mob.getX(), mob.getY(), mob.getZ());
        boolean near = GoalUtils.mobRestricted(mob, radius);
        return RandomPos.generateRandomPos(mob, () -> {
            BlockPos pos = AirAndWaterRandomPos.generateRandomPos(mob, radius, yRange, y, way.x, way.z, amplifier, near);
            return pos != null && !GoalUtils.isWater(mob, pos) ? pos : null;
        });
    }
}
