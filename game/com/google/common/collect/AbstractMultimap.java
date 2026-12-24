package com.google.common.collect;

/**
 * The stand-in for Guava's AbstractMultimap: emptiness, and what a subclass says of the rest (AbstractMapBasedMultimap); its keys as a multiset aren't modelled.
 */
abstract class AbstractMultimap<K, V> implements Multimap<K, V> {
    AbstractMultimap() {}

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public Multiset<K> keys() {
        throw net.minecraft.HorizonRefused.of("com.google.common.collect.AbstractMultimap.keys");
    }

    @Override
    public java.util.Set<K> keySet() {
        throw net.minecraft.HorizonRefused.of("com.google.common.collect.AbstractMultimap.keySet");
    }

    @Override
    public java.util.Collection<V> values() {
        throw net.minecraft.HorizonRefused.of("com.google.common.collect.AbstractMultimap.values");
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        return this instanceof AbstractMapBasedMultimap<?, ?> own && o instanceof AbstractMapBasedMultimap<?, ?> other && own.horizonMap().equals(other.horizonMap());
    }

    @Override
    public int hashCode() {
        if (this instanceof AbstractMapBasedMultimap<?, ?> own) return own.horizonMap().hashCode();
        throw net.minecraft.HorizonRefused.of("com.google.common.collect.AbstractMultimap.hashCode");
    }

    @Override
    public String toString() {
        throw net.minecraft.HorizonRefused.of("com.google.common.collect.AbstractMultimap.toString");
    }
}
