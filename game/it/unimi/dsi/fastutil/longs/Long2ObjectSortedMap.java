package it.unimi.dsi.fastutil.longs;

import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import it.unimi.dsi.fastutil.objects.ObjectCollection;
import it.unimi.dsi.fastutil.objects.ObjectSortedSet;

/**
 * The stand-in for fastutil's Long2ObjectSortedMap: its boxed keys and entries as its int ones, as fastutil's defaults
 * give them (observed, SortedMapProbe).
 */
public interface Long2ObjectSortedMap<V> extends Long2ObjectMap<V>, java.util.SortedMap<Long, V> {
    Long2ObjectSortedMap<V> subMap(long fromKey, long toKey);

    Long2ObjectSortedMap<V> headMap(long toKey);

    Long2ObjectSortedMap<V> tailMap(long fromKey);

    long firstLongKey();

    long lastLongKey();

    @Deprecated
    default Long2ObjectSortedMap<V> subMap(Long from, Long to) {
        return subMap(from.longValue(), to.longValue());
    }

    @Deprecated
    default Long2ObjectSortedMap<V> headMap(Long to) {
        return headMap(to.longValue());
    }

    @Deprecated
    default Long2ObjectSortedMap<V> tailMap(Long from) {
        return tailMap(from.longValue());
    }

    @Deprecated
    @Override
    default Long firstKey() {
        return Long.valueOf(firstLongKey());
    }

    @Deprecated
    @Override
    default Long lastKey() {
        return Long.valueOf(lastLongKey());
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Deprecated
    @Override
    default ObjectSortedSet<java.util.Map.Entry<Long, V>> entrySet() {
        return (ObjectSortedSet) long2ObjectEntrySet();
    }

    @Override
    ObjectSortedSet<Long2ObjectMap.Entry<V>> long2ObjectEntrySet();

    @Override
    LongSortedSet keySet();

    @Override
    ObjectCollection<V> values();

    @Override
    LongComparator comparator();

    /** The stand-in for Long2ObjectSortedMap.FastSortedEntrySet. */
    interface FastSortedEntrySet<V> extends ObjectSortedSet<Long2ObjectMap.Entry<V>>, Long2ObjectMap.FastEntrySet<V> {
        @Override
        ObjectBidirectionalIterator<Long2ObjectMap.Entry<V>> fastIterator();

        ObjectBidirectionalIterator<Long2ObjectMap.Entry<V>> fastIterator(Long2ObjectMap.Entry<V> from);
    }
}
