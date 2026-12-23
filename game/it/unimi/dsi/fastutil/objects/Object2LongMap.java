package it.unimi.dsi.fastutil.objects;

import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.ToLongFunction;

/**
 * The stand-in for fastutil's Object2LongMap: a map to longs with a default return value, its entries (one entry object
 * reused by a fast iterator) and views, and what fastutil's defaults compute from getLong, containsKey and put (read in
 * its bytecode; fastutil is Apache 2.0; observed, Object2LongProbe). Its boxed methods are Java's Map defaults, as
 * fastutil's call them.
 */
public interface Object2LongMap<K> extends Object2LongFunction<K>, Map<K, Long> {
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

    ObjectSet<Entry<K>> object2LongEntrySet();

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    default ObjectSet<Map.Entry<K, Long>> entrySet() {
        return (ObjectSet) object2LongEntrySet();
    }

    @Deprecated
    @Override
    default Long put(K key, Long value) {
        return Object2LongFunction.super.put(key, value);
    }

    @Deprecated
    @Override
    default Long get(Object key) {
        return Object2LongFunction.super.get(key);
    }

    @Deprecated
    @Override
    default Long remove(Object key) {
        return Object2LongFunction.super.remove(key);
    }

    @Override
    ObjectSet<K> keySet();

    @Override
    it.unimi.dsi.fastutil.longs.LongCollection values();

    @Override
    boolean containsKey(Object key);

    boolean containsValue(long value);

    @Deprecated
    @Override
    default boolean containsValue(Object value) {
        return value == null ? false : containsValue(((Long) value).longValue());
    }

    @Override
    default void forEach(java.util.function.BiConsumer<? super K, ? super Long> consumer) {
        ObjectSet<Entry<K>> entrySet = object2LongEntrySet();
        Consumer<Entry<K>> wrappingConsumer = entry -> consumer.accept(entry.getKey(), Long.valueOf(entry.getLongValue()));
        if (entrySet instanceof FastEntrySet<K> fast) fast.fastForEach(wrappingConsumer);
        else entrySet.forEach(wrappingConsumer);
    }

    @Override
    default long getOrDefault(Object key, long defaultValue) {
        long v;
        return (v = getLong(key)) != defaultReturnValue() || containsKey(key) ? v : defaultValue;
    }

    @Deprecated
    @Override
    default Long getOrDefault(Object key, Long defaultValue) {
        return Map.super.getOrDefault(key, defaultValue);
    }

    default long putIfAbsent(K key, long value) {
        long v = getLong(key), drv = defaultReturnValue();
        if (v != drv || containsKey(key)) return v;
        put(key, value);
        return drv;
    }

    default boolean remove(Object key, long value) {
        long curValue = getLong(key);
        if (curValue != value || curValue == defaultReturnValue() && !containsKey(key)) return false;
        removeLong(key);
        return true;
    }

    default boolean replace(K key, long oldValue, long newValue) {
        long curValue = getLong(key);
        if (curValue != oldValue || curValue == defaultReturnValue() && !containsKey(key)) return false;
        put(key, newValue);
        return true;
    }

    default long replace(K key, long value) {
        return containsKey(key) ? put(key, value) : defaultReturnValue();
    }

    default long computeIfAbsent(K key, ToLongFunction<? super K> mappingFunction) {
        Objects.requireNonNull(mappingFunction);
        long v;
        if ((v = getLong(key)) != defaultReturnValue() || containsKey(key)) return v;
        long newValue = mappingFunction.applyAsLong(key);
        put(key, newValue);
        return newValue;
    }

    @Deprecated
    default long computeLongIfAbsent(K key, ToLongFunction<? super K> mappingFunction) {
        return computeIfAbsent(key, mappingFunction);
    }

    default long computeIfAbsent(K key, Object2LongFunction<? super K> mappingFunction) {
        Objects.requireNonNull(mappingFunction);
        long v = getLong(key), drv = defaultReturnValue();
        if (v != drv || containsKey(key)) return v;
        if (!mappingFunction.containsKey(key)) return drv;
        long newValue = mappingFunction.getLong(key);
        put(key, newValue);
        return newValue;
    }

    @Deprecated
    default long computeLongIfAbsentPartial(K key, Object2LongFunction<? super K> mappingFunction) {
        return computeIfAbsent(key, mappingFunction);
    }

    default long computeLongIfPresent(K key, BiFunction<? super K, ? super Long, ? extends Long> remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        long oldValue = getLong(key), drv = defaultReturnValue();
        if (oldValue == drv && !containsKey(key)) return drv;
        Long newValue = remappingFunction.apply(key, Long.valueOf(oldValue));
        if (newValue == null) {
            removeLong(key);
            return drv;
        }
        long newVal = newValue.longValue();
        put(key, newVal);
        return newVal;
    }

    default long computeLong(K key, BiFunction<? super K, ? super Long, ? extends Long> remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        long oldValue = getLong(key), drv = defaultReturnValue();
        boolean contained = oldValue != drv || containsKey(key);
        Long newValue = remappingFunction.apply(key, contained ? Long.valueOf(oldValue) : null);
        if (newValue == null) {
            if (contained) removeLong(key);
            return drv;
        }
        long newVal = newValue.longValue();
        put(key, newVal);
        return newVal;
    }

    default long merge(K key, long value, BiFunction<? super Long, ? super Long, ? extends Long> remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        long oldValue = getLong(key), drv = defaultReturnValue(), newValue;
        if (oldValue != drv || containsKey(key)) {
            Long mergedValue = remappingFunction.apply(Long.valueOf(oldValue), Long.valueOf(value));
            if (mergedValue == null) {
                removeLong(key);
                return drv;
            }
            newValue = mergedValue.longValue();
        } else {
            newValue = value;
        }
        put(key, newValue);
        return newValue;
    }

    default long mergeLong(K key, long value, java.util.function.LongBinaryOperator remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        long oldValue = getLong(key), drv = defaultReturnValue();
        long newValue = oldValue != drv || containsKey(key) ? remappingFunction.applyAsLong(oldValue, value) : value;
        put(key, newValue);
        return newValue;
    }

    default long mergeLong(K key, long value, it.unimi.dsi.fastutil.longs.LongBinaryOperator remappingFunction) {
        return mergeLong(key, value, (java.util.function.LongBinaryOperator) remappingFunction);
    }

    @Deprecated
    default long mergeLong(K key, long value, BiFunction<? super Long, ? super Long, ? extends Long> remappingFunction) {
        return merge(key, value, remappingFunction);
    }

    @Deprecated
    @Override
    default Long putIfAbsent(K key, Long value) {
        return Map.super.putIfAbsent(key, value);
    }

    @Deprecated
    @Override
    default boolean remove(Object key, Object value) {
        return Map.super.remove(key, value);
    }

    @Deprecated
    @Override
    default boolean replace(K key, Long oldValue, Long newValue) {
        return Map.super.replace(key, oldValue, newValue);
    }

    @Deprecated
    @Override
    default Long replace(K key, Long value) {
        return Map.super.replace(key, value);
    }

    @Deprecated
    @Override
    default Long merge(K key, Long value, BiFunction<? super Long, ? super Long, ? extends Long> remappingFunction) {
        return Map.super.merge(key, value, remappingFunction);
    }

    /** The stand-in for Object2LongMap.Entry: a key and a long, boxed as fastutil's defaults box it. */
    interface Entry<K> extends Map.Entry<K, Long> {
        long getLongValue();

        long setValue(long value);

        @Deprecated
        @Override
        default Long getValue() {
            return Long.valueOf(getLongValue());
        }

        @Deprecated
        @Override
        default Long setValue(Long value) {
            return Long.valueOf(setValue(value.longValue()));
        }
    }

    /** The stand-in for Object2LongMap.FastEntrySet: entries gone through with one entry object. */
    interface FastEntrySet<K> extends ObjectSet<Entry<K>> {
        ObjectIterator<Entry<K>> fastIterator();

        default void fastForEach(Consumer<? super Entry<K>> consumer) {
            forEach(consumer);
        }
    }
}
