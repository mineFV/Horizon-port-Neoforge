package it.unimi.dsi.fastutil.bytes;

import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectSet;

/** The stand-in for fastutil's Byte2IntMaps: a map's entries by their fast iterator, where they have one. */
public final class Byte2IntMaps {
    private Byte2IntMaps() {}

    public static ObjectIterator<Byte2IntMap.Entry> fastIterator(Byte2IntMap map) {
        ObjectSet<Byte2IntMap.Entry> entries = map.byte2IntEntrySet();
        return entries instanceof Byte2IntMap.FastEntrySet fast ? fast.fastIterator() : entries.iterator();
    }
}
