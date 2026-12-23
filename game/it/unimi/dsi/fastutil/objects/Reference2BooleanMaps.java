package it.unimi.dsi.fastutil.objects;

/** The stand-in for fastutil's Reference2BooleanMaps: a map's entries by their fast iterator, where they have one, and a map of one entry. */
public final class Reference2BooleanMaps {
    private Reference2BooleanMaps() {}

    public static <K> ObjectIterator<Reference2BooleanMap.Entry<K>> fastIterator(Reference2BooleanMap<K> map) {
        ObjectSet<Reference2BooleanMap.Entry<K>> entries = map.reference2BooleanEntrySet();
        return entries instanceof Reference2BooleanMap.FastEntrySet<K> fast ? fast.fastIterator() : entries.iterator();
    }

    public static <K> Reference2BooleanMap<K> singleton(K key, boolean value) {
        return new HorizonOneBoolean<>(key, value);
    }
}
