package com.google.common.collect;

/**
 * The stand-in for Guava's AbstractMapBasedMultimap: a map from each key to the collection of its values (made by
 * createCollection when the key comes), a key gone with its last value, the number of pairs kept; a key's values (get, HorizonMultimapValues), its keys, all its
 * values and its pairs seen through, which change it (HorizonMultimapKeys, HorizonMultimapAll); its text, equality and hash the map's. Observed against Guava 32 (`standins`, GuavaProbe). Not
 * modelled, refusing: its keys as a multiset.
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

    /** The map itself, what its views read. Not Guava's. */
    final java.util.Map<K, java.util.Collection<V>> horizonMap() {
        return map;
    }

    /** So many pairs fewer, taken out through a view. Not Guava's. */
    final void horizonLess(int pairs) {
        totalSize -= pairs;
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
        return java.util.Collections.unmodifiableCollection(horizonTaken(key));
    }

    /** A key's values, in a collection of their own, gone from here. */
    final java.util.Collection<V> horizonTaken(Object key) {
        java.util.Collection<V> own = createCollection(), values = map.remove(key);
        if (values == null) return own;
        own.addAll(values);
        totalSize -= values.size();
        values.clear();
        return own;
    }

    @Override
    public java.util.Set<K> keySet() {
        return new HorizonMultimapKeys<>(this);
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
        return new HorizonMultimapAll<>(this, (key, value) -> value);
    }

    @Override
    public String toString() {
        return map.toString();
    }
}
