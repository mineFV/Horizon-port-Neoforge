package com.google.common.collect;

import java.util.Collection;
import java.util.Map;

/** The stand-in for Guava's class between AbstractListMultimap and ArrayListMultimap, which adds nothing. */
abstract class ArrayListMultimapGwtSerializationDependencies<K, V> extends AbstractListMultimap<K, V> {
    ArrayListMultimapGwtSerializationDependencies(Map<K, Collection<V>> map) {
        super(map);
    }
}
