package com.google.common.collect;

import java.util.Map;

/** Not Guava's: the pairs of a map-based multimap whose values of a key are a set (AbstractSetMultimap.entries), a set of them. */
final class HorizonMultimapPairs<K, V> extends java.util.AbstractSet<Map.Entry<K, V>> {
    private final AbstractMapBasedMultimap<K, V> multimap;
    private final HorizonMultimapAll<K, V, Map.Entry<K, V>> all;

    HorizonMultimapPairs(AbstractMapBasedMultimap<K, V> multimap) {
        this.multimap = multimap;
        this.all = new HorizonMultimapAll<>(multimap, (key, value) -> new java.util.AbstractMap.SimpleImmutableEntry<K, V>(key, value));
    }

    @Override
    public int size() {
        return multimap.size();
    }

    @Override
    public java.util.Iterator<Map.Entry<K, V>> iterator() {
        return all.iterator();
    }

    @Override
    public boolean contains(Object o) {
        return o instanceof Map.Entry<?, ?> e && multimap.containsEntry(e.getKey(), e.getValue());
    }

    @Override
    public boolean remove(Object o) {
        return o instanceof Map.Entry<?, ?> e && multimap.remove(e.getKey(), e.getValue());
    }

    @Override
    public void clear() {
        multimap.clear();
    }
}
