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
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2BooleanMap.put");
    }

    @Override
    default Boolean get(Object key) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2BooleanMap.get");
    }

    @Override
    default Boolean remove(Object key) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2BooleanMap.remove");
    }

    @Override
    default Boolean getOrDefault(Object key, Boolean defaultValue) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2BooleanMap.getOrDefault");
    }

    @Override
    ObjectSet<K> keySet();

    @Override
    boolean containsKey(Object key);

    boolean containsValue(boolean value);

    @Override
    default boolean containsValue(Object value) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2BooleanMap.containsValue(Object)");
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
            throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2BooleanMap$Entry.getValue");
        }

        @Override
        default Boolean setValue(Boolean value) {
            throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2BooleanMap$Entry.setValue");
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
