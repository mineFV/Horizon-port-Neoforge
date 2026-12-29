package net.minecraft.world.entity.ai.goal;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.AirAndWaterRandomPos;
import net.minecraft.world.entity.ai.util.HoverRandomPos;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's WaterAvoidingRandomFlyingGoal: a flight before it, near the ground if it can, after Horizon's mobs/goals.rs (MIT; compared: probe/MindProbe). */
public class WaterAvoidingRandomFlyingGoal extends WaterAvoidingRandomStrollGoal {
    public WaterAvoidingRandomFlyingGoal(PathfinderMob mob, double speedModifier) {
        super(mob, speedModifier);
    }

    @Override
    protected Vec3 getPosition() {
        Vec3 way = mob.getViewVector(0.0F), over = HoverRandomPos.getPos(mob, 8, 7, way.x, way.z, (float) (Math.PI / 2), 3, 1);
        return over != null ? over : AirAndWaterRandomPos.getPos(mob, 8, 4, -2, way.x, way.z, (float) (Math.PI / 2));
    }
}
