package net.minecraft.world.entity.animal.goat;

/** The stand-in for the game's Goat: the type alone. */
public class Goat extends net.minecraft.world.entity.animal.Animal {
    public Goat(net.minecraft.world.entity.EntityType<? extends Goat> entityType, net.minecraft.world.level.Level level) {
        super(entityType, level);
    }

    /** Not the game's: one of Horizon's world's (HorizonEntities). */
    public Goat(net.minecraft.world.entity.HorizonFacts facts) {
        super(facts);
    }

    @Override
    public void setYHeadRot(float yHeadRot) {
        super.setYHeadRot(yHeadRot);
    }
}
