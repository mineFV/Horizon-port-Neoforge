package it.unimi.dsi.fastutil.objects;

/**
 * The stand-in for fastutil's Object2IntSortedMap: a sorted map to ints, its entries and keys as sorted sets, its
 * parts as maps of their own (fastutil's interface, read in its bytecode; fastutil is Apache 2.0).
 */
public interface Object2IntSortedMap<K> extends Object2IntMap<K>, java.util.SortedMap<K, Integer> {
    // The JDK's SortedMap declares these (the model's doesn't): no @Override, for both to compile.
    Object2IntSortedMap<K> subMap(K fromKey, K toKey);

    Object2IntSortedMap<K> headMap(K toKey);

    Object2IntSortedMap<K> tailMap(K fromKey);

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    default ObjectSortedSet<java.util.Map.Entry<K, Integer>> entrySet() {
        return (ObjectSortedSet) object2IntEntrySet();
    }

    @Override
    ObjectSortedSet<Object2IntMap.Entry<K>> object2IntEntrySet();

    @Override
    ObjectSortedSet<K> keySet();

    @Override
    it.unimi.dsi.fastutil.ints.IntCollection values();

    @Override
    java.util.Comparator<? super K> comparator();

    /** The stand-in for Object2IntSortedMap.FastSortedEntrySet: its entries gone through with one entry object, either way. */
    interface FastSortedEntrySet<K> extends ObjectSortedSet<Object2IntMap.Entry<K>>, Object2IntMap.FastEntrySet<K> {
        @Override
        ObjectBidirectionalIterator<Object2IntMap.Entry<K>> fastIterator();

        ObjectBidirectionalIterator<Object2IntMap.Entry<K>> fastIterator(Object2IntMap.Entry<K> from);
    }
}
