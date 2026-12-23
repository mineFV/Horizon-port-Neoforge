package net.minecraft.world.level.entity;

/** Not the game's: EntityTypeTest.forClass's. */
record HorizonClassTest<B, T extends B>(Class<T> clazz) implements EntityTypeTest<B, T> {
    @Override
    @SuppressWarnings("unchecked")
    public T tryCast(B value) {
        return clazz.isInstance(value) ? (T) value : null;
    }

    @Override
    public Class<? extends B> getBaseClass() {
        return clazz;
    }
}
