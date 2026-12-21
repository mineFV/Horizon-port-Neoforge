package it.unimi.dsi.fastutil.objects;

/**
 * The stand-in for fastutil's Object2IntFunction: a function to ints with a default return value (0 unless set),
 * putting and removing refused unless the function allows them, its boxed methods as fastutil's defaults give them
 * (read in its bytecode; fastutil is Apache 2.0). Not here: its compositions (andThen..., compose...).
 */
@FunctionalInterface
public interface Object2IntFunction<K> extends it.unimi.dsi.fastutil.Function<K, Integer>, java.util.function.ToIntFunction<K> {
    @Override
    default int applyAsInt(K operand) {
        return getInt(operand);
    }

    default int put(K key, int value) {
        throw new UnsupportedOperationException();
    }

    int getInt(Object key);

    default int getOrDefault(Object key, int defaultValue) {
        int v;
        return (v = getInt(key)) != defaultReturnValue() || containsKey(key) ? v : defaultValue;
    }

    default int removeInt(Object key) {
        throw new UnsupportedOperationException();
    }

    default void defaultReturnValue(int rv) {
        throw new UnsupportedOperationException();
    }

    default int defaultReturnValue() {
        return 0;
    }

    @Deprecated
    @Override
    default Integer put(K key, Integer value) {
        K k = key;
        boolean containsKey = containsKey(k);
        int v = put(k, value.intValue());
        return containsKey ? Integer.valueOf(v) : null;
    }

    @Deprecated
    @Override
    default Integer get(Object key) {
        Object k = key;
        int v;
        return (v = getInt(k)) != defaultReturnValue() || containsKey(k) ? Integer.valueOf(v) : null;
    }

    @Deprecated
    @Override
    default Integer getOrDefault(Object key, Integer defaultValue) {
        Object k = key;
        int v = getInt(k);
        return v != defaultReturnValue() || containsKey(k) ? Integer.valueOf(v) : defaultValue;
    }

    @Deprecated
    @Override
    default Integer remove(Object key) {
        Object k = key;
        return containsKey(k) ? Integer.valueOf(removeInt(k)) : null;
    }
}
