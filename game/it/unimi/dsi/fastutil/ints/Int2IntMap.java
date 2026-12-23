package it.unimi.dsi.fastutil.ints;

import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Consumer;

/** The stand-in for fastutil's Int2IntMap: Object2LongMap's (see there) of ints to ints, what its defaults compute from get, containsKey and put. */
public interface Int2IntMap extends Int2IntFunction, Map<Integer, Integer> {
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

    ObjectSet<Entry> int2IntEntrySet();

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    default ObjectSet<Map.Entry<Integer, Integer>> entrySet() {
        return (ObjectSet) int2IntEntrySet();
    }

    @Override
    default Integer put(Integer key, Integer value) {
        return Int2IntFunction.super.put(key, value);
    }

    @Override
    default Integer get(Object key) {
        return Int2IntFunction.super.get(key);
    }

    @Override
    default Integer remove(Object key) {
        return Int2IntFunction.super.remove(key);
    }

    @Override
    IntSet keySet();

    @Override
    IntCollection values();

    @Override
    boolean containsKey(int key);

    @Override
    default boolean containsKey(Object key) {
        return Int2IntFunction.super.containsKey(key);
    }

    boolean containsValue(int value);

    @Override
    default boolean containsValue(Object value) {
        return value == null ? false : containsValue(((Integer) value).intValue());
    }

    @Override
    default int getOrDefault(int key, int defaultValue) {
        int v;
        return (v = get(key)) != defaultReturnValue() || containsKey(key) ? v : defaultValue;
    }

    @Override
    default Integer getOrDefault(Object key, Integer defaultValue) {
        return Map.super.getOrDefault(key, defaultValue);
    }

    default int putIfAbsent(int key, int value) {
        int v = get(key), drv = defaultReturnValue();
        if (v != drv || containsKey(key)) return v;
        put(key, value);
        return drv;
    }

    default int replace(int key, int value) {
        return containsKey(key) ? put(key, value) : defaultReturnValue();
    }

    default int merge(int key, int value, BiFunction<? super Integer, ? super Integer, ? extends Integer> remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        int oldValue = get(key), drv = defaultReturnValue(), newValue;
        if (oldValue != drv || containsKey(key)) {
            Integer merged = remappingFunction.apply(Integer.valueOf(oldValue), Integer.valueOf(value));
            if (merged == null) {
                remove(key);
                return drv;
            }
            newValue = merged.intValue();
        } else {
            newValue = value;
        }
        put(key, newValue);
        return newValue;
    }

    /** The stand-in for fastutil's Int2IntMap.Entry. */
    interface Entry extends Map.Entry<Integer, Integer> {
        int getIntKey();

        @Override
        default Integer getKey() {
            return Integer.valueOf(getIntKey());
        }

        int getIntValue();

        int setValue(int value);

        @Override
        default Integer getValue() {
            return Integer.valueOf(getIntValue());
        }

        @Override
        default Integer setValue(Integer value) {
            return Integer.valueOf(setValue(value.intValue()));
        }
    }

    /** The stand-in for fastutil's Int2IntMap.FastEntrySet: entries with a fast iterator, which may reuse its entry. */
    interface FastEntrySet extends ObjectSet<Entry> {
        ObjectIterator<Entry> fastIterator();

        default void fastForEach(Consumer<? super Entry> consumer) {
            forEach(consumer);
        }
    }
}
