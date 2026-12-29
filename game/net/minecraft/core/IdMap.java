package net.minecraft.core;

/** The stand-in for the game's IdMap: values by number. */
public interface IdMap<T> extends Iterable<T> {
    int getId(T value);

    T byId(int id);

    /** Observed: the value, else IllegalArgumentException. */
    default T byIdOrThrow(int id) {
        T value = byId(id);
        if (value == null) throw new IllegalArgumentException("No value with id " + id);
        return value;
    }

    /** Observed: the number, else IllegalArgumentException naming the value and the map. */
    default int getIdOrThrow(T value) {
        int id = getId(value);
        if (id == -1) throw new IllegalArgumentException("Can't find id for '" + value + "' in map " + this);
        return id;
    }

    int size();
}
