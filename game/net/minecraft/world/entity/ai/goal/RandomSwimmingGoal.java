package net.minecraft.world.entity.ai.goal;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's RandomSwimmingGoal: a swim somewhere in the water, after Horizon's mobs/goals.rs (MIT; compared: probe/MindProbe). */
public class RandomSwimmingGoal extends RandomStrollGoal {
    public RandomSwimmingGoal(PathfinderMob mob, double speedModifier, int interval) {
        super(mob, speedModifier, interval);
    }

    @Override
    protected Vec3 getPosition() {
        return BehaviorUtils.getRandomSwimmablePos(mob, 10, 7);
    }
}
