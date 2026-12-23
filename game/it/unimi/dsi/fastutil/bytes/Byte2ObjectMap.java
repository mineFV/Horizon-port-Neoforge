package it.unimi.dsi.fastutil.bytes;

import it.unimi.dsi.fastutil.objects.ObjectCollection;
import it.unimi.dsi.fastutil.objects.ObjectSet;

/** The stand-in for fastutil's Byte2ObjectMap: a map of bytes with a default return value, its entries and views. */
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
    default V getOrDefault(Object key, V defaultValue) {
        return Byte2ObjectFunction.super.getOrDefault(key, defaultValue);
    }

    @Override
    default V getOrDefault(byte key, V defaultValue) {
        V v;
        return (v = get(key)) != defaultReturnValue() || containsKey(key) ? v : defaultValue;
    }

    /** The function's own answer isn't kept where it is its default one and the function says it hasn't the key (fastutil 8.5.12). */
    default V computeIfAbsent(byte key, Byte2ObjectFunction<? extends V> mappingFunction) {
        java.util.Objects.requireNonNull(mappingFunction);
        V v = get(key), none = defaultReturnValue();
        if (v != none || containsKey(key)) return v;
        if (!mappingFunction.containsKey(key)) return none;
        V made = mappingFunction.get(key);
        put(key, made);
        return made;
    }

    default V computeIfAbsent(byte key, java.util.function.IntFunction<? extends V> mappingFunction) {
        java.util.Objects.requireNonNull(mappingFunction);
        V v = get(key);
        if (v != defaultReturnValue() || containsKey(key)) return v;
        V made = mappingFunction.apply(key);
        put(key, made);
        return made;
    }

    /** The stand-in for Byte2ObjectMap.FastEntrySet: entries, whose fast iterator here gives new ones as the other does. */
    interface FastEntrySet<V> extends ObjectSet<Entry<V>> {
        it.unimi.dsi.fastutil.objects.ObjectIterator<Entry<V>> fastIterator();
    }

    /** The stand-in for Byte2ObjectMap.Entry: an entry of a byte key. */
    interface Entry<V> extends java.util.Map.Entry<Byte, V> {
        byte getByteKey();

        @Override
        default Byte getKey() {
            return getByteKey();
        }
    }
}
