package it.unimi.dsi.fastutil.longs;

import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Consumer;

/** The stand-in for fastutil's Long2DoubleMap: Object2LongMap's (see there) of longs to doubles, what its defaults compute from get, containsKey and put. */
public interface Long2DoubleMap extends Long2DoubleFunction, Map<Long, Double> {
    @Override
    int size();

    @Override
    default void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    void defaultReturnValue(double rv);

    @Override
    double defaultReturnValue();

    ObjectSet<Entry> long2DoubleEntrySet();

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    default ObjectSet<Map.Entry<Long, Double>> entrySet() {
        return (ObjectSet) long2DoubleEntrySet();
    }

    @Override
    default Double put(Long key, Double value) {
        return Long2DoubleFunction.super.put(key, value);
    }

    @Override
    default Double get(Object key) {
        return Long2DoubleFunction.super.get(key);
    }

    @Override
    default Double remove(Object key) {
        return Long2DoubleFunction.super.remove(key);
    }

    @Override
    LongSet keySet();

    @Override
    it.unimi.dsi.fastutil.doubles.DoubleCollection values();

    @Override
    boolean containsKey(long key);

    @Override
    default boolean containsKey(Object key) {
        return Long2DoubleFunction.super.containsKey(key);
    }

    boolean containsValue(double value);

    @Override
    default boolean containsValue(Object value) {
        return value == null ? false : containsValue(((Double) value).doubleValue());
    }

    @Override
    default double getOrDefault(long key, double defaultValue) {
        double v;
        return (v = get(key)) != defaultReturnValue() || containsKey(key) ? v : defaultValue;
    }

    @Override
    default Double getOrDefault(Object key, Double defaultValue) {
        return Map.super.getOrDefault(key, defaultValue);
    }

    default double putIfAbsent(long key, double value) {
        double v = get(key), drv = defaultReturnValue();
        if (v != drv || containsKey(key)) return v;
        put(key, value);
        return drv;
    }

    default double replace(long key, double value) {
        return containsKey(key) ? put(key, value) : defaultReturnValue();
    }

    default double merge(long key, double value, BiFunction<? super Double, ? super Double, ? extends Double> remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        double oldValue = get(key), drv = defaultReturnValue(), newValue;
        if (oldValue != drv || containsKey(key)) {
            Double merged = remappingFunction.apply(Double.valueOf(oldValue), Double.valueOf(value));
            if (merged == null) {
                remove(key);
                return drv;
            }
            newValue = merged.doubleValue();
        } else {
            newValue = value;
        }
        put(key, newValue);
        return newValue;
    }

    /** The stand-in for fastutil's Long2DoubleMap.Entry. */
    interface Entry extends Map.Entry<Long, Double> {
        long getLongKey();

        @Override
        default Long getKey() {
            return Long.valueOf(getLongKey());
        }

        double getDoubleValue();

        double setValue(double value);

        @Override
        default Double getValue() {
            return Double.valueOf(getDoubleValue());
        }

        @Override
        default Double setValue(Double value) {
            return Double.valueOf(setValue(value.doubleValue()));
        }
    }

    /** The stand-in for fastutil's Long2DoubleMap.FastEntrySet: entries with a fast iterator, which may reuse its entry. */
    interface FastEntrySet extends ObjectSet<Entry> {
        ObjectIterator<Entry> fastIterator();

        default void fastForEach(Consumer<? super Entry> consumer) {
            forEach(consumer);
        }
    }
}
