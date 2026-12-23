package com.google.common.cache;

/** The stand-in for Guava's Cache: values kept by their keys (HorizonCache). */
public interface Cache<K, V> {
    void invalidateAll();

    long size();
}
