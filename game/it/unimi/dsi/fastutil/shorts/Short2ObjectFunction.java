package it.unimi.dsi.fastutil.shorts;

/** The stand-in for fastutil's Short2ObjectFunction: a function of shorts with a default return value, boxed methods unboxing. */
@FunctionalInterface
public interface Short2ObjectFunction<V> extends it.unimi.dsi.fastutil.Function<Short, V>, java.util.function.IntFunction<V> {
    @Override
    default V apply(int key) {
        return get(it.unimi.dsi.fastutil.SafeMath.safeIntToShort(key));
    }

    default V put(short key, V value) {
        throw new UnsupportedOperationException();
    }

    V get(short key);

    default V getOrDefault(short key, V defaultValue) {
        V v;
        return (v = get(key)) != defaultReturnValue() || containsKey(key) ? v : defaultValue;
    }

    default V remove(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    default V put(Short key, V value) {
        short k = key.shortValue();
        boolean containsKey = containsKey(k);
        V v = put(k, value);
        return containsKey ? v : null;
    }

    @Override
    default V get(Object key) {
        if (key == null) return null;
        short k = ((Short) key).shortValue();
        V v;
        return (v = get(k)) != defaultReturnValue() || containsKey(k) ? v : null;
    }

    @Override
    default V getOrDefault(Object key, V defaultValue) {
        if (key == null) return defaultValue;
        short k = ((Short) key).shortValue();
        V v = get(k);
        return v != defaultReturnValue() || containsKey(k) ? v : defaultValue;
    }

    @Override
    default V remove(Object key) {
        if (key == null) return null;
        short k = ((Short) key).shortValue();
        return containsKey(k) ? remove(k) : null;
    }

    default boolean containsKey(short key) {
        return true;
    }

    @Override
    default boolean containsKey(Object key) {
        return key == null ? false : containsKey(((Short) key).shortValue());
    }

    default void defaultReturnValue(V rv) {
        throw new UnsupportedOperationException();
    }

    default V defaultReturnValue() {
        return null;
    }
}
