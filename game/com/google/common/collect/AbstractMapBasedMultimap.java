package com.google.common.collect;

/**
 * The stand-in for Guava's AbstractMapBasedMultimap: a map from each key to the collection of its values (made by
 * createCollection when the key comes), a key gone with its last value, the number of pairs kept; a key's values read
 * through (get, HorizonMultimapValues); its text the map's. Observed against Guava 32 (`standins`, GuavaProbe). Not
 * modelled, refusing: removeAll, replacing a key's values, adding through a key's values, entries and the other views.
 */
abstract class AbstractMapBasedMultimap<K, V> extends AbstractMultimap<K, V> implements java.io.Serializable {
    private final java.util.Map<K, java.util.Collection<V>> map;
    private int totalSize;

    protected AbstractMapBasedMultimap(java.util.Map<K, java.util.Collection<V>> map) {
        this.map = map;
    }

    abstract java.util.Collection<V> createCollection();

    /** The key's collection, or null: what a key's values read (HorizonMultimapValues). */
    final java.util.Collection<V> horizonValues(Object key) {
        return map.get(key);
    }

    @Override
    public int size() {
        return totalSize;
    }

    @Override
    public boolean containsKey(Object key) {
        return map.containsKey(key);
    }

    @Override
    public boolean containsValue(Object value) {
        for (java.util.Collection<V> values : map.values()) {
            if (values.contains(value)) return true;
        }
        return false;
    }

    @Override
    public boolean containsEntry(Object key, Object value) {
        java.util.Collection<V> values = map.get(key);
        return values != null && values.contains(value);
    }

    @Override
    public boolean put(K key, V value) {
        java.util.Collection<V> values = map.get(key);
        if (values == null) {
            values = createCollection();
            values.add(value);
            totalSize++;
            map.put(key, values);
            return true;
        }
        if (!values.add(value)) return false;
        totalSize++;
        return true;
    }

    @Override
    public boolean remove(Object key, Object value) {
        java.util.Collection<V> values = map.get(key);
        if (values == null || !values.remove(value)) return false;
        totalSize--;
        if (values.isEmpty()) map.remove(key);
        return true;
    }

    @Override
    public java.util.Collection<V> removeAll(Object key) {
        throw net.minecraft.HorizonRefused.of("com.google.common.collect.AbstractMapBasedMultimap.removeAll");
    }

    @Override
    public void clear() {
        for (java.util.Collection<V> values : map.values()) values.clear();
        map.clear();
        totalSize = 0;
    }

    @Override
    public java.util.Collection<V> get(K key) {
        return new HorizonMultimapValues<>(this, key);
    }

    @Override
    public java.util.Collection<V> values() {
        throw net.minecraft.HorizonRefused.of("com.google.common.collect.AbstractMapBasedMultimap.values");
    }

    @Override
    public String toString() {
        return map.toString();
    }
}
