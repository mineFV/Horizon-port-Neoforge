package it.unimi.dsi.fastutil.shorts;

import java.util.Map;

/** The stand-in for fastutil's Short2ObjectMap: what is asked of it by its keys. Going through its entries isn't modelled. */
public interface Short2ObjectMap<V> extends Short2ObjectFunction<V>, Map<Short, V> {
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
    default V put(Short key, V value) {
        return Short2ObjectFunction.super.put(key, value);
    }

    @Override
    @Deprecated
    default V get(Object key) {
        return Short2ObjectFunction.super.get(key);
    }

    @Override
    @Deprecated
    default V remove(Object key) {
        return Short2ObjectFunction.super.remove(key);
    }

    @Override
    boolean containsKey(short key);

    @Override
    @Deprecated
    default boolean containsKey(Object key) {
        return Short2ObjectFunction.super.containsKey(key);
    }

    @Override
    @Deprecated
    default V getOrDefault(Object key, V defaultValue) {
        return Short2ObjectFunction.super.getOrDefault(key, defaultValue);
    }
}
