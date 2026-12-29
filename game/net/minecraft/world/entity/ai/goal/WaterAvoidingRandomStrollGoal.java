package net.minecraft.world.entity.ai.goal;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's WaterAvoidingRandomStrollGoal: a stroll on land, and out of the water, after Horizon's mobs/goals.rs (MIT; compared: probe/MindProbe). */
public class WaterAvoidingRandomStrollGoal extends RandomStrollGoal {
    public static final float PROBABILITY = 0.001F;
    protected final float probability;

    public WaterAvoidingRandomStrollGoal(PathfinderMob mob, double speedModifier) {
        this(mob, speedModifier, PROBABILITY);
    }

    public WaterAvoidingRandomStrollGoal(PathfinderMob mob, double speedModifier, float probability) {
        super(mob, speedModifier);
        this.probability = probability;
    }

    @Override
    protected Vec3 getPosition() {
        if (mob.isInWaterOrBubble()) {
            Vec3 ashore = LandRandomPos.getPos(mob, 15, 7);
            return ashore == null ? super.getPosition() : ashore;
        }
        return mob.getRandom().nextFloat() >= probability ? LandRandomPos.getPos(mob, 10, 7) : super.getPosition();
    }
}
