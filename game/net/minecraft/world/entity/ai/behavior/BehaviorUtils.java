package net.minecraft.world.entity.ai.behavior;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's BehaviorUtils: what of it needs no brain (after Horizon's mobs/goals.rs; compared: probe/MindProbe). */
public class BehaviorUtils {
    /** Somewhere to swim to: ten tries more for a place in the water. */
    public static Vec3 getRandomSwimmablePos(PathfinderMob mob, int radius, int verticalDistance) {
        Vec3 to = DefaultRandomPos.getPos(mob, radius, verticalDistance);
        for (int i = 0; to != null && !mob.level().getBlockState(BlockPos.containing(to)).isPathfindable(PathComputationType.WATER) && i < 10; i++) to = DefaultRandomPos.getPos(mob, radius, verticalDistance);
        return to;
    }

    public static boolean canSee(LivingEntity target, LivingEntity viewer) {
        return target.hasLineOfSight(viewer);
    }
}
