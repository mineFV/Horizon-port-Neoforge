package net.minecraft.world.entity;

/** The stand-in for the game's AgeableMob: one that grows up. */
public abstract class AgeableMob extends PathfinderMob {
    protected AgeableMob(net.minecraft.world.entity.EntityType<? extends AgeableMob> entityType, net.minecraft.world.level.Level level) {
        super(entityType, level);
    }

    /** Not the game's: one of Horizon's world's (HorizonEntities). */
    protected AgeableMob(net.minecraft.world.entity.HorizonFacts facts) {
        super(facts);
    }

    // ---- what the game's own says again of itself: here, as its supertype does (Horizon's own answer, for one of its world's)

    @Override
    public boolean isBaby() {
        return super.isBaby();
    }
}
