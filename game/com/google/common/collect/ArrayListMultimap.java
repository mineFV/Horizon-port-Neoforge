package com.google.common.collect;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/** The stand-in for Guava's ArrayListMultimap (create()): its keys in a HashMap, each key's values in a list, in the order they were put. */
public final class ArrayListMultimap<K, V> extends ArrayListMultimapGwtSerializationDependencies<K, V> {
    private ArrayListMultimap() {
        super(new HashMap<>(16));
    }

    public static <K, V> ArrayListMultimap<K, V> create() {
        return new ArrayListMultimap<>();
    }

    @Override
    List<V> createCollection() {
        return new ArrayList<>(3);
    }
}
