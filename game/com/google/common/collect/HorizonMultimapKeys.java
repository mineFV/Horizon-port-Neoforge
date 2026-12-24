package com.google.common.collect;

/** Not Guava's: the keys of a map-based multimap (keySet), as they are now; one taken out of them goes with all its values (AbstractMapBasedMultimap.KeySet, observed). */
final class HorizonMultimapKeys<K, V> extends java.util.AbstractSet<K> {
    private final AbstractMapBasedMultimap<K, V> multimap;

    HorizonMultimapKeys(AbstractMapBasedMultimap<K, V> multimap) {
        this.multimap = multimap;
    }

    @Override
    public int size() {
        return multimap.horizonMap().size();
    }

    @Override
    public boolean contains(Object key) {
        return multimap.horizonMap().containsKey(key);
    }

    @Override
    public java.util.Iterator<K> iterator() {
        java.util.Iterator<java.util.Map.Entry<K, java.util.Collection<V>>> entries = multimap.horizonMap().entrySet().iterator();
        return new java.util.Iterator<K>() {
            private java.util.Collection<V> last;

            @Override
            public boolean hasNext() {
                return entries.hasNext();
            }

            @Override
            public K next() {
                java.util.Map.Entry<K, java.util.Collection<V>> entry = entries.next();
                last = entry.getValue();
                return entry.getKey();
            }

            @Override
            public void remove() {
                if (last == null) throw new IllegalStateException("no calls to next() since the last call to remove()");
                entries.remove();
                multimap.horizonLess(last.size());
                last.clear();
                last = null;
            }
        };
    }

    @Override
    public boolean remove(Object key) {
        java.util.Collection<V> values = multimap.horizonMap().remove(key);
        if (values == null) return false;
        int count = values.size();
        values.clear();
        multimap.horizonLess(count);
        return count > 0;
    }

    @Override
    public void clear() {
        java.util.Iterator<K> keys = iterator();
        while (keys.hasNext()) {
            keys.next();
            keys.remove();
        }
    }

    @Override
    public boolean equals(Object o) {
        return o == this || multimap.horizonMap().keySet().equals(o);
    }

    @Override
    public int hashCode() {
        return multimap.horizonMap().keySet().hashCode();
    }
}
