package com.google.common.collect;

import java.util.Map;
import java.util.Set;

/** The stand-in for Guava's BiMap (Apache 2.0, its API): a map whose values are unique too, seen the other way round by inverse. */
public interface BiMap<K, V> extends Map<K, V> {
    /** Refused (IllegalArgumentException) when the value is another key's. */
    @Override
    V put(K key, V value);

    /** As put, the other key that held the value let go of it. */
    V forcePut(K key, V value);

    @Override
    void putAll(Map<? extends K, ? extends V> map);

    @Override
    Set<V> values();

    BiMap<V, K> inverse();
}
