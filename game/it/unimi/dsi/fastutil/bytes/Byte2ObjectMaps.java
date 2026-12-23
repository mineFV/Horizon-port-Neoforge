package it.unimi.dsi.fastutil.bytes;

/**
 * The stand-in for fastutil's Byte2ObjectMaps: a map's fast iterator and the empty map (its other helpers aren't here
 * yet). The empty map read in fastutil's bytecode (Apache 2.0) and observed against fastutil (SortedMapProbe, "byte map
 * empty"); its key set, ByteSets' empty set, isn't modelled.
 */
public final class Byte2ObjectMaps {
    private Byte2ObjectMaps() {}

    @SuppressWarnings("rawtypes")
    public static final EmptyMap EMPTY_MAP = new EmptyMap();

    /** Observed: the entries' fast iterator when they have one, else their iterator. */
    public static <V> it.unimi.dsi.fastutil.objects.ObjectIterator<Byte2ObjectMap.Entry<V>> fastIterator(Byte2ObjectMap<V> map) {
        it.unimi.dsi.fastutil.objects.ObjectSet<Byte2ObjectMap.Entry<V>> entries = map.byte2ObjectEntrySet();
        return entries instanceof Byte2ObjectMap.FastEntrySet<V> f ? f.fastIterator() : entries.iterator();
    }

    /** The one empty map, of every value type. */
    @SuppressWarnings("unchecked")
    public static <V> Byte2ObjectMap<V> emptyMap() {
        return EMPTY_MAP;
    }

    /** An empty map that can't be changed: putting throws, its views are the empty sets. */
    public static class EmptyMap<V> extends Byte2ObjectFunctions.EmptyFunction<V> implements Byte2ObjectMap<V>, java.io.Serializable, Cloneable {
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
        public V getOrDefault(byte key, V defaultValue) {
            return defaultValue;
        }

        @Override
        public void putAll(java.util.Map<? extends Byte, ? extends V> m) {
            throw new UnsupportedOperationException();
        }

        @Override
        @SuppressWarnings("unchecked")
        public it.unimi.dsi.fastutil.objects.ObjectSet<Byte2ObjectMap.Entry<V>> byte2ObjectEntrySet() {
            return it.unimi.dsi.fastutil.objects.ObjectSets.EMPTY_SET;
        }

        /** fastutil's is ByteSets' empty set, which isn't modelled. */
        @Override
        public ByteSet keySet() {
            throw new UnsupportedOperationException("fastutil's ByteSets.EMPTY_SET isn't modelled (horizon-port-neoforge)");
        }

        @Override
        @SuppressWarnings("unchecked")
        public it.unimi.dsi.fastutil.objects.ObjectCollection<V> values() {
            return it.unimi.dsi.fastutil.objects.ObjectSets.EMPTY_SET;
        }

        @Override
        public void forEach(java.util.function.BiConsumer<? super Byte, ? super V> consumer) {}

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
