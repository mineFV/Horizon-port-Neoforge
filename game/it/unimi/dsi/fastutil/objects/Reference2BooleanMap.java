package it.unimi.dsi.fastutil.objects;

import java.util.Map;
import java.util.Objects;

/**
 * The stand-in for fastutil's Reference2BooleanMap: Object2BooleanMap's (see there) with its keys told apart by identity.
 * Observed against fastutil (FastutilMoreProbe).
 */
public interface Reference2BooleanMap<K> extends Reference2BooleanFunction<K>, Map<K, Boolean> {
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

    ObjectSet<Entry<K>> reference2BooleanEntrySet();

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    default ObjectSet<Map.Entry<K, Boolean>> entrySet() {
        return (ObjectSet) reference2BooleanEntrySet();
    }

    // Both fastutil's Function and Map give these: the map's own, as fastutil's Reference2BooleanMap redeclares them.
    @Override
    default Boolean put(K key, Boolean value) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Reference2BooleanMap.put");
    }

    @Override
    default Boolean get(Object key) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Reference2BooleanMap.get");
    }

    @Override
    default Boolean remove(Object key) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Reference2BooleanMap.remove");
    }

    @Override
    default Boolean getOrDefault(Object key, Boolean defaultValue) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Reference2BooleanMap.getOrDefault");
    }

    @Override
    ReferenceSet<K> keySet();

    @Override
    boolean containsKey(Object key);

    boolean containsValue(boolean value);

    @Override
    default boolean containsValue(Object value) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Reference2BooleanMap.containsValue(Object)");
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

    /** The stand-in for Reference2BooleanMap.Entry: a key and a boolean. */
    interface Entry<K> extends Map.Entry<K, Boolean> {
        boolean getBooleanValue();

        boolean setValue(boolean value);

        @Override
        default Boolean getValue() {
            throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Reference2BooleanMap$Entry.getValue");
        }

        @Override
        default Boolean setValue(Boolean value) {
            throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Reference2BooleanMap$Entry.setValue");
        }
    }

    /** The stand-in for Reference2BooleanMap.FastEntrySet: entries gone through with one entry object. */
    interface FastEntrySet<K> extends ObjectSet<Entry<K>> {
        ObjectIterator<Entry<K>> fastIterator();

        default void fastForEach(java.util.function.Consumer<? super Entry<K>> consumer) {
            forEach(consumer);
        }
    }
}
