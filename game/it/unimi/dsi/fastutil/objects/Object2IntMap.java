package it.unimi.dsi.fastutil.objects;

import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.ToIntFunction;

/**
 * The stand-in for fastutil's Object2IntMap: a map to ints with a default return value, its entries (one entry object
 * reused by a fast iterator) and views, and what fastutil's defaults compute from getInt, containsKey and put (read in
 * its bytecode; fastutil is Apache 2.0; observed, Object2IntProbe). Its boxed methods are Java's Map defaults, as
 * fastutil's call them.
 */
public interface Object2IntMap<K> extends Object2IntFunction<K>, Map<K, Integer> {
    @Override
    int size();

    @Override
    default void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    void defaultReturnValue(int rv);

    @Override
    int defaultReturnValue();

    ObjectSet<Entry<K>> object2IntEntrySet();

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    default ObjectSet<Map.Entry<K, Integer>> entrySet() {
        return (ObjectSet) object2IntEntrySet();
    }

    @Deprecated
    @Override
    default Integer put(K key, Integer value) {
        return Object2IntFunction.super.put(key, value);
    }

    @Deprecated
    @Override
    default Integer get(Object key) {
        return Object2IntFunction.super.get(key);
    }

    @Deprecated
    @Override
    default Integer remove(Object key) {
        return Object2IntFunction.super.remove(key);
    }

    @Override
    ObjectSet<K> keySet();

    @Override
    it.unimi.dsi.fastutil.ints.IntCollection values();

    @Override
    boolean containsKey(Object key);

    boolean containsValue(int value);

    @Deprecated
    @Override
    default boolean containsValue(Object value) {
        return value == null ? false : containsValue(((Integer) value).intValue());
    }

    @Override
    default void forEach(java.util.function.BiConsumer<? super K, ? super Integer> consumer) {
        ObjectSet<Entry<K>> entrySet = object2IntEntrySet();
        Consumer<Entry<K>> wrappingConsumer = entry -> consumer.accept(entry.getKey(), Integer.valueOf(entry.getIntValue()));
        if (entrySet instanceof FastEntrySet<K> fast) fast.fastForEach(wrappingConsumer);
        else entrySet.forEach(wrappingConsumer);
    }

    @Override
    default int getOrDefault(Object key, int defaultValue) {
        int v;
        return (v = getInt(key)) != defaultReturnValue() || containsKey(key) ? v : defaultValue;
    }

    @Deprecated
    @Override
    default Integer getOrDefault(Object key, Integer defaultValue) {
        return Map.super.getOrDefault(key, defaultValue);
    }

    default int putIfAbsent(K key, int value) {
        int v = getInt(key), drv = defaultReturnValue();
        if (v != drv || containsKey(key)) return v;
        put(key, value);
        return drv;
    }

    default boolean remove(Object key, int value) {
        int curValue = getInt(key);
        if (curValue != value || curValue == defaultReturnValue() && !containsKey(key)) return false;
        removeInt(key);
        return true;
    }

    default boolean replace(K key, int oldValue, int newValue) {
        int curValue = getInt(key);
        if (curValue != oldValue || curValue == defaultReturnValue() && !containsKey(key)) return false;
        put(key, newValue);
        return true;
    }

    default int replace(K key, int value) {
        return containsKey(key) ? put(key, value) : defaultReturnValue();
    }

    default int computeIfAbsent(K key, ToIntFunction<? super K> mappingFunction) {
        Objects.requireNonNull(mappingFunction);
        int v;
        if ((v = getInt(key)) != defaultReturnValue() || containsKey(key)) return v;
        int newValue = mappingFunction.applyAsInt(key);
        put(key, newValue);
        return newValue;
    }

    @Deprecated
    default int computeIntIfAbsent(K key, ToIntFunction<? super K> mappingFunction) {
        return computeIfAbsent(key, mappingFunction);
    }

    default int computeIfAbsent(K key, Object2IntFunction<? super K> mappingFunction) {
        Objects.requireNonNull(mappingFunction);
        int v = getInt(key), drv = defaultReturnValue();
        if (v != drv || containsKey(key)) return v;
        if (!mappingFunction.containsKey(key)) return drv;
        int newValue = mappingFunction.getInt(key);
        put(key, newValue);
        return newValue;
    }

    @Deprecated
    default int computeIntIfAbsentPartial(K key, Object2IntFunction<? super K> mappingFunction) {
        return computeIfAbsent(key, mappingFunction);
    }

    default int computeIntIfPresent(K key, BiFunction<? super K, ? super Integer, ? extends Integer> remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        int oldValue = getInt(key), drv = defaultReturnValue();
        if (oldValue == drv && !containsKey(key)) return drv;
        Integer newValue = remappingFunction.apply(key, Integer.valueOf(oldValue));
        if (newValue == null) {
            removeInt(key);
            return drv;
        }
        int newVal = newValue.intValue();
        put(key, newVal);
        return newVal;
    }

    default int computeInt(K key, BiFunction<? super K, ? super Integer, ? extends Integer> remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        int oldValue = getInt(key), drv = defaultReturnValue();
        boolean contained = oldValue != drv || containsKey(key);
        Integer newValue = remappingFunction.apply(key, contained ? Integer.valueOf(oldValue) : null);
        if (newValue == null) {
            if (contained) removeInt(key);
            return drv;
        }
        int newVal = newValue.intValue();
        put(key, newVal);
        return newVal;
    }

    default int merge(K key, int value, BiFunction<? super Integer, ? super Integer, ? extends Integer> remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        int oldValue = getInt(key), drv = defaultReturnValue(), newValue;
        if (oldValue != drv || containsKey(key)) {
            Integer mergedValue = remappingFunction.apply(Integer.valueOf(oldValue), Integer.valueOf(value));
            if (mergedValue == null) {
                removeInt(key);
                return drv;
            }
            newValue = mergedValue.intValue();
        } else {
            newValue = value;
        }
        put(key, newValue);
        return newValue;
    }

    default int mergeInt(K key, int value, java.util.function.IntBinaryOperator remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        int oldValue = getInt(key), drv = defaultReturnValue();
        int newValue = oldValue != drv || containsKey(key) ? remappingFunction.applyAsInt(oldValue, value) : value;
        put(key, newValue);
        return newValue;
    }

    default int mergeInt(K key, int value, it.unimi.dsi.fastutil.ints.IntBinaryOperator remappingFunction) {
        return mergeInt(key, value, (java.util.function.IntBinaryOperator) remappingFunction);
    }

    @Deprecated
    default int mergeInt(K key, int value, BiFunction<? super Integer, ? super Integer, ? extends Integer> remappingFunction) {
        return merge(key, value, remappingFunction);
    }

    @Deprecated
    @Override
    default Integer putIfAbsent(K key, Integer value) {
        return Map.super.putIfAbsent(key, value);
    }

    @Deprecated
    @Override
    default boolean remove(Object key, Object value) {
        return Map.super.remove(key, value);
    }

    @Deprecated
    @Override
    default boolean replace(K key, Integer oldValue, Integer newValue) {
        return Map.super.replace(key, oldValue, newValue);
    }

    @Deprecated
    @Override
    default Integer replace(K key, Integer value) {
        return Map.super.replace(key, value);
    }

    @Deprecated
    @Override
    default Integer merge(K key, Integer value, BiFunction<? super Integer, ? super Integer, ? extends Integer> remappingFunction) {
        return Map.super.merge(key, value, remappingFunction);
    }

    /** The stand-in for Object2IntMap.Entry: a key and an int, boxed as fastutil's defaults box it. */
    interface Entry<K> extends Map.Entry<K, Integer> {
        int getIntValue();

        int setValue(int value);

        @Deprecated
        @Override
        default Integer getValue() {
            return Integer.valueOf(getIntValue());
        }

        @Deprecated
        @Override
        default Integer setValue(Integer value) {
            return Integer.valueOf(setValue(value.intValue()));
        }
    }

    /** The stand-in for Object2IntMap.FastEntrySet: entries gone through with one entry object. */
    interface FastEntrySet<K> extends ObjectSet<Entry<K>> {
        ObjectIterator<Entry<K>> fastIterator();

        default void fastForEach(Consumer<? super Entry<K>> consumer) {
            forEach(consumer);
        }
    }
}
