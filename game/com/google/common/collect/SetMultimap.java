package com.google.common.collect;

/** The stand-in for Guava's SetMultimap: a multimap whose values of a key are a set. */
public interface SetMultimap<K, V> extends Multimap<K, V> {
    @Override
    java.util.Set<V> get(K key);

    @Override
    java.util.Set<V> removeAll(Object key);

    java.util.Set<java.util.Map.Entry<K, V>> entries();

    @Override
    boolean equals(Object o);
}
