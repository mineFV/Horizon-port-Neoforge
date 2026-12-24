package it.unimi.dsi.fastutil.objects;

import java.util.Map;
import java.util.Objects;

/**
 * The stand-in for fastutil's Object2BooleanMap: a map to booleans with a default return value, its entries (one entry
 * object reused by a fast iterator) and keys, as Object2ObjectMap is one to objects. Its boxed methods, which fastutil
 * deprecates, and its values as a collection of booleans aren't modelled.
 */
public interface Object2BooleanMap<K> extends Object2BooleanFunction<K>, Map<K, Boolean> {
    @Override
    int size();

    @Override
    default void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    void defaultReturnValue(boolean rv);

    @Override
    boolean defaultReturnValue();

    ObjectSet<Entry<K>> object2BooleanEntrySet();

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    default ObjectSet<Map.Entry<K, Boolean>> entrySet() {
        return (ObjectSet) object2BooleanEntrySet();
    }

    // Both fastutil's Function and Map give these: the map's own, as fastutil's Object2BooleanMap redeclares them.
    @Override
    default Boolean put(K key, Boolean value) {
        boolean had = containsKey(key), before = put(key, value.booleanValue());
        return had ? Boolean.valueOf(before) : null;
    }

    @Override
    default Boolean get(Object key) {
        boolean v = getBoolean(key);
        return v != defaultReturnValue() || containsKey(key) ? Boolean.valueOf(v) : null;
    }

    @Override
    default Boolean remove(Object key) {
        return containsKey(key) ? Boolean.valueOf(removeBoolean(key)) : null;
    }

    @Override
    default Boolean getOrDefault(Object key, Boolean defaultValue) {
        boolean v = getBoolean(key);
        return v != defaultReturnValue() || containsKey(key) ? Boolean.valueOf(v) : defaultValue;
    }

    @Override
    ObjectSet<K> keySet();

    @Override
    boolean containsKey(Object key);

    boolean containsValue(boolean value);

    @Override
    default boolean containsValue(Object value) {
        return value != null && containsValue(((Boolean) value).booleanValue());
    }

    @Override
    default boolean getOrDefault(Object key, boolean defaultValue) {
        boolean v;
        return (v = getBoolean(key)) != defaultReturnValue() || containsKey(key) ? v : defaultValue;
    }

    default boolean computeIfAbsent(K key, java.util.function.Predicate<? super K> mapping) {
        Objects.requireNonNull(mapping);
        boolean v = getBoolean(key);
        if (v != defaultReturnValue() || containsKey(key)) return v;
        boolean newValue = mapping.test(key);
        put(key, newValue);
        return newValue;
    }

    /** The stand-in for Object2BooleanMap.Entry: a key and a boolean. */
    interface Entry<K> extends Map.Entry<K, Boolean> {
        boolean getBooleanValue();

        boolean setValue(boolean value);

        @Override
        default Boolean getValue() {
            return Boolean.valueOf(getBooleanValue());
        }

        @Override
        default Boolean setValue(Boolean value) {
            return Boolean.valueOf(setValue(value.booleanValue()));
        }
    }

    /** The stand-in for Object2BooleanMap.FastEntrySet: entries gone through with one entry object. */
    interface FastEntrySet<K> extends ObjectSet<Entry<K>> {
        ObjectIterator<Entry<K>> fastIterator();

        default void fastForEach(java.util.function.Consumer<? super Entry<K>> consumer) {
            forEach(consumer);
        }
    }
}
