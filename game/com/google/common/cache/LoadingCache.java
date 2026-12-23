package com.google.common.cache;

/** The stand-in for Guava's LoadingCache: a cache whose loader makes a value the first time its key is asked (HorizonCache). */
public interface LoadingCache<K, V> extends Cache<K, V>, com.google.common.base.Function {
    V getUnchecked(K key);
}
