package it.unimi.dsi.fastutil.longs;

/**
 * The stand-in for fastutil's Long2ObjectMaps: a map's fast iterator and the empty map (its other helpers aren't here
 * yet). The empty map read in fastutil's bytecode (Apache 2.0) and observed against fastutil (SortedMapProbe, "long map
 * empty"); its key set, LongSets' empty set, isn't modelled.
 */
public final class Long2ObjectMaps {
    private Long2ObjectMaps() {}

    @SuppressWarnings("rawtypes")
    public static final EmptyMap EMPTY_MAP = new EmptyMap();

    /** Observed: the entries' fast iterator when they have one, else their iterator. */
    public static <V> it.unimi.dsi.fastutil.objects.ObjectIterator<Long2ObjectMap.Entry<V>> fastIterator(Long2ObjectMap<V> map) {
        it.unimi.dsi.fastutil.objects.ObjectSet<Long2ObjectMap.Entry<V>> entries = map.long2ObjectEntrySet();
        return entries instanceof Long2ObjectMap.FastEntrySet<V> f ? f.fastIterator() : entries.iterator();
    }

    /** The one empty map, of every value type. */
    @SuppressWarnings("unchecked")
    public static <V> Long2ObjectMap<V> emptyMap() {
        return EMPTY_MAP;
    }

    /** An empty map that can't be changed: putting throws, its views are the empty sets. */
    public static class EmptyMap<V> extends Long2ObjectFunctions.EmptyFunction<V> implements Long2ObjectMap<V>, java.io.Serializable, Cloneable {
        protected EmptyMap() {}

        @Override
        public boolean containsValue(Object v) {
            return false;
        }

        @Override
        public V getOrDefault(Object key, V defaultValue) {
            return defaultValue;
        }

        @Override
        public V getOrDefault(long key, V defaultValue) {
            return defaultValue;
        }

        @Override
        public void putAll(java.util.Map<? extends Long, ? extends V> m) {
            throw new UnsupportedOperationException();
        }

        @Override
        @SuppressWarnings("unchecked")
        public it.unimi.dsi.fastutil.objects.ObjectSet<Long2ObjectMap.Entry<V>> long2ObjectEntrySet() {
            return it.unimi.dsi.fastutil.objects.ObjectSets.EMPTY_SET;
        }

        /** fastutil's is LongSets' empty set, which isn't modelled. */
        @Override
        public LongSet keySet() {
            throw new UnsupportedOperationException("fastutil's LongSets.EMPTY_SET isn't modelled (horizon-port-neoforge)");
        }

        @Override
        @SuppressWarnings("unchecked")
        public it.unimi.dsi.fastutil.objects.ObjectCollection<V> values() {
            return it.unimi.dsi.fastutil.objects.ObjectSets.EMPTY_SET;
        }

        @Override
        public void forEach(java.util.function.BiConsumer<? super Long, ? super V> consumer) {}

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
}
