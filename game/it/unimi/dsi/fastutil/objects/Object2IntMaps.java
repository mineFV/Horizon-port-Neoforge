package it.unimi.dsi.fastutil.objects;

import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.ToIntFunction;

/**
 * The stand-in for fastutil's Object2IntMaps: a map's entries gone through with one entry object where its entry set
 * can, the empty map, and a map's unmodifiable view, as fastutil's code makes them (read in its bytecode; fastutil is
 * Apache 2.0; observed, Object2IntProbe). Not here: fastIterable, its singletons and synchronized views; the empty map's
 * and a view's values (fastutil's IntSets and IntCollections aren't modelled).
 */
public final class Object2IntMaps {
    /** What Mekanism's mappings for ProjectE alone ask, a mod that isn't there. */
    public static <K> Object2IntMap<K> singleton(K key, int value) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2IntMaps.singleton");
    }

    private Object2IntMaps() {}

    /** Its entries, one entry object reused if its entry set is a FastEntrySet. */
    public static <K> ObjectIterator<Object2IntMap.Entry<K>> fastIterator(Object2IntMap<K> map) {
        ObjectSet<Object2IntMap.Entry<K>> entries = map.object2IntEntrySet();
        return entries instanceof Object2IntMap.FastEntrySet ? ((Object2IntMap.FastEntrySet<K>) entries).fastIterator() : entries.iterator();
    }

    /** Each of its entries given to the consumer, one entry object reused if its entry set is a FastEntrySet. */
    public static <K> void fastForEach(Object2IntMap<K> map, Consumer<? super Object2IntMap.Entry<K>> consumer) {
        ObjectSet<Object2IntMap.Entry<K>> entries = map.object2IntEntrySet();
        if (entries instanceof Object2IntMap.FastEntrySet) ((Object2IntMap.FastEntrySet<K>) entries).fastForEach(consumer);
        else entries.forEach(consumer);
    }

    /** A map of nothing: changing it refused, equal to any empty map. */
    public static class EmptyMap<K> extends Object2IntFunctions.EmptyFunction<K> implements Object2IntMap<K>, java.io.Serializable, Cloneable {
        protected EmptyMap() {}

        @Override
        public boolean containsValue(int v) {
            return false;
        }

        @Deprecated
        @Override
        public Integer getOrDefault(Object key, Integer defaultValue) {
            return defaultValue;
        }

        @Override
        public int getOrDefault(Object key, int defaultValue) {
            return defaultValue;
        }

        @Deprecated
        @Override
        public boolean containsValue(Object ov) {
            return false;
        }

        @Override
        public void putAll(Map<? extends K, ? extends Integer> m) {
            throw new UnsupportedOperationException();
        }

        @Override
        @SuppressWarnings("unchecked")
        public ObjectSet<Object2IntMap.Entry<K>> object2IntEntrySet() {
            return ObjectSets.EMPTY_SET;
        }

        @Override
        @SuppressWarnings("unchecked")
        public ObjectSet<K> keySet() {
            return ObjectSets.EMPTY_SET;
        }

        /** fastutil's IntSets.EMPTY_SET: not modelled. */
        @Override
        public it.unimi.dsi.fastutil.ints.IntCollection values() {
            throw new UnsupportedOperationException("fastutil's IntSets.EMPTY_SET (an empty Object2IntMap's values) isn't modelled (horizon-port-neoforge)");
        }

        @Override
        public void forEach(BiConsumer<? super K, ? super Integer> consumer) {}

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
    public static <K> Object2IntMap<K> emptyMap() {
        return EMPTY_MAP;
    }

    /** A map's view that refuses every change, its entries and keys unmodifiable views of the map's, made once. */
    public static class UnmodifiableMap<K> extends Object2IntFunctions.UnmodifiableFunction<K> implements Object2IntMap<K>, java.io.Serializable {
        protected final Object2IntMap<? extends K> map;
        protected transient ObjectSet<Object2IntMap.Entry<K>> entries;
        protected transient ObjectSet<K> keys;
        protected transient it.unimi.dsi.fastutil.ints.IntCollection values;

        protected UnmodifiableMap(Object2IntMap<? extends K> m) {
            super(m);
            this.map = m;
        }

        @Override
        public boolean containsValue(int v) {
            return map.containsValue(v);
        }

        @Deprecated
        @Override
        @SuppressWarnings("deprecation")
        public boolean containsValue(Object ov) {
            return map.containsValue(ov);
        }

        @Override
        public void putAll(Map<? extends K, ? extends Integer> m) {
            throw new UnsupportedOperationException();
        }

        @Override
        @SuppressWarnings({"unchecked", "rawtypes"})
        public ObjectSet<Object2IntMap.Entry<K>> object2IntEntrySet() {
            if (entries == null) entries = ObjectSets.unmodifiable((ObjectSet) map.object2IntEntrySet());
            return entries;
        }

        @Deprecated
        @Override
        @SuppressWarnings({"unchecked", "rawtypes"})
        public ObjectSet<Map.Entry<K, Integer>> entrySet() {
            return (ObjectSet) object2IntEntrySet();
        }

        @Override
        public ObjectSet<K> keySet() {
            if (keys == null) keys = ObjectSets.unmodifiable(map.keySet());
            return keys;
        }

        /** fastutil's IntCollections.unmodifiable over the map's values: not modelled. */
        @Override
        public it.unimi.dsi.fastutil.ints.IntCollection values() {
            throw new UnsupportedOperationException("fastutil's IntCollections.unmodifiable (an unmodifiable Object2IntMap's values) isn't modelled (horizon-port-neoforge)");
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
        public int getOrDefault(Object k, int defaultValue) {
            return map.getOrDefault(k, defaultValue);
        }

        @Override
        @SuppressWarnings({"unchecked", "rawtypes"})
        public void forEach(BiConsumer<? super K, ? super Integer> action) {
            ((Object2IntMap) map).forEach(action);
        }

        @Override
        public void replaceAll(BiFunction<? super K, ? super Integer, ? extends Integer> function) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int putIfAbsent(K key, int value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean remove(Object key, int value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int replace(K key, int value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean replace(K key, int oldValue, int newValue) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int computeIfAbsent(K key, ToIntFunction<? super K> mappingFunction) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int computeIfAbsent(K key, Object2IntFunction<? super K> mappingFunction) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int computeIntIfPresent(K key, BiFunction<? super K, ? super Integer, ? extends Integer> remappingFunction) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int computeInt(K key, BiFunction<? super K, ? super Integer, ? extends Integer> remappingFunction) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int merge(K key, int value, BiFunction<? super Integer, ? super Integer, ? extends Integer> remappingFunction) {
            throw new UnsupportedOperationException();
        }

        @Deprecated
        @Override
        @SuppressWarnings("deprecation")
        public Integer getOrDefault(Object key, Integer defaultValue) {
            return map.getOrDefault(key, defaultValue);
        }

        @Deprecated
        @Override
        public boolean remove(Object key, Object value) {
            throw new UnsupportedOperationException();
        }

        @Deprecated
        @Override
        public Integer replace(K key, Integer value) {
            throw new UnsupportedOperationException();
        }

        @Deprecated
        @Override
        public boolean replace(K key, Integer oldValue, Integer newValue) {
            throw new UnsupportedOperationException();
        }

        @Deprecated
        @Override
        public Integer putIfAbsent(K key, Integer value) {
            throw new UnsupportedOperationException();
        }

        @Deprecated
        @Override
        public Integer computeIfAbsent(K key, java.util.function.Function<? super K, ? extends Integer> mappingFunction) {
            throw new UnsupportedOperationException();
        }

        @Deprecated
        @Override
        public Integer computeIfPresent(K key, BiFunction<? super K, ? super Integer, ? extends Integer> remappingFunction) {
            throw new UnsupportedOperationException();
        }

        @Deprecated
        @Override
        public Integer compute(K key, BiFunction<? super K, ? super Integer, ? extends Integer> remappingFunction) {
            throw new UnsupportedOperationException();
        }

        @Deprecated
        @Override
        public Integer merge(K key, Integer value, BiFunction<? super Integer, ? super Integer, ? extends Integer> remappingFunction) {
            throw new UnsupportedOperationException();
        }
    }

    public static <K> Object2IntMap<K> unmodifiable(Object2IntMap<? extends K> m) {
        return new UnmodifiableMap<>(m);
    }
}
