package it.unimi.dsi.fastutil.longs;

import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import it.unimi.dsi.fastutil.objects.ObjectCollection;

/** The stand-in for fastutil's AbstractLong2ObjectSortedMap: its keys as a set, through its entries (observed, FastutilMoreProbe); its values' view isn't modelled. */
public abstract class AbstractLong2ObjectSortedMap<V> extends AbstractLong2ObjectMap<V> implements Long2ObjectSortedMap<V> {
    protected AbstractLong2ObjectSortedMap() {}

    @Override
    public LongSortedSet keySet() {
        return new KeySet();
    }

    @Override
    public ObjectCollection<V> values() {
        throw new UnsupportedOperationException("a fastutil sorted map's values as a view aren't modelled (horizon-port-neoforge)");
    }

    protected class KeySet extends AbstractLongSortedSet {
        protected KeySet() {}

        @Override
        public boolean contains(long k) {
            return containsKey(k);
        }

        @Override
        public int size() {
            return AbstractLong2ObjectSortedMap.this.size();
        }

        @Override
        public void clear() {
            AbstractLong2ObjectSortedMap.this.clear();
        }

        @Override
        public LongComparator comparator() {
            return AbstractLong2ObjectSortedMap.this.comparator();
        }

        @Override
        public long firstLong() {
            return firstLongKey();
        }

        @Override
        public long lastLong() {
            return lastLongKey();
        }

        @Override
        public LongSortedSet headSet(long to) {
            return headMap(to).keySet();
        }

        @Override
        public LongSortedSet tailSet(long from) {
            return tailMap(from).keySet();
        }

        @Override
        public LongSortedSet subSet(long from, long to) {
            return subMap(from, to).keySet();
        }

        @Override
        public LongBidirectionalIterator iterator(long from) {
            return new KeySetIterator<>(long2ObjectEntrySet().iterator(new BasicEntry<>(from, null)));
        }

        @Override
        public LongBidirectionalIterator iterator() {
            return new KeySetIterator<>(long2ObjectEntrySet().iterator());
        }
    }

    protected static class KeySetIterator<V> implements LongBidirectionalIterator {
        protected final ObjectBidirectionalIterator<Long2ObjectMap.Entry<V>> i;

        public KeySetIterator(ObjectBidirectionalIterator<Long2ObjectMap.Entry<V>> i) {
            this.i = i;
        }

        @Override
        public long nextLong() {
            return i.next().getLongKey();
        }

        @Override
        public long previousLong() {
            return i.previous().getLongKey();
        }

        @Override
        public boolean hasNext() {
            return i.hasNext();
        }

        @Override
        public boolean hasPrevious() {
            return i.hasPrevious();
        }
    }
}
