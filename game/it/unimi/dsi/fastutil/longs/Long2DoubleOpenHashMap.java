package it.unimi.dsi.fastutil.longs;

/**
 * The stand-in for fastutil's Long2DoubleOpenHashMap, for what Mekanism's transporters' path finder does with one (put, get,
 * getOrDefault): its keys' values kept in a HashMap, put, get, remove, containsKey, getOrDefault, putIfAbsent, its
 * default return value, size, isEmpty and clear as fastutil's (observed: PrimitiveMapsProbe), none of which depends on its
 * table. What goes through its entries in its table's order (its entries, keys, values, a value looked for, its hash,
 * equality and text, a copy) refuses.
 */
public class Long2DoubleOpenHashMap extends AbstractLong2DoubleMap implements java.io.Serializable, Cloneable, it.unimi.dsi.fastutil.Hash {
    private static final long serialVersionUID = 0L;

    private final java.util.HashMap<Long, Double> held = new java.util.HashMap<>();

    public Long2DoubleOpenHashMap() {}

    public Long2DoubleOpenHashMap(int expected) {
        if (expected < 0) throw new IllegalArgumentException("The expected number of elements must be nonnegative");
    }

    @Override
    public double put(long k, double v) {
        Double old = held.put(Long.valueOf(k), Double.valueOf(v));
        return old == null ? defRetValue : old.doubleValue();
    }

    @Override
    public double get(long k) {
        Double v = held.get(Long.valueOf(k));
        return v == null ? defRetValue : v.doubleValue();
    }

    @Override
    public double remove(long k) {
        Double old = held.remove(Long.valueOf(k));
        return old == null ? defRetValue : old.doubleValue();
    }

    @Override
    public boolean containsKey(long k) {
        return held.containsKey(Long.valueOf(k));
    }

    @Override
    public double getOrDefault(long k, double defaultValue) {
        Double v = held.get(Long.valueOf(k));
        return v == null ? defaultValue : v.doubleValue();
    }

    public double putIfAbsent(long k, double v) {
        Double old = held.get(Long.valueOf(k));
        if (old != null) return old.doubleValue();
        held.put(Long.valueOf(k), Double.valueOf(v));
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
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.longs.Long2DoubleOpenHashMap.containsValue");
    }

    @Override
    public void putAll(java.util.Map<? extends Long, ? extends Double> m) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.longs.Long2DoubleOpenHashMap.putAll");
    }

    @Override
    public boolean containsValue(double v) {
        for (Double held : this.held.values()) if (Double.doubleToLongBits(held.doubleValue()) == Double.doubleToLongBits(v)) return true;
        return false;
    }

    @Override
    public it.unimi.dsi.fastutil.objects.ObjectSet<Long2DoubleMap.Entry> long2DoubleEntrySet() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.longs.Long2DoubleOpenHashMap.long2DoubleEntrySet");
    }

    @Override
    public LongSet keySet() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.longs.Long2DoubleOpenHashMap.keySet");
    }

    @Override
    public it.unimi.dsi.fastutil.doubles.DoubleCollection values() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.longs.Long2DoubleOpenHashMap.values");
    }

    @Override
    public int hashCode() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.longs.Long2DoubleOpenHashMap.hashCode");
    }

    @Override
    public Long2DoubleOpenHashMap clone() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.longs.Long2DoubleOpenHashMap.clone");
    }
}
