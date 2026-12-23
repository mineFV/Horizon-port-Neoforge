package com.google.common.collect;

import java.util.Iterator;
import java.util.Map;
import java.util.Set;

/**
 * The stand-in for Guava's HashBiMap (Apache 2.0): a BiMap found from both sides by hashing, iterated in the order its keys came
 * (observed: probe/BiMapProbe.java, against Guava's; HorizonBiMap holds the entries).
 */
public final class HashBiMap<K, V> extends Maps.IteratorBasedAbstractMap<K, V> implements BiMap<K, V>, java.io.Serializable {
    private static final long serialVersionUID = 1L;
    private final transient HorizonBiMap<K, V> entries = new HorizonBiMap<>();
    private transient BiMap<V, K> inverse;

    private HashBiMap(int expectedSize) {
        if (expectedSize < 0) throw new IllegalArgumentException("expectedSize cannot be negative but was: " + expectedSize);
    }

    public static <K, V> HashBiMap<K, V> create() {
        return create(16);
    }

    public static <K, V> HashBiMap<K, V> create(int expectedSize) {
        return new HashBiMap<>(expectedSize);
    }

    public static <K, V> HashBiMap<K, V> create(Map<? extends K, ? extends V> map) {
        HashBiMap<K, V> made = create(map.size());
        made.putAll(map);
        return made;
    }

    @Override
    public boolean containsKey(Object key) {
        return entries.ofKey(key) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        return entries.ofValue(value) != null;
    }

    @Override
    public V get(Object key) {
        HorizonBiMap.Entry<K, V> there = entries.ofKey(key);
        return there == null ? null : there.value;
    }

    @Override
    public V put(K key, V value) {
        return entries.put(key, value, false);
    }

    @Override
    public V forcePut(K key, V value) {
        return entries.put(key, value, true);
    }

    @Override
    public V remove(Object key) {
        HorizonBiMap.Entry<K, V> there = entries.ofKey(key);
        if (there == null) return null;
        entries.delete(there);
        return there.value;
    }

    @Override
    public void clear() {
        entries.clear();
    }

    @Override
    public int size() {
        return entries.size();
    }

    @Override
    public Set<K> keySet() {
        return new HorizonBiMap.Side<K, V, K>(entries, false);
    }

    @Override
    public Set<V> values() {
        return inverse().keySet();
    }

    @Override
    Iterator<Map.Entry<K, V>> entryIterator() {
        return new HorizonBiMap.Walk<K, V, Map.Entry<K, V>>(entries, (e, walk) -> new HorizonBiMap.Pair<K, V, K, V>(entries, walk, false, e));
    }

    @Override
    public void replaceAll(java.util.function.BiFunction<? super K, ? super V, ? extends V> function) {
        entries.replaceAll(java.util.Objects.requireNonNull(function));
    }

    @Override
    public BiMap<V, K> inverse() {
        if (inverse == null) inverse = new Inverse();
        return inverse;
    }

    /** The same entries, from their values. */
    final class Inverse extends Maps.IteratorBasedAbstractMap<V, K> implements BiMap<V, K>, java.io.Serializable {
        private static final long serialVersionUID = 1L;

        private Inverse() {}

        @Override
        public int size() {
            return entries.size();
        }

        @Override
        public void clear() {
            entries.clear();
        }

        @Override
        public boolean containsKey(Object value) {
            return entries.ofValue(value) != null;
        }

        @Override
        public K get(Object value) {
            HorizonBiMap.Entry<K, V> there = entries.ofValue(value);
            return there == null ? null : there.key;
        }

        @Override
        public K put(V value, K key) {
            return entries.putInverse(value, key, false);
        }

        @Override
        public K forcePut(V value, K key) {
            return entries.putInverse(value, key, true);
        }

        @Override
        public K remove(Object value) {
            HorizonBiMap.Entry<K, V> there = entries.ofValue(value);
            if (there == null) return null;
            entries.delete(there);
            return there.key;
        }

        @Override
        public BiMap<K, V> inverse() {
            return HashBiMap.this;
        }

        @Override
        public Set<V> keySet() {
            return new HorizonBiMap.Side<K, V, V>(entries, true);
        }

        @Override
        public Set<K> values() {
            return HashBiMap.this.keySet();
        }

        @Override
        Iterator<Map.Entry<V, K>> entryIterator() {
            return new HorizonBiMap.Walk<K, V, Map.Entry<V, K>>(entries, (e, walk) -> new HorizonBiMap.Pair<K, V, V, K>(entries, walk, true, e));
        }

        @Override
        public void replaceAll(java.util.function.BiFunction<? super V, ? super K, ? extends K> function) {
            entries.replaceAllInverse(java.util.Objects.requireNonNull(function));
        }
    }
}
