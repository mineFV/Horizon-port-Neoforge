package com.google.common.collect;

/**
 * The stand-in for Guava's AbstractMultimap: emptiness; its views, equality and hash aren't modelled (they refuse), nor its
 * text but where a subclass gives it (AbstractMapBasedMultimap).
 */
abstract class AbstractMultimap<K, V> implements Multimap<K, V> {
    AbstractMultimap() {}

    @Override
    public boolean isEmpty() {
        return size() == 0;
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
        throw net.minecraft.HorizonRefused.of("com.google.common.collect.AbstractMultimap.equals");
    }

    @Override
    public int hashCode() {
        throw net.minecraft.HorizonRefused.of("com.google.common.collect.AbstractMultimap.hashCode");
    }

    @Override
    public String toString() {
        throw net.minecraft.HorizonRefused.of("com.google.common.collect.AbstractMultimap.toString");
    }
}
