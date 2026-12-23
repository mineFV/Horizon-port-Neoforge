package net.minecraft.world.entity.animal;

/** The stand-in for the game's Animal: the type alone. */
public abstract class Animal extends net.minecraft.world.entity.AgeableMob {
    protected Animal(net.minecraft.world.entity.EntityType<? extends Animal> entityType, net.minecraft.world.level.Level level) {
        super(entityType, level);
    }

    /** Not the game's: one of Horizon's world's (HorizonEntities). */
    protected Animal(net.minecraft.world.entity.HorizonFacts facts) {
        super(facts);
    }
}
