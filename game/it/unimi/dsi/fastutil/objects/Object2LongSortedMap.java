package it.unimi.dsi.fastutil.objects;

/**
 * The stand-in for fastutil's Object2LongSortedMap: a sorted map to longs, its entries and keys as sorted sets, its
 * parts as maps of their own (fastutil's interface, read in its bytecode; fastutil is Apache 2.0).
 */
public interface Object2LongSortedMap<K> extends Object2LongMap<K>, java.util.SortedMap<K, Long> {
    // The JDK's SortedMap declares these (the model's doesn't): no @Override, for both to compile.
    Object2LongSortedMap<K> subMap(K fromKey, K toKey);

    Object2LongSortedMap<K> headMap(K toKey);

    Object2LongSortedMap<K> tailMap(K fromKey);

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    default ObjectSortedSet<java.util.Map.Entry<K, Long>> entrySet() {
        return (ObjectSortedSet) object2LongEntrySet();
    }

    @Override
    ObjectSortedSet<Object2LongMap.Entry<K>> object2LongEntrySet();

    @Override
    ObjectSortedSet<K> keySet();

    @Override
    it.unimi.dsi.fastutil.longs.LongCollection values();

    @Override
    java.util.Comparator<? super K> comparator();

    /** The stand-in for Object2LongSortedMap.FastSortedEntrySet: its entries gone through with one entry object, either way. */
    interface FastSortedEntrySet<K> extends ObjectSortedSet<Object2LongMap.Entry<K>>, Object2LongMap.FastEntrySet<K> {
        @Override
        ObjectBidirectionalIterator<Object2LongMap.Entry<K>> fastIterator();

        ObjectBidirectionalIterator<Object2LongMap.Entry<K>> fastIterator(Object2LongMap.Entry<K> from);
    }
}
