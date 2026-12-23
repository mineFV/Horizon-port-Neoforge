package it.unimi.dsi.fastutil.bytes;

/** The stand-in for fastutil's Byte2ObjectFunction: a function of bytes with a default return value, boxed methods unboxing (observed). */
@FunctionalInterface
public interface Byte2ObjectFunction<V> extends it.unimi.dsi.fastutil.Function<Byte, V>, java.util.function.IntFunction<V> {
    V get(byte key);

    @Override
    default V apply(int key) {
        return get(HorizonBytes.safeIntToByte(key));
    }

    default V put(byte key, V value) {
        throw new UnsupportedOperationException();
    }

    default V getOrDefault(byte key, V defaultValue) {
        V v;
        return (v = get(key)) != defaultReturnValue() || containsKey(key) ? v : defaultValue;
    }

    default V remove(byte key) {
        throw new UnsupportedOperationException();
    }

    default boolean containsKey(byte key) {
        return true;
    }

    default void defaultReturnValue(V rv) {
        throw new UnsupportedOperationException();
    }

    default V defaultReturnValue() {
        return null;
    }

    @Override
    default V put(Byte key, V value) {
        byte k = key.byteValue();
        boolean containsKey = containsKey(k);
        V v = put(k, value);
        return containsKey ? v : null;
    }

    @Override
    default V get(Object key) {
        if (key == null) return null;
        byte k = ((Byte) key).byteValue();
        V v;
        return (v = get(k)) != defaultReturnValue() || containsKey(k) ? v : null;
    }

    @Override
    default V getOrDefault(Object key, V defaultValue) {
        if (key == null) return defaultValue;
        byte k = ((Byte) key).byteValue();
        V v = get(k);
        return v != defaultReturnValue() || containsKey(k) ? v : defaultValue;
    }

    @Override
    default V remove(Object key) {
        if (key == null) return null;
        byte k = ((Byte) key).byteValue();
        return containsKey(k) ? remove(k) : null;
    }

    @Override
    default boolean containsKey(Object key) {
        if (key == null) return false;
        return containsKey(((Byte) key).byteValue());
    }
}
