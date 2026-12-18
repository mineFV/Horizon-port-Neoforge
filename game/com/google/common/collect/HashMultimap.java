package com.google.common.collect;

/**
 * The stand-in for Guava's HashMultimap (create()): its keys in a HashMap of 16 bins at first, each key's values in a
 * HashSet of 4, so gone through in the orders Guava 32's are (observed, GuavaProbe: the tables' sizes show in the orders
 * of a few keys and values, and as they grow); null keys and values taken, a pair already there not added again. Mekanism keeps its
 * transmitters by chunk in one (TransmitterNetworkRegistry). Not modelled: create with sizes or from another multimap.
 */
public final class HashMultimap<K, V> extends HashMultimapGwtSerializationDependencies<K, V> {
    private HashMultimap() {
        super(new java.util.HashMap<>(16));
    }

    public static <K, V> HashMultimap<K, V> create() {
        return new HashMultimap<>();
    }

    @Override
    java.util.Set<V> createCollection() {
        return new java.util.HashSet<>(3);
    }
}
