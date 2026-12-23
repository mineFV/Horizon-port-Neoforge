package com.google.common.cache;

/** The stand-in for Guava's CacheLoader: what makes a cache's values. */
public abstract class CacheLoader<K, V> {
    protected CacheLoader() {}

    public abstract V load(K key) throws Exception;
}
