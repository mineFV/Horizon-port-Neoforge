package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;

/** The stand-in for the game's BreedGoal: one in love goes to another, and has young with it, after Horizon's mobs/goals.rs (MIT; compared: probe/MindProbe). */
public class BreedGoal extends Goal {
    private static final TargetingConditions PARTNER_TARGETING = TargetingConditions.forNonCombat().range(8.0).ignoreLineOfSight();
    protected final Animal animal;
    private final Class<? extends Animal> partnerClass;
    protected final Level level;
    protected Animal partner;
    private int loveTime;
    private final double speedModifier;

    public BreedGoal(Animal animal, double speedModifier) {
        this(animal, speedModifier, animal.getClass());
    }

    public BreedGoal(Animal animal, double speedModifier, Class<? extends Animal> partnerClass) {
        this.animal = animal;
        this.level = animal.level();
        this.partnerClass = partnerClass;
        this.speedModifier = speedModifier;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!animal.isInLove()) return false;
        partner = nearest();
        return partner != null;
    }

    @Override
    public boolean canContinueToUse() {
        return partner.isAlive() && partner.isInLove() && loveTime < 60 && !partner.isPanicking();
    }

    @Override
    public void stop() {
        partner = null;
        loveTime = 0;
    }

    @Override
    public void tick() {
        animal.getLookControl().setLookAt(partner, 10.0F, animal.getMaxHeadXRot());
        animal.getNavigation().moveTo(partner, speedModifier);
        loveTime++;
        if (loveTime >= adjustedTickDelay(60) && animal.distanceToSqr(partner) < 9.0) breed();
    }

    private Animal nearest() {
        Animal found = null;
        double least = Double.MAX_VALUE;
        for (Animal other : level.getNearbyEntities(partnerClass, PARTNER_TARGETING, animal, animal.getBoundingBox().inflate(8.0))) {
            if (!animal.canMate(other) || other.isPanicking()) continue;
            double far = animal.distanceToSqr(other);
            if (far >= least) continue;
            found = other;
            least = far;
        }
        return found;
    }

    protected void breed() {
        animal.spawnChildFromBreeding((ServerLevel) level, partner);
    }
}
