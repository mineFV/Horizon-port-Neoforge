package net.minecraft.world.entity.animal;

/** The stand-in for the game's Cow: the type alone. */
public class Cow extends Animal {
    public Cow(net.minecraft.world.entity.EntityType<? extends Cow> entityType, net.minecraft.world.level.Level level) {
        super(entityType, level);
    }

    /** Not the game's: one of Horizon's world's (HorizonEntities). */
    public Cow(net.minecraft.world.entity.HorizonFacts facts) {
        super(facts);
    }
}
