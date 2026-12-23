package it.unimi.dsi.fastutil.objects;

/** The stand-in for fastutil's Reference2IntMaps: a map's entries by their fast iterator, where they have one. */
public final class Reference2IntMaps {
    private Reference2IntMaps() {}

    public static <K> ObjectIterator<Reference2IntMap.Entry<K>> fastIterator(Reference2IntMap<K> map) {
        ObjectSet<Reference2IntMap.Entry<K>> entries = map.reference2IntEntrySet();
        return entries instanceof Reference2IntMap.FastEntrySet<K> fast ? fast.fastIterator() : entries.iterator();
    }
}
