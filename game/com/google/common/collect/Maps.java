package com.google.common.collect;

import java.util.Iterator;
import java.util.Map;
import java.util.Set;

/** The stand-in for Guava's Maps (Apache 2.0): the map its own are made of from an iterator over their entries; what a mod names of the rest refuses. */
public final class Maps {
    private Maps() {}

    public static <K, V> java.util.HashMap<K, V> newHashMap() {
        return new java.util.HashMap<>();
    }

    public static <K, V> java.util.HashMap<K, V> newHashMap(Map<? extends K, ? extends V> map) {
        return new java.util.HashMap<>(map);
    }

    public static <K, V> java.util.LinkedHashMap<K, V> newLinkedHashMap() {
        return new java.util.LinkedHashMap<>();
    }

    public static <K, V> java.util.LinkedHashMap<K, V> newLinkedHashMap(Map<? extends K, ? extends V> map) {
        return new java.util.LinkedHashMap<>(map);
    }

    public static <K extends Comparable, V> java.util.TreeMap<K, V> newTreeMap() {
        return new java.util.TreeMap<>();
    }

    public static <K extends Enum<K>, V> java.util.EnumMap<K, V> newEnumMap(Class<K> type) {
        return new java.util.EnumMap<>(type);
    }

    public static <K, V> java.util.IdentityHashMap<K, V> newIdentityHashMap() {
        return new java.util.IdentityHashMap<>();
    }

    public static java.util.Map transformValues(java.util.Map p0, com.google.common.base.Function p1) {
        throw net.minecraft.HorizonRefused.of("com.google.common.collect.Maps.transformValues");
    }

    /** A map given by an iterator over its entries. */
    static abstract class IteratorBasedAbstractMap<K, V> extends java.util.AbstractMap<K, V> {
        @Override
        public abstract int size();

        abstract Iterator<Map.Entry<K, V>> entryIterator();

        @Override
        public Set<Map.Entry<K, V>> entrySet() {
            return new HorizonMapEntries<>(this);
        }

        @Override
        public void clear() {
            for (Iterator<?> i = entryIterator(); i.hasNext(); ) {
                i.next();
                i.remove();
            }
        }
    }
}
