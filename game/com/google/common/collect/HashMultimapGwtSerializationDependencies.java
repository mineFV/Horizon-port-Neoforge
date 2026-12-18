package com.google.common.collect;

/** The stand-in for Guava's HashMultimapGwtSerializationDependencies: HashMultimap's superclass, nothing of its own. */
abstract class HashMultimapGwtSerializationDependencies<K, V> extends AbstractSetMultimap<K, V> {
    HashMultimapGwtSerializationDependencies(java.util.Map<K, java.util.Collection<V>> map) {
        super(map);
    }
}
