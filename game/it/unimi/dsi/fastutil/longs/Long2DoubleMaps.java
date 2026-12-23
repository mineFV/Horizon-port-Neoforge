package it.unimi.dsi.fastutil.longs;

import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectSet;

/** The stand-in for fastutil's Long2DoubleMaps: a map's entries by their fast iterator, where they have one. */
public final class Long2DoubleMaps {
    private Long2DoubleMaps() {}

    public static ObjectIterator<Long2DoubleMap.Entry> fastIterator(Long2DoubleMap map) {
        ObjectSet<Long2DoubleMap.Entry> entries = map.long2DoubleEntrySet();
        return entries instanceof Long2DoubleMap.FastEntrySet fast ? fast.fastIterator() : entries.iterator();
    }
}
