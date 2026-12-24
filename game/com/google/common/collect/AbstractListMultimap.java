package com.google.common.collect;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/** The stand-in for Guava's AbstractListMultimap: a map-based multimap whose values of a key are a list; its views aren't modelled. */
abstract class AbstractListMultimap<K, V> extends AbstractMapBasedMultimap<K, V> implements ListMultimap<K, V> {
    protected AbstractListMultimap(Map<K, Collection<V>> map) {
        super(map);
    }

    @Override
    abstract List<V> createCollection();

    @Override
    public List<V> get(K key) {
        throw net.minecraft.HorizonRefused.of("com.google.common.collect.AbstractListMultimap.get");
    }

    @Override
    public List<V> removeAll(Object key) {
        throw net.minecraft.HorizonRefused.of("com.google.common.collect.AbstractListMultimap.removeAll");
    }

    @Override
    public boolean put(K key, V value) {
        return super.put(key, value);
    }

    @Override
    public boolean equals(Object object) {
        return super.equals(object);
    }
}
