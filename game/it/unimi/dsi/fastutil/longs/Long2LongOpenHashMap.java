package it.unimi.dsi.fastutil.longs;

/**
 * The stand-in for fastutil's Long2LongOpenHashMap, for what Mekanism's transporters' path finder does with one (put, get,
 * getOrDefault): its keys' values kept in a HashMap, put, get, remove, containsKey, getOrDefault, putIfAbsent, its
 * default return value, size, isEmpty and clear as fastutil's (observed: PrimitiveMapsProbe), none of which depends on its
 * table. What goes through its entries in its table's order (its entries, keys, values, a value looked for, its hash,
 * equality and text, a copy) refuses.
 */
public class Long2LongOpenHashMap extends AbstractLong2LongMap implements java.io.Serializable, Cloneable, it.unimi.dsi.fastutil.Hash {
    private static final long serialVersionUID = 0L;

    private final java.util.HashMap<Long, Long> held = new java.util.HashMap<>();

    public Long2LongOpenHashMap() {}

    public Long2LongOpenHashMap(int expected) {
        if (expected < 0) throw new IllegalArgumentException("The expected number of elements must be nonnegative");
    }

    @Override
    public long put(long k, long v) {
        Long old = held.put(Long.valueOf(k), Long.valueOf(v));
        return old == null ? defRetValue : old.longValue();
    }

    @Override
    public long get(long k) {
        Long v = held.get(Long.valueOf(k));
        return v == null ? defRetValue : v.longValue();
    }

    @Override
    public long remove(long k) {
        Long old = held.remove(Long.valueOf(k));
        return old == null ? defRetValue : old.longValue();
    }

    @Override
    public boolean containsKey(long k) {
        return held.containsKey(Long.valueOf(k));
    }

    @Override
    public long getOrDefault(long k, long defaultValue) {
        Long v = held.get(Long.valueOf(k));
        return v == null ? defaultValue : v.longValue();
    }

    public long putIfAbsent(long k, long v) {
        Long old = held.get(Long.valueOf(k));
        if (old != null) return old.longValue();
        held.put(Long.valueOf(k), Long.valueOf(v));
        return defRetValue;
    }

    @Override
    public int size() {
        return held.size();
    }

    @Override
    public boolean isEmpty() {
        return held.isEmpty();
    }

    @Override
    public void clear() {
        held.clear();
    }

    @Override
    public boolean containsValue(Object v) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap.containsValue");
    }

    @Override
    public void putAll(java.util.Map<? extends Long, ? extends Long> m) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap.putAll");
    }

    @Override
    public java.util.Set<java.util.Map.Entry<Long, Long>> entrySet() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap.entrySet");
    }

    @Override
    public java.util.Set<Long> keySet() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap.keySet");
    }

    @Override
    public java.util.Collection<Long> values() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap.values");
    }

    @Override
    public int hashCode() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap.hashCode");
    }

    @Override
    public Long2LongOpenHashMap clone() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap.clone");
    }
}
