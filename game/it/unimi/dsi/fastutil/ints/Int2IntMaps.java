package it.unimi.dsi.fastutil.ints;

import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectSet;

/** The stand-in for fastutil's Int2IntMaps: its fast iterator over a map's entries alone. */
public final class Int2IntMaps {
    private Int2IntMaps() {}

    /** The entries' fast iterator where they are a FastEntrySet, else their plain iterator. */
    public static ObjectIterator<Int2IntMap.Entry> fastIterator(Int2IntMap map) {
        ObjectSet<Int2IntMap.Entry> entries = map.int2IntEntrySet();
        return entries instanceof Int2IntMap.FastEntrySet fast ? fast.fastIterator() : entries.iterator();
    }
}
