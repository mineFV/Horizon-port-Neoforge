package it.unimi.dsi.fastutil.ints;

/** The stand-in for fastutil's Int2ObjectFunction: a function of ints with a default return value, boxed methods unboxing. */
@FunctionalInterface
public interface Int2ObjectFunction<V> extends it.unimi.dsi.fastutil.Function<Integer, V>, java.util.function.IntFunction<V> {
    @Override
    default V apply(int key) {
        return get(key);
    }

    default V put(int key, V value) {
        throw new UnsupportedOperationException();
    }

    V get(int key);

    default V getOrDefault(int key, V defaultValue) {
        V v;
        return (v = get(key)) != defaultReturnValue() || containsKey(key) ? v : defaultValue;
    }

    default V remove(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    default V put(Integer key, V value) {
        int k = key.intValue();
        boolean containsKey = containsKey(k);
        V v = put(k, value);
        return containsKey ? v : null;
    }

    @Override
    default V get(Object key) {
        if (key == null) return null;
        int k = ((Integer) key).intValue();
        V v;
        return (v = get(k)) != defaultReturnValue() || containsKey(k) ? v : null;
    }

    @Override
    default V getOrDefault(Object key, V defaultValue) {
        if (key == null) return defaultValue;
        int k = ((Integer) key).intValue();
        V v = get(k);
        return v != defaultReturnValue() || containsKey(k) ? v : defaultValue;
    }

    @Override
    default V remove(Object key) {
        if (key == null) return null;
        int k = ((Integer) key).intValue();
        return containsKey(k) ? remove(k) : null;
    }

    default boolean containsKey(int key) {
        return true;
    }

    @Override
    default boolean containsKey(Object key) {
        if (key == null) return false;
        return containsKey(((Integer) key).intValue());
    }

    default void defaultReturnValue(V rv) {
        throw new UnsupportedOperationException();
    }

    default V defaultReturnValue() {
        return null;
    }
}
