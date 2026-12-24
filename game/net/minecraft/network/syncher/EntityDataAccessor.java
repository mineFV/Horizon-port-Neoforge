package net.minecraft.network.syncher;

/** The stand-in for the game's EntityDataAccessor: which of its data an entity is asked for, by its number (observed: probe/OwnEntityProbe). */
public record EntityDataAccessor<T>(int id, EntityDataSerializer<T> serializer) {
    /** By the number alone. */
    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof EntityDataAccessor<?> a && a.id == id;
    }

    @Override
    public int hashCode() {
        return id;
    }

    @Override
    public String toString() {
        return "<entity data: " + id + ">";
    }
}
