package it.unimi.dsi.fastutil.bytes;

import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Consumer;

/** The stand-in for fastutil's Byte2IntMap: Object2LongMap's (see there) of bytes to ints, what its defaults compute from get, containsKey and put. */
public interface Byte2IntMap extends Byte2IntFunction, Map<Byte, Integer> {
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

    ObjectSet<Entry> byte2IntEntrySet();

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    default ObjectSet<Map.Entry<Byte, Integer>> entrySet() {
        return (ObjectSet) byte2IntEntrySet();
    }

    @Override
    default Integer put(Byte key, Integer value) {
        return Byte2IntFunction.super.put(key, value);
    }

    @Override
    default Integer get(Object key) {
        return Byte2IntFunction.super.get(key);
    }

    @Override
    default Integer remove(Object key) {
        return Byte2IntFunction.super.remove(key);
    }

    @Override
    ByteSet keySet();

    @Override
    it.unimi.dsi.fastutil.ints.IntCollection values();

    @Override
    boolean containsKey(byte key);

    @Override
    default boolean containsKey(Object key) {
        return Byte2IntFunction.super.containsKey(key);
    }

    boolean containsValue(int value);

    @Override
    default boolean containsValue(Object value) {
        return value == null ? false : containsValue(((Integer) value).intValue());
    }

    @Override
    default int getOrDefault(byte key, int defaultValue) {
        int v;
        return (v = get(key)) != defaultReturnValue() || containsKey(key) ? v : defaultValue;
    }

    @Override
    default Integer getOrDefault(Object key, Integer defaultValue) {
        return Map.super.getOrDefault(key, defaultValue);
    }

    default int putIfAbsent(byte key, int value) {
        int v = get(key), drv = defaultReturnValue();
        if (v != drv || containsKey(key)) return v;
        put(key, value);
        return drv;
    }

    default int replace(byte key, int value) {
        return containsKey(key) ? put(key, value) : defaultReturnValue();
    }

    default int merge(byte key, int value, BiFunction<? super Integer, ? super Integer, ? extends Integer> remappingFunction) {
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

    /** The stand-in for fastutil's Byte2IntMap.Entry. */
    interface Entry extends Map.Entry<Byte, Integer> {
        byte getByteKey();

        @Override
        default Byte getKey() {
            return Byte.valueOf(getByteKey());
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

    /** The stand-in for fastutil's Byte2IntMap.FastEntrySet: entries with a fast iterator, which may reuse its entry. */
    interface FastEntrySet extends ObjectSet<Entry> {
        ObjectIterator<Entry> fastIterator();

        default void fastForEach(Consumer<? super Entry> consumer) {
            forEach(consumer);
        }
    }
}
