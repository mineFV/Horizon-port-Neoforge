package it.unimi.dsi.fastutil.objects;

/**
 * The stand-in for fastutil's Reference2LongFunction: Object2LongFunction's (see there) with its keys told apart by identity.
 * Observed against fastutil (FastutilMoreProbe).
 */
@FunctionalInterface
public interface Reference2LongFunction<K> extends it.unimi.dsi.fastutil.Function<K, Long>, java.util.function.ToLongFunction<K> {
    @Override
    default long applyAsLong(K operand) {
        return getLong(operand);
    }

    default long put(K key, long value) {
        throw new UnsupportedOperationException();
    }

    long getLong(Object key);

    default long getOrDefault(Object key, long defaultValue) {
        long v;
        return (v = getLong(key)) != defaultReturnValue() || containsKey(key) ? v : defaultValue;
    }

    default long removeLong(Object key) {
        throw new UnsupportedOperationException();
    }

    default void defaultReturnValue(long rv) {
        throw new UnsupportedOperationException();
    }

    default long defaultReturnValue() {
        return 0;
    }

    @Deprecated
    @Override
    default Long put(K key, Long value) {
        K k = key;
        boolean containsKey = containsKey(k);
        long v = put(k, value.longValue());
        return containsKey ? Long.valueOf(v) : null;
    }

    @Deprecated
    @Override
    default Long get(Object key) {
        Object k = key;
        long v;
        return (v = getLong(k)) != defaultReturnValue() || containsKey(k) ? Long.valueOf(v) : null;
    }

    @Deprecated
    @Override
    default Long getOrDefault(Object key, Long defaultValue) {
        Object k = key;
        long v = getLong(k);
        return v != defaultReturnValue() || containsKey(k) ? Long.valueOf(v) : defaultValue;
    }

    @Deprecated
    @Override
    default Long remove(Object key) {
        Object k = key;
        return containsKey(k) ? Long.valueOf(removeLong(k)) : null;
    }
}
