package com.google.common.collect;

/** The stand-in for Guava's Multiset: a collection that counts equal elements. As a type: what gives one (Multimap.keys) isn't modelled. */
public interface Multiset<E> extends java.util.Collection<E> {
    @Override
    boolean equals(Object object);

    @Override
    int hashCode();

    @Override
    String toString();
}
