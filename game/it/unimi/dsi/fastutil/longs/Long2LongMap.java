package it.unimi.dsi.fastutil.longs;

/**
 * The stand-in for fastutil's Long2LongMap: a map of longs to longs, its boxed methods as Long2LongFunction's, getOrDefault
 * as fastutil's. Not here: its entries (long2LongEntrySet), keys and values as fastutil's types, and its computes, merges
 * and replaces.
 */
public interface Long2LongMap extends Long2LongFunction, java.util.Map<Long, Long> {
    @Override
    int size();

    @Override
    default void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    void defaultReturnValue(long rv);

    @Override
    long defaultReturnValue();

    @Override
    default Long put(Long key, Long value) {
        return Long2LongFunction.super.put(key, value);
    }

    @Override
    default Long get(Object key) {
        return Long2LongFunction.super.get(key);
    }

    @Override
    default Long remove(Object key) {
        return Long2LongFunction.super.remove(key);
    }

    @Override
    boolean containsKey(long key);

    @Override
    default boolean containsKey(Object key) {
        return Long2LongFunction.super.containsKey(key);
    }

    @Override
    default long getOrDefault(long key, long defaultValue) {
        long v;
        return (v = get(key)) != defaultReturnValue() || containsKey(key) ? v : defaultValue;
    }

    @Override
    default Long getOrDefault(Object key, Long defaultValue) {
        return Long2LongFunction.super.getOrDefault(key, defaultValue);
    }
}
