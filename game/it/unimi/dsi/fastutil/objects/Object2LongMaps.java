package it.unimi.dsi.fastutil.objects;

import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.ToLongFunction;

/**
 * The stand-in for fastutil's Object2LongMaps: a map's entries gone through with one entry object where its entry set
 * can, the empty map, and a map's unmodifiable view, as fastutil's code makes them (read in its bytecode; fastutil is
 * Apache 2.0; observed, Object2LongProbe). Not here: fastIterable, its singletons and synchronized views; the empty map's
 * and a view's values (fastutil's LongSets and LongCollections aren't modelled).
 */
public final class Object2LongMaps {
    private Object2LongMaps() {}

    /** Its entries, one entry object reused if its entry set is a FastEntrySet. */
    public static <K> ObjectIterator<Object2LongMap.Entry<K>> fastIterator(Object2LongMap<K> map) {
        ObjectSet<Object2LongMap.Entry<K>> entries = map.object2LongEntrySet();
        return entries instanceof Object2LongMap.FastEntrySet ? ((Object2LongMap.FastEntrySet<K>) entries).fastIterator() : entries.iterator();
    }

    /** Each of its entries given to the consumer, one entry object reused if its entry set is a FastEntrySet. */
    public static <K> void fastForEach(Object2LongMap<K> map, Consumer<? super Object2LongMap.Entry<K>> consumer) {
        ObjectSet<Object2LongMap.Entry<K>> entries = map.object2LongEntrySet();
        if (entries instanceof Object2LongMap.FastEntrySet) ((Object2LongMap.FastEntrySet<K>) entries).fastForEach(consumer);
        else entries.forEach(consumer);
    }

    /** A map of nothing: changing it refused, equal to any empty map. */
    public static class EmptyMap<K> extends Object2LongFunctions.EmptyFunction<K> implements Object2LongMap<K>, java.io.Serializable, Cloneable {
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
        public void putAll(Map<? extends K, ? extends Long> m) {
            throw new UnsupportedOperationException();
        }

        @Override
        @SuppressWarnings("unchecked")
        public ObjectSet<Object2LongMap.Entry<K>> object2LongEntrySet() {
            return ObjectSets.EMPTY_SET;
        }

        @Override
        @SuppressWarnings("unchecked")
        public ObjectSet<K> keySet() {
            return ObjectSets.EMPTY_SET;
        }

        /** fastutil's LongSets.EMPTY_SET: not modelled. */
        @Override
        public it.unimi.dsi.fastutil.longs.LongCollection values() {
            throw new UnsupportedOperationException("fastutil's LongSets.EMPTY_SET (an empty Object2LongMap's values) isn't modelled (horizon-port-neoforge)");
        }

        @Override
        public void forEach(BiConsumer<? super K, ? super Long> consumer) {}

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
            if (!(o instanceof Map)) return false;
            return ((Map<?, ?>) o).isEmpty();
        }

        @Override
        public String toString() {
            return "{}";
        }
    }

    @SuppressWarnings("rawtypes")
    public static final EmptyMap EMPTY_MAP = new EmptyMap();

    @SuppressWarnings("unchecked")
    public static <K> Object2LongMap<K> emptyMap() {
        return EMPTY_MAP;
    }

    /** A map's view that refuses every change, its entries and keys unmodifiable views of the map's, made once. */
    public static class UnmodifiableMap<K> extends Object2LongFunctions.UnmodifiableFunction<K> implements Object2LongMap<K>, java.io.Serializable {
        protected final Object2LongMap<? extends K> map;
        protected transient ObjectSet<Object2LongMap.Entry<K>> entries;
        protected transient ObjectSet<K> keys;
        protected transient it.unimi.dsi.fastutil.longs.LongCollection values;

        protected UnmodifiableMap(Object2LongMap<? extends K> m) {
            super(m);
            this.map = m;
        }

        @Override
        public boolean containsValue(long v) {
            return map.containsValue(v);
        }

        @Deprecated
        @Override
        @SuppressWarnings("deprecation")
        public boolean containsValue(Object ov) {
            return map.containsValue(ov);
        }

        @Override
        public void putAll(Map<? extends K, ? extends Long> m) {
            throw new UnsupportedOperationException();
        }

        @Override
        @SuppressWarnings({"unchecked", "rawtypes"})
        public ObjectSet<Object2LongMap.Entry<K>> object2LongEntrySet() {
            if (entries == null) entries = ObjectSets.unmodifiable((ObjectSet) map.object2LongEntrySet());
            return entries;
        }

        @Deprecated
        @Override
        @SuppressWarnings({"unchecked", "rawtypes"})
        public ObjectSet<Map.Entry<K, Long>> entrySet() {
            return (ObjectSet) object2LongEntrySet();
        }

        @Override
        public ObjectSet<K> keySet() {
            if (keys == null) keys = ObjectSets.unmodifiable(map.keySet());
            return keys;
        }

        /** fastutil's LongCollections.unmodifiable over the map's values: not modelled. */
        @Override
        public it.unimi.dsi.fastutil.longs.LongCollection values() {
            throw new UnsupportedOperationException("fastutil's LongCollections.unmodifiable (an unmodifiable Object2LongMap's values) isn't modelled (horizon-port-neoforge)");
        }

        @Override
        public boolean isEmpty() {
            return map.isEmpty();
        }

        @Override
        public int hashCode() {
            return map.hashCode();
        }

        @Override
        public boolean equals(Object o) {
            if (o == this) return true;
            return map.equals(o);
        }

        @Override
        public long getOrDefault(Object k, long defaultValue) {
            return map.getOrDefault(k, defaultValue);
        }

        @Override
        @SuppressWarnings({"unchecked", "rawtypes"})
        public void forEach(BiConsumer<? super K, ? super Long> action) {
            ((Object2LongMap) map).forEach(action);
        }

        @Override
        public void replaceAll(BiFunction<? super K, ? super Long, ? extends Long> function) {
            throw new UnsupportedOperationException();
        }

        @Override
        public long putIfAbsent(K key, long value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean remove(Object key, long value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public long replace(K key, long value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean replace(K key, long oldValue, long newValue) {
            throw new UnsupportedOperationException();
        }

        @Override
        public long computeIfAbsent(K key, ToLongFunction<? super K> mappingFunction) {
            throw new UnsupportedOperationException();
        }

        @Override
        public long computeIfAbsent(K key, Object2LongFunction<? super K> mappingFunction) {
            throw new UnsupportedOperationException();
        }

        @Override
        public long computeLongIfPresent(K key, BiFunction<? super K, ? super Long, ? extends Long> remappingFunction) {
            throw new UnsupportedOperationException();
        }

        @Override
        public long computeLong(K key, BiFunction<? super K, ? super Long, ? extends Long> remappingFunction) {
            throw new UnsupportedOperationException();
        }

        @Override
        public long merge(K key, long value, BiFunction<? super Long, ? super Long, ? extends Long> remappingFunction) {
            throw new UnsupportedOperationException();
        }

        @Deprecated
        @Override
        @SuppressWarnings("deprecation")
        public Long getOrDefault(Object key, Long defaultValue) {
            return map.getOrDefault(key, defaultValue);
        }

        @Deprecated
        @Override
        public boolean remove(Object key, Object value) {
            throw new UnsupportedOperationException();
        }

        @Deprecated
        @Override
        public Long replace(K key, Long value) {
            throw new UnsupportedOperationException();
        }

        @Deprecated
        @Override
        public boolean replace(K key, Long oldValue, Long newValue) {
            throw new UnsupportedOperationException();
        }

        @Deprecated
        @Override
        public Long putIfAbsent(K key, Long value) {
            throw new UnsupportedOperationException();
        }

        @Deprecated
        @Override
        public Long computeIfAbsent(K key, java.util.function.Function<? super K, ? extends Long> mappingFunction) {
            throw new UnsupportedOperationException();
        }

        @Deprecated
        @Override
        public Long computeIfPresent(K key, BiFunction<? super K, ? super Long, ? extends Long> remappingFunction) {
            throw new UnsupportedOperationException();
        }

        @Deprecated
        @Override
        public Long compute(K key, BiFunction<? super K, ? super Long, ? extends Long> remappingFunction) {
            throw new UnsupportedOperationException();
        }

        @Deprecated
        @Override
        public Long merge(K key, Long value, BiFunction<? super Long, ? super Long, ? extends Long> remappingFunction) {
            throw new UnsupportedOperationException();
        }
    }

    public static <K> Object2LongMap<K> unmodifiable(Object2LongMap<? extends K> m) {
        return new UnmodifiableMap<>(m);
    }
}
