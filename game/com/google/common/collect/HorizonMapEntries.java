package com.google.common.collect;

import java.util.Iterator;
import java.util.Map;
import java.util.Objects;

/** Not Guava's by that name (Maps' EntrySet): the entries of a map given by an iterator over them, a view. */
final class HorizonMapEntries<K, V> extends java.util.AbstractSet<Map.Entry<K, V>> {
    private final Maps.IteratorBasedAbstractMap<K, V> map;

    HorizonMapEntries(Maps.IteratorBasedAbstractMap<K, V> map) {
        this.map = map;
    }

    @Override
    public Iterator<Map.Entry<K, V>> iterator() {
        return map.entryIterator();
    }

    @Override
    public int size() {
        return map.size();
    }

    @Override
    public boolean contains(Object o) {
        if (!(o instanceof Map.Entry<?, ?> e)) return false;
        V there = map.get(e.getKey());
        return Objects.equals(there, e.getValue()) && (there != null || map.containsKey(e.getKey()));
    }

    @Override
    public boolean remove(Object o) {
        return contains(o) && o instanceof Map.Entry<?, ?> e && map.keySet().remove(e.getKey());
    }

    @Override
    public void clear() {
        map.clear();
    }
}
