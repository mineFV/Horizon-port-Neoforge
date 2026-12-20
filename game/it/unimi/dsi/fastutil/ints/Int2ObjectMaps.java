package it.unimi.dsi.fastutil.ints;

/** The stand-in for fastutil's Int2ObjectMaps: a map's fast iterator (its other helpers aren't here yet). */
public final class Int2ObjectMaps {
    private Int2ObjectMaps() {}

    /** Observed: the entries' fast iterator when they have one, else their iterator. */
    public static <V> it.unimi.dsi.fastutil.objects.ObjectIterator<Int2ObjectMap.Entry<V>> fastIterator(Int2ObjectMap<V> map) {
        it.unimi.dsi.fastutil.objects.ObjectSet<Int2ObjectMap.Entry<V>> entries = map.int2ObjectEntrySet();
        return entries instanceof Int2ObjectMap.FastEntrySet<V> f ? f.fastIterator() : entries.iterator();
    }
}
