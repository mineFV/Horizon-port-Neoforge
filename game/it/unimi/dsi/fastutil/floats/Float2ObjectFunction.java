package it.unimi.dsi.fastutil.floats;

/** The stand-in for fastutil's Float2ObjectFunction: a function of floats with a default return value, boxed methods unboxing. */
@FunctionalInterface
public interface Float2ObjectFunction<V> extends it.unimi.dsi.fastutil.Function<Float, V>, java.util.function.DoubleFunction<V> {
    @Override
    default V apply(double key) {
        return get(it.unimi.dsi.fastutil.SafeMath.safeDoubleToFloat(key));
    }

    default V put(float key, V value) {
        throw new UnsupportedOperationException();
    }

    V get(float key);

    default V getOrDefault(float key, V defaultValue) {
        V v;
        return (v = get(key)) != defaultReturnValue() || containsKey(key) ? v : defaultValue;
    }

    default V remove(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    default V put(Float key, V value) {
        float k = key.floatValue();
        boolean containsKey = containsKey(k);
        V v = put(k, value);
        return containsKey ? v : null;
    }

    @Override
    default V get(Object key) {
        if (key == null) return null;
        float k = ((Float) key).floatValue();
        V v;
        return (v = get(k)) != defaultReturnValue() || containsKey(k) ? v : null;
    }

    @Override
    default V getOrDefault(Object key, V defaultValue) {
        if (key == null) return defaultValue;
        float k = ((Float) key).floatValue();
        V v = get(k);
        return v != defaultReturnValue() || containsKey(k) ? v : defaultValue;
    }

    @Override
    default V remove(Object key) {
        if (key == null) return null;
        float k = ((Float) key).floatValue();
        return containsKey(k) ? remove(k) : null;
    }

    default boolean containsKey(float key) {
        return true;
    }

    @Override
    default boolean containsKey(Object key) {
        return key == null ? false : containsKey(((Float) key).floatValue());
    }

    default void defaultReturnValue(V rv) {
        throw new UnsupportedOperationException();
    }

    default V defaultReturnValue() {
        return null;
    }
}
