package com.google.common.collect;

/**
 * The stand-in for Guava's LinkedHashMultimap (create()): its keys in the order they came, each key's values in the order they came
 * (observed, GuavaProbe). Mekanism keeps the fields its menus sync in one (SyncMapper). Not modelled: its keys, its values and pairs all
 * together, whose order is that of the pairs; create with sizes or from another multimap.
 */
public final class LinkedHashMultimap<K, V> extends LinkedHashMultimapGwtSerializationDependencies<K, V> {
    private LinkedHashMultimap() {
        super(new java.util.LinkedHashMap<>());
    }

    public static <K, V> LinkedHashMultimap<K, V> create() {
        return new LinkedHashMultimap<>();
    }

    @Override
    java.util.Set<V> createCollection() {
        return new java.util.LinkedHashSet<>();
    }

    @Override
    public java.util.Set<K> keySet() {
        throw net.minecraft.HorizonRefused.of("com.google.common.collect.LinkedHashMultimap.keySet");
    }

    @Override
    public java.util.Collection<V> values() {
        throw net.minecraft.HorizonRefused.of("com.google.common.collect.LinkedHashMultimap.values");
    }

    @Override
    public void clear() {
        super.clear();
    }
}
