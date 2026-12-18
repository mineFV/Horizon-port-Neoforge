package com.google.common.collect;

/**
 * Not Guava's: the values of one key of a map-based multimap (get), read through as Guava's view of them reads them
 * (AbstractMapBasedMultimap.WrappedSet): the key's collection while it has one, else none, so values put afterwards
 * show; its text, equality and hash the collection's. Changing the multimap through it refuses, and so does an
 * iterator once the key's collection is another than the one it began with (Guava's throws then; modelling it isn't
 * done). Within one collection, its iterator is the collection's (a change behind it throws as the collection's does).
 */
final class HorizonMultimapValues<K, V> extends java.util.AbstractSet<V> {
    private final AbstractMapBasedMultimap<K, V> multimap;
    private final K key;

    HorizonMultimapValues(AbstractMapBasedMultimap<K, V> multimap, K key) {
        this.multimap = multimap;
        this.key = key;
    }

    private java.util.Collection<V> now() {
        java.util.Collection<V> values = multimap.horizonValues(key);
        return values == null ? java.util.Collections.emptySet() : values;
    }

    @Override
    public int size() {
        return now().size();
    }

    @Override
    public boolean isEmpty() {
        return now().isEmpty();
    }

    @Override
    public boolean contains(Object o) {
        return now().contains(o);
    }

    @Override
    public java.util.Iterator<V> iterator() {
        java.util.Collection<V> started = multimap.horizonValues(key);
        java.util.Iterator<V> values = started == null ? java.util.Collections.emptyIterator() : started.iterator();
        return new java.util.Iterator<V>() {
            private void same() {
                if (multimap.horizonValues(key) != started) {
                    throw net.minecraft.HorizonRefused.of("com.google.common.collect.AbstractMapBasedMultimap$WrappedCollection$WrappedIterator, its key's values replaced");
                }
            }

            @Override
            public boolean hasNext() {
                same();
                return values.hasNext();
            }

            @Override
            public V next() {
                same();
                return values.next();
            }

            @Override
            public void remove() {
                throw net.minecraft.HorizonRefused.of("com.google.common.collect.AbstractMapBasedMultimap$WrappedCollection$WrappedIterator.remove");
            }
        };
    }

    @Override
    public boolean add(V value) {
        throw net.minecraft.HorizonRefused.of("com.google.common.collect.AbstractMapBasedMultimap$WrappedCollection.add");
    }

    @Override
    public boolean equals(Object o) {
        return o == this || now().equals(o);
    }

    @Override
    public int hashCode() {
        return now().hashCode();
    }

    @Override
    public String toString() {
        return now().toString();
    }
}
