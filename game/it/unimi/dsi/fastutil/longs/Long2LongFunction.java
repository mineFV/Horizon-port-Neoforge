package it.unimi.dsi.fastutil.longs;

/**
 * The stand-in for fastutil's Long2LongFunction: a function of longs to longs with a default return value (0 unless
 * set), its boxed methods taking and giving boxes (null for a key it doesn't hold), as fastutil's.
 */
@FunctionalInterface
public interface Long2LongFunction extends it.unimi.dsi.fastutil.Function<Long, Long>, java.util.function.LongUnaryOperator {
    @Override
    default long applyAsLong(long operand) {
        return get(operand);
    }

    default long put(long key, long value) {
        throw new UnsupportedOperationException();
    }

    long get(long key);

    default long getOrDefault(long key, long defaultValue) {
        long v;
        return (v = get(key)) != defaultReturnValue() || containsKey(key) ? v : defaultValue;
    }

    default long remove(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    default Long put(Long key, Long value) {
        long k = key.longValue();
        boolean containsKey = containsKey(k);
        long v = put(k, value.longValue());
        return containsKey ? Long.valueOf(v) : null;
    }

    @Override
    default Long get(Object key) {
        if (key == null) return null;
        long k = ((Long) key).longValue();
        long v;
        return (v = get(k)) != defaultReturnValue() || containsKey(k) ? Long.valueOf(v) : null;
    }

    @Override
    default Long getOrDefault(Object key, Long defaultValue) {
        if (key == null) return defaultValue;
        long k = ((Long) key).longValue();
        long v = get(k);
        return v != defaultReturnValue() || containsKey(k) ? Long.valueOf(v) : defaultValue;
    }

    @Override
    default Long remove(Object key) {
        if (key == null) return null;
        long k = ((Long) key).longValue();
        return containsKey(k) ? Long.valueOf(remove(k)) : null;
    }

    default boolean containsKey(long key) {
        return true;
    }

    @Override
    default boolean containsKey(Object key) {
        if (key == null) return false;
        return containsKey(((Long) key).longValue());
    }

    default void defaultReturnValue(long rv) {
        throw new UnsupportedOperationException();
    }

    default long defaultReturnValue() {
        return 0;
    }
}
