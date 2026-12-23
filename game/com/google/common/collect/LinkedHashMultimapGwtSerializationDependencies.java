package com.google.common.collect;

/** The stand-in for Guava's LinkedHashMultimapGwtSerializationDependencies: LinkedHashMultimap's superclass, nothing of its own. */
abstract class LinkedHashMultimapGwtSerializationDependencies<K, V> extends AbstractSetMultimap<K, V> {
    LinkedHashMultimapGwtSerializationDependencies(java.util.Map<K, java.util.Collection<V>> map) {
        super(map);
    }
}
