package it.unimi.dsi.fastutil.floats;

import it.unimi.dsi.fastutil.objects.ObjectCollection;
import java.util.Map;

/** The stand-in for fastutil's Float2ObjectMap: what is asked of it by its keys. Going through its entries isn't modelled. */
public interface Float2ObjectMap<V> extends Float2ObjectFunction<V>, Map<Float, V> {
    @Override
    int size();

    @Override
    default void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    void defaultReturnValue(V rv);

    @Override
    V defaultReturnValue();

    @Override
    @Deprecated
    default V put(Float key, V value) {
        return Float2ObjectFunction.super.put(key, value);
    }

    @Override
    @Deprecated
    default V get(Object key) {
        return Float2ObjectFunction.super.get(key);
    }

    @Override
    @Deprecated
    default V remove(Object key) {
        return Float2ObjectFunction.super.remove(key);
    }

    @Override
    FloatSet keySet();

    @Override
    ObjectCollection<V> values();

    @Override
    boolean containsKey(float key);

    @Override
    @Deprecated
    default boolean containsKey(Object key) {
        return Float2ObjectFunction.super.containsKey(key);
    }

    @Override
    @Deprecated
    default V getOrDefault(Object key, V defaultValue) {
        return Float2ObjectFunction.super.getOrDefault(key, defaultValue);
    }
}
