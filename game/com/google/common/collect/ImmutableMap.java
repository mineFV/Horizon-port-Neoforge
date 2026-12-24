package com.google.common.collect;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * The stand-in for Guava's ImmutableMap: a map without null that can't be changed, in the order its entries were given,
 * equal to any map of the same entries (observed against Guava, `standins`, GuavaProbe). One class here for every size
 * (Guava's picks others for 0 and 1); its key, value and entry views are unmodifiable views, not Guava's ImmutableSets.
 */
public abstract class ImmutableMap<K, V> implements Map<K, V>, java.io.Serializable {
    ImmutableMap() {}

    @SuppressWarnings("unchecked")
    public static <K, V> ImmutableMap<K, V> of() {
        return (ImmutableMap<K, V>) HorizonImmutableMap.EMPTY;
    }

    /**
     * Observed: an ImmutableMap itself; else its entries in the map's order, a null key or value refused (a
     * NullPointerException naming the entry), an empty map ImmutableMap.of().
     */
    @SuppressWarnings("unchecked")
    public static <K, V> ImmutableMap<K, V> copyOf(Map<? extends K, ? extends V> map) {
        if (map instanceof ImmutableMap<?, ?> immutable) return (ImmutableMap<K, V>) immutable;
        LinkedHashMap<K, V> copy = new LinkedHashMap<>();
        for (Map.Entry<? extends K, ? extends V> e : map.entrySet()) {
            K key = e.getKey();
            V value = e.getValue();
            if (key == null) throw new NullPointerException("null key in entry: null=" + value);
            if (value == null) throw new NullPointerException("null value in entry: " + key + "=null");
            copy.put(key, value);
        }
        return copy.isEmpty() ? of() : new HorizonImmutableMap<>(copy);
    }

    @Override
    public final V put(K key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public final V remove(Object key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public final void putAll(Map<? extends K, ? extends V> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public final void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public boolean containsKey(Object key) {
        return get(key) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        return values().contains(value);
    }

    @Override
    public abstract V get(Object key);

    @Override
    public final V getOrDefault(Object key, V defaultValue) {
        V result = get(key);
        return result != null ? result : defaultValue;
    }

    /** Observed: equal to a map of the same entries, whatever its kind. */
    @Override
    public boolean equals(Object object) {
        if (object == this) return true;
        if (!(object instanceof Map<?, ?> other)) return false;
        return entrySet().equals(other.entrySet());
    }

    /** Observed: its entries' hashes summed, as any map's. */
    @Override
    public int hashCode() {
        int h = 0;
        for (Map.Entry<K, V> e : entrySet()) h += e.hashCode();
        return h;
    }

    /** Observed: "{" each key "=" its value, joined by ", ", "}". */
    @Override
    public String toString() {
        StringBuilder b = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<K, V> e : entrySet()) {
            if (!first) b.append(", ");
            first = false;
            b.append(e.getKey()).append('=').append(e.getValue());
        }
        return b.append('}').toString();
    }

    @Override
    public abstract Set<Map.Entry<K, V>> entrySet();

    @Override
    public abstract Set<K> keySet();

    @Override
    public abstract Collection<V> values();

    public static <K, V> Builder<K, V> builder() {
        return new Builder<>();
    }

    /** The stand-in for ImmutableMap.Builder: its entries in the order given; two of one key refused as it is built. */
    public static class Builder<K, V> {
        private final java.util.ArrayList<Map.Entry<K, V>> entries = new java.util.ArrayList<>();

        public Builder() {}

        public Builder<K, V> put(K key, V value) {
            if (key == null) throw new NullPointerException("null key in entry: null=" + value);
            if (value == null) throw new NullPointerException("null value in entry: " + key + "=null");
            entries.add(Map.entry(key, value));
            return this;
        }

        public Builder<K, V> put(Map.Entry<? extends K, ? extends V> entry) {
            return put(entry.getKey(), entry.getValue());
        }

        public Builder<K, V> putAll(Map<? extends K, ? extends V> map) {
            for (Map.Entry<? extends K, ? extends V> e : map.entrySet()) put(e.getKey(), e.getValue());
            return this;
        }

        public ImmutableMap<K, V> build() {
            return buildOrThrow();
        }

        public ImmutableMap<K, V> buildOrThrow() {
            LinkedHashMap<K, V> made = new LinkedHashMap<>();
            for (Map.Entry<K, V> e : entries) {
                V was = made.putIfAbsent(e.getKey(), e.getValue());
                if (was != null) throw new IllegalArgumentException("Multiple entries with same key: " + e.getKey() + "=" + was + " and " + e.getKey() + "=" + e.getValue());
            }
            return copyOf(made);
        }

        public ImmutableMap<K, V> buildKeepingLast() {
            LinkedHashMap<K, V> made = new LinkedHashMap<>();
            for (Map.Entry<K, V> e : entries) made.put(e.getKey(), e.getValue());
            return copyOf(made);
        }
    }
}
