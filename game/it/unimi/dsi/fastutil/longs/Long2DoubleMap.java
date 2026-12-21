package it.unimi.dsi.fastutil.longs;

/**
 * The stand-in for fastutil's Long2DoubleMap: a map of longs to doubles, its boxed methods as Long2DoubleFunction's, getOrDefault
 * as fastutil's. Not here: its entries (long2DoubleEntrySet), keys and values as fastutil's types, and its computes, merges
 * and replaces.
 */
public interface Long2DoubleMap extends Long2DoubleFunction, java.util.Map<Long, Double> {
    @Override
    int size();

    @Override
    default void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    void defaultReturnValue(double rv);

    @Override
    double defaultReturnValue();

    @Override
    default Double put(Long key, Double value) {
        return Long2DoubleFunction.super.put(key, value);
    }

    @Override
    default Double get(Object key) {
        return Long2DoubleFunction.super.get(key);
    }

    @Override
    default Double remove(Object key) {
        return Long2DoubleFunction.super.remove(key);
    }

    @Override
    boolean containsKey(long key);

    @Override
    default boolean containsKey(Object key) {
        return Long2DoubleFunction.super.containsKey(key);
    }

    @Override
    default double getOrDefault(long key, double defaultValue) {
        double v;
        return (v = get(key)) != defaultReturnValue() || containsKey(key) ? v : defaultValue;
    }

    @Override
    default Double getOrDefault(Object key, Double defaultValue) {
        return Long2DoubleFunction.super.getOrDefault(key, defaultValue);
    }
}
