package it.unimi.dsi.fastutil.longs;

/**
 * The stand-in for fastutil's Long2DoubleFunction: a function of longs to doubles with a default return value (0.0 unless
 * set), its boxed methods taking and giving boxes (null for a key it doesn't hold), as fastutil's.
 */
@FunctionalInterface
public interface Long2DoubleFunction extends it.unimi.dsi.fastutil.Function<Long, Double>, java.util.function.LongToDoubleFunction {
    @Override
    default double applyAsDouble(long operand) {
        return get(operand);
    }

    default double put(long key, double value) {
        throw new UnsupportedOperationException();
    }

    double get(long key);

    default double getOrDefault(long key, double defaultValue) {
        double v;
        return (v = get(key)) != defaultReturnValue() || containsKey(key) ? v : defaultValue;
    }

    default double remove(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    default Double put(Long key, Double value) {
        long k = key.longValue();
        boolean containsKey = containsKey(k);
        double v = put(k, value.doubleValue());
        return containsKey ? Double.valueOf(v) : null;
    }

    @Override
    default Double get(Object key) {
        if (key == null) return null;
        long k = ((Long) key).longValue();
        double v;
        return (v = get(k)) != defaultReturnValue() || containsKey(k) ? Double.valueOf(v) : null;
    }

    @Override
    default Double getOrDefault(Object key, Double defaultValue) {
        if (key == null) return defaultValue;
        long k = ((Long) key).longValue();
        double v = get(k);
        return v != defaultReturnValue() || containsKey(k) ? Double.valueOf(v) : defaultValue;
    }

    @Override
    default Double remove(Object key) {
        if (key == null) return null;
        long k = ((Long) key).longValue();
        return containsKey(k) ? Double.valueOf(remove(k)) : null;
    }

    default boolean containsKey(long key) {
        return true;
    }

    @Override
    default boolean containsKey(Object key) {
        if (key == null) return false;
        return containsKey(((Long) key).longValue());
    }

    default void defaultReturnValue(double rv) {
        throw new UnsupportedOperationException();
    }

    default double defaultReturnValue() {
        return 0;
    }
}
