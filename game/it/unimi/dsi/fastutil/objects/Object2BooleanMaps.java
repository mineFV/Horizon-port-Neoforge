package it.unimi.dsi.fastutil.objects;

/** The stand-in for fastutil's Object2BooleanMaps: a map's entries gone through fast where its entry set can (observed). */
public final class Object2BooleanMaps {
    private Object2BooleanMaps() {}

    /** The entry set's fast iterator, one entry object reused, when it is a FastEntrySet; else its iterator. */
    public static <K> ObjectIterator<Object2BooleanMap.Entry<K>> fastIterator(Object2BooleanMap<K> map) {
        ObjectSet<Object2BooleanMap.Entry<K>> entries = map.object2BooleanEntrySet();
        return entries instanceof Object2BooleanMap.FastEntrySet<K> fast ? fast.fastIterator() : entries.iterator();
    }
}
