package com.google.common.collect;

/**
 * The stand-in for Guava's Multimap (Guava 32's API): keys, each with a collection of values. What a multimap here
 * doesn't model refuses where it is implemented (AbstractMultimap).
 */
public interface Multimap<K, V> {
    int size();

    boolean isEmpty();

    boolean containsKey(Object key);

    boolean containsValue(Object value);

    boolean containsEntry(Object key, Object value);

    boolean put(K key, V value);

    boolean remove(Object key, Object value);

    java.util.Collection<V> removeAll(Object key);

    void clear();

    java.util.Collection<V> get(K key);

    java.util.Set<K> keySet();

    Multiset<K> keys();

    java.util.Collection<V> values();

    @Override
    boolean equals(Object o);

    @Override
    int hashCode();
}
