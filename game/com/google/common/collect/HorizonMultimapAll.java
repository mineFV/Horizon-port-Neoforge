package com.google.common.collect;

/** Not Guava's: all the pairs of a map-based multimap, a key's after another's, each shown as `made` makes it: its values (values) or the pairs themselves (entries); one taken out goes from it (observed). */
class HorizonMultimapAll<K, V, T> extends java.util.AbstractCollection<T> {
    final AbstractMapBasedMultimap<K, V> multimap;
    private final java.util.function.BiFunction<K, V, T> made;

    HorizonMultimapAll(AbstractMapBasedMultimap<K, V> multimap, java.util.function.BiFunction<K, V, T> made) {
        this.multimap = multimap;
        this.made = made;
    }

    @Override
    public int size() {
        return multimap.size();
    }

    @Override
    public java.util.Iterator<T> iterator() {
        java.util.Iterator<java.util.Map.Entry<K, java.util.Collection<V>>> entries = multimap.horizonMap().entrySet().iterator();
        return new java.util.Iterator<T>() {
            private K key;
            private java.util.Collection<V> of;
            private java.util.Iterator<V> values = java.util.Collections.emptyIterator();

            @Override
            public boolean hasNext() {
                return entries.hasNext() || values.hasNext();
            }

            @Override
            public T next() {
                if (!values.hasNext()) {
                    java.util.Map.Entry<K, java.util.Collection<V>> entry = entries.next();
                    key = entry.getKey();
                    of = entry.getValue();
                    values = of.iterator();
                }
                return made.apply(key, values.next());
            }

            @Override
            public void remove() {
                values.remove();
                if (of.isEmpty()) entries.remove();
                multimap.horizonLess(1);
            }
        };
    }

    @Override
    public void clear() {
        multimap.clear();
    }
}
