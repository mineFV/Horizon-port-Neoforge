package com.google.common.collect;

import java.util.AbstractSet;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * Not Guava's: what HashBiMap holds, its entries linked in the order their keys came (one whose value changes keeps its place), found by
 * their keys and by their values, as Guava's (Apache 2.0) HashBiMap does it, in java.util's maps in place of its own tables.
 */
final class HorizonBiMap<K, V> {
    static final class Entry<K, V> {
        final K key;
        final V value;
        private Entry<K, V> before, after;

        Entry(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    private final Map<K, Entry<K, V>> byKey = new HashMap<>();
    private final Map<V, Entry<K, V>> byValue = new HashMap<>();
    private Entry<K, V> first, last;
    private int changes;

    int size() {
        return byKey.size();
    }

    Entry<K, V> ofKey(Object key) {
        return byKey.get(key);
    }

    Entry<K, V> ofValue(Object value) {
        return byValue.get(value);
    }

    void clear() {
        byKey.clear();
        byValue.clear();
        first = last = null;
        changes++;
    }

    void delete(Entry<K, V> entry) {
        byKey.remove(entry.key);
        byValue.remove(entry.value);
        if (entry.before == null) first = entry.after;
        else entry.before.after = entry.after;
        if (entry.after == null) last = entry.before;
        else entry.after.before = entry.before;
        changes++;
    }

    /** Last, or in the place of the one of its key, just deleted. */
    private void insert(Entry<K, V> entry, Entry<K, V> ofKey) {
        byKey.put(entry.key, entry);
        byValue.put(entry.value, entry);
        if (ofKey == null) {
            entry.before = last;
            if (last == null) first = entry;
            else last.after = entry;
            last = entry;
        } else {
            entry.before = ofKey.before;
            if (entry.before == null) first = entry;
            else entry.before.after = entry;
            entry.after = ofKey.after;
            if (entry.after == null) last = entry;
            else entry.after.before = entry;
        }
        changes++;
    }

    V put(K key, V value, boolean force) {
        Entry<K, V> ofKey = byKey.get(key);
        if (ofKey != null && Objects.equals(value, ofKey.value)) return value;
        Entry<K, V> ofValue = byValue.get(value);
        if (ofValue != null) {
            if (!force) throw new IllegalArgumentException("value already present: " + value);
            delete(ofValue);
        }
        if (ofKey != null) delete(ofKey);
        insert(new Entry<>(key, value), ofKey);
        return ofKey == null ? null : ofKey.value;
    }

    K putInverse(V value, K key, boolean force) {
        Entry<K, V> ofValue = byValue.get(value), ofKey = byKey.get(key);
        if (ofValue != null && Objects.equals(key, ofValue.key)) return key;
        if (ofKey != null && !force) throw new IllegalArgumentException("key already present: " + key);
        if (ofValue != null) delete(ofValue);
        if (ofKey != null) delete(ofKey);
        insert(new Entry<>(key, value), ofKey);
        return ofValue == null ? null : ofValue.key;
    }

    /** An entry given another value, through the map's own entry set; the one that takes its place. */
    private Entry<K, V> replace(Entry<K, V> entry, Entry<K, V> with) {
        delete(entry);
        insert(with, entry);
        return with;
    }

    /** What an iteration gives of each entry. */
    interface Gives<K, V, T> {
        T of(Entry<K, V> entry, Walk<K, V, T> walk);
    }

    static final class Walk<K, V, T> implements Iterator<T> {
        private final HorizonBiMap<K, V> map;
        private final Gives<K, V, T> gives;
        private Entry<K, V> next, removable;
        private int changes, remaining;

        Walk(HorizonBiMap<K, V> map, Gives<K, V, T> gives) {
            this.map = map;
            this.gives = gives;
            next = map.first;
            changes = map.changes;
            remaining = map.size();
        }

        @Override
        public boolean hasNext() {
            if (map.changes != changes) throw new ConcurrentModificationException();
            return next != null && remaining > 0;
        }

        @Override
        public T next() {
            if (!hasNext()) throw new NoSuchElementException();
            Entry<K, V> entry = next;
            next = entry.after;
            removable = entry;
            remaining--;
            return gives.of(entry, this);
        }

        @Override
        public void remove() {
            if (map.changes != changes) throw new ConcurrentModificationException();
            if (removable == null) throw new IllegalStateException("no calls to next() since the last call to remove()");
            map.delete(removable);
            changes = map.changes;
            removable = null;
        }
    }

    /** An entry as the map's entry set gives it (K to V), or its inverse's (V to K): what is set in it goes into the map. */
    static final class Pair<K, V, A, B> implements Map.Entry<A, B> {
        private final HorizonBiMap<K, V> map;
        private final Walk<K, V, ?> walk;
        private final boolean inverse;
        private Entry<K, V> entry;

        Pair(HorizonBiMap<K, V> map, Walk<K, V, ?> walk, boolean inverse, Entry<K, V> entry) {
            this.map = map;
            this.walk = walk;
            this.inverse = inverse;
            this.entry = entry;
        }

        @Override
        @SuppressWarnings("unchecked")
        public A getKey() {
            return (A) (inverse ? entry.value : entry.key);
        }

        @Override
        @SuppressWarnings("unchecked")
        public B getValue() {
            return (B) (inverse ? entry.key : entry.value);
        }

        @Override
        @SuppressWarnings("unchecked")
        public B setValue(B value) {
            B old = getValue();
            if (Objects.equals(value, old)) return value;
            if ((inverse ? map.ofKey(value) : map.ofValue(value)) != null) throw new IllegalArgumentException("value already present: " + value);
            Entry<K, V> now = inverse ? new Entry<>((K) value, entry.value) : new Entry<>(entry.key, (V) value);
            // The inverse's new entry comes last, as Guava has it.
            if (inverse) {
                map.delete(entry);
                map.insert(now, null);
            } else {
                map.replace(entry, now);
            }
            if (walk.removable == entry) walk.removable = now;
            entry = now;
            walk.changes = map.changes;
            return old;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Map.Entry<?, ?> e && Objects.equals(getKey(), e.getKey()) && Objects.equals(getValue(), e.getValue());
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(getKey()) ^ Objects.hashCode(getValue());
        }

        @Override
        public String toString() {
            return getKey() + "=" + getValue();
        }
    }

    /** The keys, or the values: a view. */
    static final class Side<K, V, T> extends AbstractSet<T> {
        private final HorizonBiMap<K, V> map;
        private final boolean values;

        Side(HorizonBiMap<K, V> map, boolean values) {
            this.map = map;
            this.values = values;
        }

        private Entry<K, V> find(Object o) {
            return values ? map.ofValue(o) : map.ofKey(o);
        }

        @Override
        @SuppressWarnings("unchecked")
        public Iterator<T> iterator() {
            return new Walk<K, V, T>(map, (e, walk) -> (T) (values ? e.value : e.key));
        }

        @Override
        public int size() {
            return map.size();
        }

        @Override
        public boolean contains(Object o) {
            return find(o) != null;
        }

        @Override
        public boolean remove(Object o) {
            Entry<K, V> there = find(o);
            if (there == null) return false;
            map.delete(there);
            return true;
        }

        @Override
        public void clear() {
            map.clear();
        }
    }

    /** The first entry's key and value taken in turn, while each is given to `each`: over the entries there were as it began. */
    void replaceAll(java.util.function.BiFunction<? super K, ? super V, ? extends V> function) {
        Entry<K, V> from = first;
        clear();
        for (Entry<K, V> e = from; e != null; e = e.after) put(e.key, function.apply(e.key, e.value), false);
    }

    void replaceAllInverse(java.util.function.BiFunction<? super V, ? super K, ? extends K> function) {
        Entry<K, V> from = first;
        clear();
        for (Entry<K, V> e = from; e != null; e = e.after) putInverse(e.value, function.apply(e.value, e.key), false);
    }
}
