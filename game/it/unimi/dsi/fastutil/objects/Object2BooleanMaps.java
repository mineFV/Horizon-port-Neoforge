package it.unimi.dsi.fastutil.objects;

/** The stand-in for fastutil's Object2BooleanMaps: a map's entries by their fast iterator, where they have one, and the map of nothing. */
public final class Object2BooleanMaps {
    private Object2BooleanMaps() {}

    public static <K> ObjectIterator<Object2BooleanMap.Entry<K>> fastIterator(Object2BooleanMap<K> map) {
        ObjectSet<Object2BooleanMap.Entry<K>> entries = map.object2BooleanEntrySet();
        return entries instanceof Object2BooleanMap.FastEntrySet<K> fast ? fast.fastIterator() : entries.iterator();
    }

    /** A map of nothing: changing it refused, equal to any empty map. */
    public static class EmptyMap<K> extends Object2BooleanFunctions.EmptyFunction<K> implements Object2BooleanMap<K>, java.io.Serializable, Cloneable {
        protected EmptyMap() {}

        @Override
        public boolean containsValue(boolean v) {
            return false;
        }

        @Deprecated
        @Override
        public Boolean getOrDefault(Object key, Boolean defaultValue) {
            return defaultValue;
        }

        @Override
        public boolean getOrDefault(Object key, boolean defaultValue) {
            return defaultValue;
        }

        @Deprecated
        @Override
        public boolean containsValue(Object ov) {
            return false;
        }

        @Override
        public void putAll(java.util.Map<? extends K, ? extends Boolean> m) {
            throw new UnsupportedOperationException();
        }

        @Override
        @SuppressWarnings("unchecked")
        public ObjectSet<Object2BooleanMap.Entry<K>> object2BooleanEntrySet() {
            return ObjectSets.EMPTY_SET;
        }

        @Override
        @SuppressWarnings("unchecked")
        public ObjectSet<K> keySet() {
            return ObjectSets.EMPTY_SET;
        }

        @Override
        public java.util.Collection<Boolean> values() {
            throw new UnsupportedOperationException("fastutil's BooleanSets.EMPTY_SET (an empty Object2BooleanMap's values) isn't modelled (horizon-port-neoforge)");
        }

        @Override
        public void forEach(java.util.function.BiConsumer<? super K, ? super Boolean> consumer) {}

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
    public static <K> Object2BooleanMap<K> emptyMap() {
        return EMPTY_MAP;
    }
}
