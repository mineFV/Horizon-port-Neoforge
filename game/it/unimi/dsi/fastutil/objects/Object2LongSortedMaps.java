package it.unimi.dsi.fastutil.objects;

import java.util.NoSuchElementException;

/**
 * The stand-in for fastutil's Object2LongSortedMaps: a sorted map's entries gone through with one entry object where its
 * entry set can, the empty sorted map, and a sorted map's unmodifiable view, as fastutil's code makes them (read in its
 * bytecode; fastutil is Apache 2.0; observed, Object2LongProbe). Mekanism's OverflowAware holds its digital miner's
 * overflow in such a view, empty or over a linked map. Not here: entryComparator, fastIterable, its singletons and
 * synchronized views.
 */
public final class Object2LongSortedMaps {
    private Object2LongSortedMaps() {}

    /** Its entries, one entry object reused if its entry set is a FastSortedEntrySet. */
    public static <K> ObjectBidirectionalIterator<Object2LongMap.Entry<K>> fastIterator(Object2LongSortedMap<K> map) {
        ObjectSortedSet<Object2LongMap.Entry<K>> entries = map.object2LongEntrySet();
        return entries instanceof Object2LongSortedMap.FastSortedEntrySet ? ((Object2LongSortedMap.FastSortedEntrySet<K>) entries).fastIterator() : entries.iterator();
    }

    /** A sorted map of nothing: its parts itself, no first nor last key, no comparator. */
    public static class EmptySortedMap<K> extends Object2LongMaps.EmptyMap<K> implements Object2LongSortedMap<K>, java.io.Serializable, Cloneable {
        protected EmptySortedMap() {}

        @Override
        public java.util.Comparator<? super K> comparator() {
            return null;
        }

        @Override
        @SuppressWarnings("unchecked")
        public ObjectSortedSet<Object2LongMap.Entry<K>> object2LongEntrySet() {
            return ObjectSortedSets.EMPTY_SET;
        }

        @Deprecated
        @Override
        @SuppressWarnings("unchecked")
        public ObjectSortedSet<java.util.Map.Entry<K, Long>> entrySet() {
            return ObjectSortedSets.EMPTY_SET;
        }

        @Override
        @SuppressWarnings("unchecked")
        public ObjectSortedSet<K> keySet() {
            return ObjectSortedSets.EMPTY_SET;
        }

        @Override
        @SuppressWarnings("unchecked")
        public Object2LongSortedMap<K> subMap(K from, K to) {
            return EMPTY_MAP;
        }

        @Override
        @SuppressWarnings("unchecked")
        public Object2LongSortedMap<K> headMap(K to) {
            return EMPTY_MAP;
        }

        @Override
        @SuppressWarnings("unchecked")
        public Object2LongSortedMap<K> tailMap(K from) {
            return EMPTY_MAP;
        }

        @Override
        public K firstKey() {
            throw new NoSuchElementException();
        }

        @Override
        public K lastKey() {
            throw new NoSuchElementException();
        }
    }

    @SuppressWarnings("rawtypes")
    public static final EmptySortedMap EMPTY_MAP = new EmptySortedMap();

    @SuppressWarnings("unchecked")
    public static <K> Object2LongSortedMap<K> emptyMap() {
        return EMPTY_MAP;
    }

    /** A sorted map's view that refuses every change: its parts views of the map's, its entries and keys sorted views. */
    public static class UnmodifiableSortedMap<K> extends Object2LongMaps.UnmodifiableMap<K> implements Object2LongSortedMap<K>, java.io.Serializable {
        protected final Object2LongSortedMap<K> sortedMap;

        protected UnmodifiableSortedMap(Object2LongSortedMap<K> m) {
            super(m);
            sortedMap = m;
        }

        @Override
        public java.util.Comparator<? super K> comparator() {
            return sortedMap.comparator();
        }

        @Override
        public ObjectSortedSet<Object2LongMap.Entry<K>> object2LongEntrySet() {
            if (entries == null) entries = ObjectSortedSets.unmodifiable(sortedMap.object2LongEntrySet());
            return (ObjectSortedSet<Object2LongMap.Entry<K>>) entries;
        }

        @Deprecated
        @Override
        @SuppressWarnings({"unchecked", "rawtypes"})
        public ObjectSortedSet<java.util.Map.Entry<K, Long>> entrySet() {
            return (ObjectSortedSet) object2LongEntrySet();
        }

        @Override
        public ObjectSortedSet<K> keySet() {
            if (keys == null) keys = ObjectSortedSets.unmodifiable(sortedMap.keySet());
            return (ObjectSortedSet<K>) keys;
        }

        @Override
        public Object2LongSortedMap<K> subMap(K from, K to) {
            return new UnmodifiableSortedMap<>(sortedMap.subMap(from, to));
        }

        @Override
        public Object2LongSortedMap<K> headMap(K to) {
            return new UnmodifiableSortedMap<>(sortedMap.headMap(to));
        }

        @Override
        public Object2LongSortedMap<K> tailMap(K from) {
            return new UnmodifiableSortedMap<>(sortedMap.tailMap(from));
        }

        @Override
        public K firstKey() {
            return sortedMap.firstKey();
        }

        @Override
        public K lastKey() {
            return sortedMap.lastKey();
        }
    }

    public static <K> Object2LongSortedMap<K> unmodifiable(Object2LongSortedMap<K> m) {
        return new UnmodifiableSortedMap<>(m);
    }
}
