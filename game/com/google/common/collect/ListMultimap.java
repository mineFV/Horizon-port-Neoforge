package com.google.common.collect;

import java.util.List;

/** The stand-in for Guava's ListMultimap: a multimap whose values of a key are a list. What Mekanism's answers to computers alone make, of mods that aren't there. */
public interface ListMultimap<K, V> extends Multimap<K, V> {
    @Override
    List<V> get(K key);

    @Override
    boolean equals(Object obj);
}
