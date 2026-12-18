package com.google.common.collect;

/** The stand-in for Guava's AbstractSetMultimap: a map-based multimap whose values of a key are a set. */
abstract class AbstractSetMultimap<K, V> extends AbstractMapBasedMultimap<K, V> implements SetMultimap<K, V> {
    protected AbstractSetMultimap(java.util.Map<K, java.util.Collection<V>> map) {
        super(map);
    }

    @Override
    abstract java.util.Set<V> createCollection();

    @Override
    public java.util.Set<V> get(K key) {
        return new HorizonMultimapValues<>(this, key);
    }

    @Override
    public java.util.Set<V> removeAll(Object key) {
        throw net.minecraft.HorizonRefused.of("com.google.common.collect.AbstractSetMultimap.removeAll");
    }

    @Override
    public java.util.Set<java.util.Map.Entry<K, V>> entries() {
        throw net.minecraft.HorizonRefused.of("com.google.common.collect.AbstractSetMultimap.entries");
    }

    @Override
    public boolean put(K key, V value) {
        return super.put(key, value);
    }

    @Override
    public boolean equals(Object o) {
        throw net.minecraft.HorizonRefused.of("com.google.common.collect.AbstractSetMultimap.equals");
    }
}
