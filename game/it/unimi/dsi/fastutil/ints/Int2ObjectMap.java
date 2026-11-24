package it.unimi.dsi.fastutil.ints;

import it.unimi.dsi.fastutil.objects.ObjectCollection;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import java.util.Objects;

/** The stand-in for fastutil's Int2ObjectMap: a map of ints with a default return value, its entries and views. */
public interface Int2ObjectMap<V> extends Int2ObjectFunction<V>, java.util.Map<Integer, V> {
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

    ObjectSet<Entry<V>> int2ObjectEntrySet();

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    default ObjectSet<java.util.Map.Entry<Integer, V>> entrySet() {
        return (ObjectSet) int2ObjectEntrySet();
    }

    @Override
    default V put(Integer key, V value) {
        return Int2ObjectFunction.super.put(key, value);
    }

    @Override
    default V get(Object key) {
        return Int2ObjectFunction.super.get(key);
    }

    @Override
    default V remove(Object key) {
        return Int2ObjectFunction.super.remove(key);
    }

    @Override
    IntSet keySet();

    @Override
    ObjectCollection<V> values();

    @Override
    boolean containsKey(int key);

    @Override
    default boolean containsKey(Object key) {
        return Int2ObjectFunction.super.containsKey(key);
    }

    @Override
    default void forEach(java.util.function.BiConsumer<? super Integer, ? super V> consumer) {
        for (Entry<V> e : int2ObjectEntrySet()) consumer.accept(e.getIntKey(), e.getValue());
    }

    @Override
    default V getOrDefault(int key, V defaultValue) {
        V v;
        return (v = get(key)) != defaultReturnValue() || containsKey(key) ? v : defaultValue;
    }

    @Override
    default V getOrDefault(Object key, V defaultValue) {
        return Int2ObjectFunction.super.getOrDefault(key, defaultValue);
    }

    default V putIfAbsent(int key, V value) {
        V v = get(key), drv = defaultReturnValue();
        if (v != drv || containsKey(key)) return v;
        put(key, value);
        return drv;
    }

    default boolean remove(int key, Object value) {
        V curValue = get(key);
        if (!Objects.equals(curValue, value) || curValue == defaultReturnValue() && !containsKey(key)) return false;
        remove(key);
        return true;
    }

    default boolean replace(int key, V oldValue, V newValue) {
        V curValue = get(key);
        if (!Objects.equals(curValue, oldValue) || curValue == defaultReturnValue() && !containsKey(key)) return false;
        put(key, newValue);
        return true;
    }

    default V replace(int key, V value) {
        return containsKey(key) ? put(key, value) : defaultReturnValue();
    }

    default V computeIfAbsent(int key, java.util.function.IntFunction<? extends V> mapping) {
        Objects.requireNonNull(mapping);
        V v = get(key), drv = defaultReturnValue();
        if (v != drv || containsKey(key)) return v;
        V newValue = mapping.apply(key);
        put(key, newValue);
        return newValue;
    }

    default V computeIfAbsent(int key, Int2ObjectFunction<? extends V> mapping) {
        Objects.requireNonNull(mapping);
        V v = get(key), drv = defaultReturnValue();
        if (v != drv || containsKey(key)) return v;
        if (!mapping.containsKey(key)) return drv;
        V newValue = mapping.get(key);
        put(key, newValue);
        return newValue;
    }

    default V computeIfPresent(int key, java.util.function.BiFunction<? super Integer, ? super V, ? extends V> remapping) {
        Objects.requireNonNull(remapping);
        V oldValue = get(key), drv = defaultReturnValue();
        if (oldValue == drv && !containsKey(key)) return drv;
        V newValue = remapping.apply(key, oldValue);
        if (newValue == null) {
            remove(key);
            return drv;
        }
        put(key, newValue);
        return newValue;
    }

    default V compute(int key, java.util.function.BiFunction<? super Integer, ? super V, ? extends V> remapping) {
        Objects.requireNonNull(remapping);
        V oldValue = get(key), drv = defaultReturnValue();
        boolean contained = oldValue != drv || containsKey(key);
        V newValue = remapping.apply(key, contained ? oldValue : null);
        if (newValue == null) {
            if (contained) remove(key);
            return drv;
        }
        put(key, newValue);
        return newValue;
    }

    default V merge(int key, V value, java.util.function.BiFunction<? super V, ? super V, ? extends V> remapping) {
        Objects.requireNonNull(remapping);
        Objects.requireNonNull(value);
        V oldValue = get(key), drv = defaultReturnValue();
        V newValue;
        if (oldValue != drv || containsKey(key)) {
            V merged = remapping.apply(oldValue, value);
            if (merged == null) {
                remove(key);
                return drv;
            }
            newValue = merged;
        } else {
            newValue = value;
        }
        put(key, newValue);
        return newValue;
    }

    /** The stand-in for Int2ObjectMap.Entry: an entry of an int key. */
    interface Entry<V> extends java.util.Map.Entry<Integer, V> {
        int getIntKey();

        @Override
        default Integer getKey() {
            return getIntKey();
        }
    }

    /** The stand-in for Int2ObjectMap.FastEntrySet: entries, and a fast iterator that may give one entry object again. */
    interface FastEntrySet<V> extends ObjectSet<Entry<V>> {
        it.unimi.dsi.fastutil.objects.ObjectIterator<Entry<V>> fastIterator();

        default void fastForEach(java.util.function.Consumer<? super Entry<V>> consumer) {
            forEach(consumer);
        }
    }
}
