package net.minecraft.world.level.entity;

/** The stand-in for the game's EntityTypeTest: what tells an entity of a type: of a class, or of an EntityType. */
public interface EntityTypeTest<B, T extends B> {
    /** Observed: any of that class. */
    static <B, T extends B> EntityTypeTest<B, T> forClass(Class<T> clazz) {
        return new HorizonClassTest<>(clazz);
    }

    T tryCast(B value);

    Class<? extends B> getBaseClass();
}
