package com.google.common.cache;

/** Not Guava's: a loader that calls a function. */
final class HorizonLoader<K, V> extends CacheLoader<K, V> {
    private final java.util.function.Function<K, V> function;

    HorizonLoader(java.util.function.Function<K, V> function) {
        this.function = function;
    }

    @Override
    public V load(K key) {
        return function.apply(key);
    }
}
