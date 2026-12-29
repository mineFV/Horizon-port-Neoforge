package com.google.common.cache;

import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;

/** The stand-in for Guava's Cache: values kept by their keys (HorizonCache). Its statistics aren't modelled. */
public interface Cache<K, V> {
    V getIfPresent(Object key);

    V get(K key, Callable<? extends V> loader) throws ExecutionException;

    void put(K key, V value);

    void putAll(Map<? extends K, ? extends V> m);

    void invalidate(Object key);

    void invalidateAll(Iterable<? extends Object> keys);

    void invalidateAll();

    long size();

    void cleanUp();
}
