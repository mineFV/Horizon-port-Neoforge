package it.unimi.dsi.fastutil.ints;

import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import it.unimi.dsi.fastutil.objects.ObjectCollection;
import it.unimi.dsi.fastutil.objects.ObjectSortedSet;

/**
 * The stand-in for fastutil's Int2ObjectSortedMap: its boxed keys and entries as its int ones, as fastutil's defaults
 * give them (observed, SortedMapProbe).
 */
public interface Int2ObjectSortedMap<V> extends Int2ObjectMap<V>, java.util.SortedMap<Integer, V> {
    Int2ObjectSortedMap<V> subMap(int fromKey, int toKey);

    Int2ObjectSortedMap<V> headMap(int toKey);

    Int2ObjectSortedMap<V> tailMap(int fromKey);

    int firstIntKey();

    int lastIntKey();

    @Deprecated
    default Int2ObjectSortedMap<V> subMap(Integer from, Integer to) {
        return subMap(from.intValue(), to.intValue());
    }

    @Deprecated
    default Int2ObjectSortedMap<V> headMap(Integer to) {
        return headMap(to.intValue());
    }

    @Deprecated
    default Int2ObjectSortedMap<V> tailMap(Integer from) {
        return tailMap(from.intValue());
    }

    @Deprecated
    @Override
    default Integer firstKey() {
        return Integer.valueOf(firstIntKey());
    }

    @Deprecated
    @Override
    default Integer lastKey() {
        return Integer.valueOf(lastIntKey());
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Deprecated
    @Override
    default ObjectSortedSet<java.util.Map.Entry<Integer, V>> entrySet() {
        return (ObjectSortedSet) int2ObjectEntrySet();
    }

    @Override
    ObjectSortedSet<Int2ObjectMap.Entry<V>> int2ObjectEntrySet();

    @Override
    IntSortedSet keySet();

    @Override
    ObjectCollection<V> values();

    @Override
    IntComparator comparator();

    /** The stand-in for Int2ObjectSortedMap.FastSortedEntrySet. */
    interface FastSortedEntrySet<V> extends ObjectSortedSet<Int2ObjectMap.Entry<V>>, Int2ObjectMap.FastEntrySet<V> {
        @Override
        ObjectBidirectionalIterator<Int2ObjectMap.Entry<V>> fastIterator();

        ObjectBidirectionalIterator<Int2ObjectMap.Entry<V>> fastIterator(Int2ObjectMap.Entry<V> from);
    }
}
