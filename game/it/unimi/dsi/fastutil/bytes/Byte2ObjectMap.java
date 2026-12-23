package it.unimi.dsi.fastutil.bytes;

import it.unimi.dsi.fastutil.objects.ObjectCollection;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import java.util.Objects;

/** The stand-in for fastutil's Byte2ObjectMap: a map of longs with a default return value, its entries and views. */
public interface Byte2ObjectMap<V> extends Byte2ObjectFunction<V>, java.util.Map<Byte, V> {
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

    ObjectSet<Entry<V>> byte2ObjectEntrySet();

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    default ObjectSet<java.util.Map.Entry<Byte, V>> entrySet() {
        return (ObjectSet) byte2ObjectEntrySet();
    }

    @Override
    default V put(Byte key, V value) {
        return Byte2ObjectFunction.super.put(key, value);
    }

    @Override
    default V get(Object key) {
        return Byte2ObjectFunction.super.get(key);
    }

    @Override
    default V remove(Object key) {
        return Byte2ObjectFunction.super.remove(key);
    }

    @Override
    ByteSet keySet();

    @Override
    ObjectCollection<V> values();

    @Override
    boolean containsKey(byte key);

    @Override
    default boolean containsKey(Object key) {
        return Byte2ObjectFunction.super.containsKey(key);
    }

    @Override
    default void forEach(java.util.function.BiConsumer<? super Byte, ? super V> consumer) {
        for (Entry<V> e : byte2ObjectEntrySet()) consumer.accept(e.getByteKey(), e.getValue());
    }

    @Override
    default V getOrDefault(byte key, V defaultValue) {
        V v;
        return (v = get(key)) != defaultReturnValue() || containsKey(key) ? v : defaultValue;
    }

    @Override
    default V getOrDefault(Object key, V defaultValue) {
        return Byte2ObjectFunction.super.getOrDefault(key, defaultValue);
    }

    default V putIfAbsent(byte key, V value) {
        V v = get(key), drv = defaultReturnValue();
        if (v != drv || containsKey(key)) return v;
        put(key, value);
        return drv;
    }

    default boolean remove(byte key, Object value) {
        V curValue = get(key);
        if (!Objects.equals(curValue, value) || curValue == defaultReturnValue() && !containsKey(key)) return false;
        remove(key);
        return true;
    }

    default boolean replace(byte key, V oldValue, V newValue) {
        V curValue = get(key);
        if (!Objects.equals(curValue, oldValue) || curValue == defaultReturnValue() && !containsKey(key)) return false;
        put(key, newValue);
        return true;
    }

    default V replace(byte key, V value) {
        return containsKey(key) ? put(key, value) : defaultReturnValue();
    }

    default V computeIfAbsent(byte key, java.util.function.IntFunction<? extends V> mapping) {
        Objects.requireNonNull(mapping);
        V v = get(key), drv = defaultReturnValue();
        if (v != drv || containsKey(key)) return v;
        V newValue = mapping.apply(key);
        put(key, newValue);
        return newValue;
    }

    default V computeIfAbsent(byte key, Byte2ObjectFunction<? extends V> mapping) {
        Objects.requireNonNull(mapping);
        V v = get(key), drv = defaultReturnValue();
        if (v != drv || containsKey(key)) return v;
        if (!mapping.containsKey(key)) return drv;
        V newValue = mapping.get(key);
        put(key, newValue);
        return newValue;
    }

    default V computeIfPresent(byte key, java.util.function.BiFunction<? super Byte, ? super V, ? extends V> remapping) {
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

    default V compute(byte key, java.util.function.BiFunction<? super Byte, ? super V, ? extends V> remapping) {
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

    default V merge(byte key, V value, java.util.function.BiFunction<? super V, ? super V, ? extends V> remapping) {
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

    /** The stand-in for Byte2ObjectMap.Entry: an entry of a byte key. */
    interface Entry<V> extends java.util.Map.Entry<Byte, V> {
        byte getByteKey();

        @Override
        default Byte getKey() {
            return getByteKey();
        }
    }

    /** The stand-in for Byte2ObjectMap.FastEntrySet: entries, and a fast iterator that may give one entry object again. */
    interface FastEntrySet<V> extends ObjectSet<Entry<V>> {
        it.unimi.dsi.fastutil.objects.ObjectIterator<Entry<V>> fastIterator();

        default void fastForEach(java.util.function.Consumer<? super Entry<V>> consumer) {
            forEach(consumer);
        }
    }
}
