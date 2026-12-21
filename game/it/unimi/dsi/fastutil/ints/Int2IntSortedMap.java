package it.unimi.dsi.fastutil.ints;

/**
 * The stand-in for fastutil's Int2IntSortedMap: a map of ints to ints in an order, its entries as Int2IntMap gives
 * them (the JDK's SortedMap declares entrySet again). Not here: its parts, its first and last keys as ints, its entries
 * and keys as sorted sets.
 */
public interface Int2IntSortedMap extends Int2IntMap, java.util.SortedMap<Integer, Integer> {
    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    default it.unimi.dsi.fastutil.objects.ObjectSet<java.util.Map.Entry<Integer, Integer>> entrySet() {
        return (it.unimi.dsi.fastutil.objects.ObjectSet) int2IntEntrySet();
    }
}
