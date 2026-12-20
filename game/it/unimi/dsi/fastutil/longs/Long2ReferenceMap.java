package it.unimi.dsi.fastutil.longs;

import java.util.Objects;

/**
 * The stand-in for fastutil's Long2ReferenceMap: a map of longs to values by identity, with a default return value. Its
 * defaults are Long2ObjectMap's (fastutil makes both from one template), computeIfAbsent observed (FastutilProbe); its
 * entries and views aren't modelled.
 */
public interface Long2ReferenceMap<V> extends Long2ReferenceFunction<V>, java.util.Map<Long, V> {
    @Override
    int size();

    @Override
    default void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    void defaultReturnValue(V rv);

    @Override
    V defaultReturnValue();

    @Override
    default V put(Long key, V value) {
        return Long2ReferenceFunction.super.put(key, value);
    }

    @Override
    default V get(Object key) {
        return Long2ReferenceFunction.super.get(key);
    }

    @Override
    default V remove(Object key) {
        return Long2ReferenceFunction.super.remove(key);
    }

    @Override
    boolean containsKey(long key);

    @Override
    default boolean containsKey(Object key) {
        return Long2ReferenceFunction.super.containsKey(key);
    }

    @Override
    default V getOrDefault(long key, V defaultValue) {
        V v;
        return (v = get(key)) != defaultReturnValue() || containsKey(key) ? v : defaultValue;
    }

    @Override
    default V getOrDefault(Object key, V defaultValue) {
        return Long2ReferenceFunction.super.getOrDefault(key, defaultValue);
    }

    default V computeIfAbsent(long key, java.util.function.LongFunction<? extends V> mapping) {
        Objects.requireNonNull(mapping);
        V v = get(key), drv = defaultReturnValue();
        if (v != drv || containsKey(key)) return v;
        V newValue = mapping.apply(key);
        put(key, newValue);
        return newValue;
    }

    default V computeIfAbsent(long key, Long2ReferenceFunction<? extends V> mapping) {
        Objects.requireNonNull(mapping);
        V v = get(key), drv = defaultReturnValue();
        if (v != drv || containsKey(key)) return v;
        if (!mapping.containsKey(key)) return drv;
        V newValue = mapping.get(key);
        put(key, newValue);
        return newValue;
    }
}
