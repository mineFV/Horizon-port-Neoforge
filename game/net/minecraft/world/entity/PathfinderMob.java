package net.minecraft.world.entity;

/** The stand-in for the game's PathfinderMob: one that finds its way. */
public abstract class PathfinderMob extends Mob {
    protected PathfinderMob(net.minecraft.world.entity.EntityType<? extends PathfinderMob> entityType, net.minecraft.world.level.Level level) {
        super(entityType, level);
    }

    /** Not the game's: one of Horizon's world's (HorizonEntities). */
    protected PathfinderMob(net.minecraft.world.entity.HorizonFacts facts) {
        super(facts);
    }
}
