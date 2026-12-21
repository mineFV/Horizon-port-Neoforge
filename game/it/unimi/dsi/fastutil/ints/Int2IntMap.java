package it.unimi.dsi.fastutil.ints;

import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectSet;

/**
 * The stand-in for fastutil's Int2IntMap: a map of ints to ints with a default return value, its boxed methods as
 * Int2IntFunction's, getOrDefault and putIfAbsent as fastutil's, its entries (Entry, and FastEntrySet, whose fast
 * iterator may give one entry again and again). Not here: its computes, merges, replaces and pair removal.
 */
public interface Int2IntMap extends Int2IntFunction, java.util.Map<Integer, Integer> {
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

    ObjectSet<Int2IntMap.Entry> int2IntEntrySet();

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    default ObjectSet<java.util.Map.Entry<Integer, Integer>> entrySet() {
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
        return Int2IntFunction.super.getOrDefault(key, defaultValue);
    }

    default int putIfAbsent(int key, int value) {
        int v = get(key), drv = defaultReturnValue();
        if (v != drv || containsKey(key)) return v;
        put(key, value);
        return drv;
    }

    /** The stand-in for fastutil's Int2IntMap.Entry. */
    interface Entry extends java.util.Map.Entry<Integer, Integer> {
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
    interface FastEntrySet extends ObjectSet<Int2IntMap.Entry> {
        ObjectIterator<Int2IntMap.Entry> fastIterator();

        default void fastForEach(java.util.function.Consumer<? super Int2IntMap.Entry> consumer) {
            forEach(consumer);
        }
    }
}
