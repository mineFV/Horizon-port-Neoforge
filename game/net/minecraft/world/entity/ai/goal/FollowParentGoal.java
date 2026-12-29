package net.minecraft.world.entity.ai.goal;

import net.minecraft.world.entity.animal.Animal;

/** The stand-in for the game's FollowParentGoal: a young one goes after a grown one of its kind, after Horizon's mobs/goals.rs (MIT; compared: probe/MindProbe). */
public class FollowParentGoal extends Goal {
    public static final int HORIZONTAL_SCAN_RANGE = 8;
    public static final int VERTICAL_SCAN_RANGE = 4;
    public static final int DONT_FOLLOW_IF_CLOSER_THAN = 3;
    private final Animal animal;
    private Animal parent;
    private final double speedModifier;
    private int timeToRecalcPath;

    public FollowParentGoal(Animal animal, double speedModifier) {
        this.animal = animal;
        this.speedModifier = speedModifier;
    }

    @Override
    public boolean canUse() {
        if (animal.getAge() >= 0) return false;
        Animal nearest = null;
        double least = Double.MAX_VALUE;
        for (Animal other : animal.level().getEntitiesOfClass(animal.getClass(), animal.getBoundingBox().inflate(HORIZONTAL_SCAN_RANGE, VERTICAL_SCAN_RANGE, HORIZONTAL_SCAN_RANGE))) {
            if (other.getAge() < 0) continue;
            double far = animal.distanceToSqr(other);
            if (far > least) continue;
            least = far;
            nearest = other;
        }
        if (nearest == null || least < DONT_FOLLOW_IF_CLOSER_THAN * DONT_FOLLOW_IF_CLOSER_THAN) return false;
        parent = nearest;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        if (animal.getAge() >= 0 || !parent.isAlive()) return false;
        double far = animal.distanceToSqr(parent);
        return far >= 9.0 && far <= 256.0;
    }

    @Override
    public void start() {
        timeToRecalcPath = 0;
    }

    @Override
    public void stop() {
        parent = null;
    }

    @Override
    public void tick() {
        if (--timeToRecalcPath > 0) return;
        timeToRecalcPath = adjustedTickDelay(10);
        animal.getNavigation().moveTo(parent, speedModifier);
    }
}
