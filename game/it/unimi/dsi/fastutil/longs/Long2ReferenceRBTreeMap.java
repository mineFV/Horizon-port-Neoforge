package it.unimi.dsi.fastutil.longs;

/**
 * The stand-in for fastutil's Long2ReferenceRBTreeMap: a map of longs to values by identity, sorted by key. What a mod
 * uses of it works, its order unseen: made empty, get, put, remove, containsKey, size, isEmpty, clear, and
 * Long2ReferenceMap's defaults over them (computeIfAbsent: Mekanism's transporters keep their fallback capabilities so),
 * observed against fastutil (FastutilProbe). Its order (entries, keys, values, the first and last keys, sorted views),
 * its other constructors and its copy refuse: not modelled.
 */
public class Long2ReferenceRBTreeMap<V> extends AbstractLong2ReferenceSortedMap<V> implements java.io.Serializable, Cloneable {
    /** The entries, by key: nothing here shows their order. */
    private final java.util.HashMap<Long, V> entries = new java.util.HashMap<>();

    public Long2ReferenceRBTreeMap() {}

    @Override
    public V put(long key, V value) {
        if (!entries.containsKey(key)) {
            entries.put(key, value);
            return defRetValue;
        }
        return entries.put(key, value);
    }

    @Override
    public V remove(long key) {
        if (!entries.containsKey(key)) return defRetValue;
        return entries.remove(key);
    }

    @Override
    public boolean containsValue(Object value) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.longs.Long2ReferenceRBTreeMap.containsValue");
    }

    @Override
    public void clear() {
        entries.clear();
    }

    @Override
    public boolean containsKey(long key) {
        return entries.containsKey(key);
    }

    @Override
    public int size() {
        return entries.size();
    }

    @Override
    public boolean isEmpty() {
        return entries.isEmpty();
    }

    @Override
    public V get(long key) {
        return entries.containsKey(key) ? entries.get(key) : defRetValue;
    }

    public long firstLongKey() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.longs.Long2ReferenceRBTreeMap.firstLongKey");
    }

    public long lastLongKey() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.longs.Long2ReferenceRBTreeMap.lastLongKey");
    }

    @Override
    public java.util.Set<java.util.Map.Entry<Long, V>> entrySet() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.longs.Long2ReferenceRBTreeMap.entrySet");
    }

    @Override
    public java.util.Set<Long> keySet() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.longs.Long2ReferenceRBTreeMap.keySet");
    }

    @Override
    public java.util.Collection<V> values() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.longs.Long2ReferenceRBTreeMap.values");
    }

    @Override
    public void putAll(java.util.Map<? extends Long, ? extends V> m) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.longs.Long2ReferenceRBTreeMap.putAll");
    }

    @Override
    public java.util.Comparator<? super Long> comparator() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.longs.Long2ReferenceRBTreeMap.comparator");
    }

    @Override
    public Long firstKey() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.longs.Long2ReferenceRBTreeMap.firstKey");
    }

    @Override
    public Long lastKey() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.longs.Long2ReferenceRBTreeMap.lastKey");
    }

    // The model's SortedMap doesn't have these three, the JDK's does (the tests compile the stand-ins against both): no
    // @Override.

    public Long2ReferenceSortedMap<V> subMap(Long from, Long to) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.longs.Long2ReferenceRBTreeMap.subMap");
    }

    public Long2ReferenceSortedMap<V> headMap(Long to) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.longs.Long2ReferenceRBTreeMap.headMap");
    }

    public Long2ReferenceSortedMap<V> tailMap(Long from) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.longs.Long2ReferenceRBTreeMap.tailMap");
    }
}
