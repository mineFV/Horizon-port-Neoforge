package com.google.common.cache;

import java.util.concurrent.ExecutionException;

/** The stand-in for Guava's LoadingCache: a cache whose loader makes a value the first time its key is asked (HorizonCache). */
public interface LoadingCache<K, V> extends Cache<K, V>, com.google.common.base.Function<K, V> {
    V get(K key) throws ExecutionException;

    V getUnchecked(K key);

    void refresh(K key);
}
