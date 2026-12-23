package it.unimi.dsi.fastutil.objects;

/** The stand-in for fastutil's Reference2LongMaps: a map's entries by their fast iterator, where they have one, and the map of nothing. */
public final class Reference2LongMaps {
    private Reference2LongMaps() {}

    public static <K> ObjectIterator<Reference2LongMap.Entry<K>> fastIterator(Reference2LongMap<K> map) {
        ObjectSet<Reference2LongMap.Entry<K>> entries = map.reference2LongEntrySet();
        return entries instanceof Reference2LongMap.FastEntrySet<K> fast ? fast.fastIterator() : entries.iterator();
    }

    /** A map of nothing: changing it refused, equal to any empty map. */
    public static class EmptyMap<K> extends Reference2LongFunctions.EmptyFunction<K> implements Reference2LongMap<K>, java.io.Serializable, Cloneable {
        protected EmptyMap() {}

        @Override
        public boolean containsValue(long v) {
            return false;
        }

        @Deprecated
        @Override
        public Long getOrDefault(Object key, Long defaultValue) {
            return defaultValue;
        }

        @Override
        public long getOrDefault(Object key, long defaultValue) {
            return defaultValue;
        }

        @Deprecated
        @Override
        public boolean containsValue(Object ov) {
            return false;
        }

        @Override
        public void putAll(java.util.Map<? extends K, ? extends Long> m) {
            throw new UnsupportedOperationException();
        }

        @Override
        @SuppressWarnings("unchecked")
        public ObjectSet<Reference2LongMap.Entry<K>> reference2LongEntrySet() {
            return ObjectSets.EMPTY_SET;
        }

        @Override
        @SuppressWarnings("unchecked")
        public ReferenceSet<K> keySet() {
            return ReferenceSets.EMPTY_SET;
        }

        /** fastutil's LongSets.EMPTY_SET: not modelled. */
        @Override
        public it.unimi.dsi.fastutil.longs.LongCollection values() {
            throw new UnsupportedOperationException("fastutil's LongSets.EMPTY_SET (an empty Reference2LongMap's values) isn't modelled (horizon-port-neoforge)");
        }

        @Override
        public void forEach(java.util.function.BiConsumer<? super K, ? super Long> consumer) {}

        @Override
        public Object clone() {
            return EMPTY_MAP;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public int hashCode() {
            return 0;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof java.util.Map)) return false;
            return ((java.util.Map<?, ?>) o).isEmpty();
        }

        @Override
        public String toString() {
            return "{}";
        }
    }

    @SuppressWarnings("rawtypes")
    public static final EmptyMap EMPTY_MAP = new EmptyMap();

    @SuppressWarnings("unchecked")
    public static <K> Reference2LongMap<K> emptyMap() {
        return EMPTY_MAP;
    }
}
