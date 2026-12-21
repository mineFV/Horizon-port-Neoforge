package it.unimi.dsi.fastutil.ints;

/**
 * The stand-in for fastutil's Int2IntFunction: a function of ints to ints with a default return value (0 unless
 * set), its boxed methods taking and giving boxes (null for a key it doesn't hold), as fastutil's.
 */
@FunctionalInterface
public interface Int2IntFunction extends it.unimi.dsi.fastutil.Function<Integer, Integer>, java.util.function.IntUnaryOperator {
    @Override
    default int applyAsInt(int operand) {
        return get(operand);
    }

    default int put(int key, int value) {
        throw new UnsupportedOperationException();
    }

    int get(int key);

    default int getOrDefault(int key, int defaultValue) {
        int v;
        return (v = get(key)) != defaultReturnValue() || containsKey(key) ? v : defaultValue;
    }

    default int remove(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    default Integer put(Integer key, Integer value) {
        int k = key.intValue();
        boolean containsKey = containsKey(k);
        int v = put(k, value.intValue());
        return containsKey ? Integer.valueOf(v) : null;
    }

    @Override
    default Integer get(Object key) {
        if (key == null) return null;
        int k = ((Integer) key).intValue();
        int v;
        return (v = get(k)) != defaultReturnValue() || containsKey(k) ? Integer.valueOf(v) : null;
    }

    @Override
    default Integer getOrDefault(Object key, Integer defaultValue) {
        if (key == null) return defaultValue;
        int k = ((Integer) key).intValue();
        int v = get(k);
        return v != defaultReturnValue() || containsKey(k) ? Integer.valueOf(v) : defaultValue;
    }

    @Override
    default Integer remove(Object key) {
        if (key == null) return null;
        int k = ((Integer) key).intValue();
        return containsKey(k) ? Integer.valueOf(remove(k)) : null;
    }

    default boolean containsKey(int key) {
        return true;
    }

    @Override
    default boolean containsKey(Object key) {
        if (key == null) return false;
        return containsKey(((Integer) key).intValue());
    }

    default void defaultReturnValue(int rv) {
        throw new UnsupportedOperationException();
    }

    default int defaultReturnValue() {
        return 0;
    }
}
