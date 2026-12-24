package it.unimi.dsi.fastutil.floats;

import it.unimi.dsi.fastutil.Hash;
import it.unimi.dsi.fastutil.objects.ObjectCollection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** The stand-in for fastutil's Float2ObjectOpenHashMap, asked by its keys: the order its table gives its entries isn't modelled, and going through them refuses. */
public class Float2ObjectOpenHashMap<V> extends AbstractFloat2ObjectMap<V> implements java.io.Serializable, Cloneable, Hash {
    /** By the keys as fastutil tells them apart, their bits (every NaN one, 0 and -0 two), as Float.equals does. */
    private HashMap<Float, V> kept = new HashMap<>();

    public Float2ObjectOpenHashMap(int expected, float f) {
        if (f <= 0 || f >= 1) throw new IllegalArgumentException("Load factor must be greater than 0 and smaller than 1");
        if (expected < 0) throw new IllegalArgumentException("The expected number of elements must be nonnegative");
    }

    public Float2ObjectOpenHashMap(int expected) {
        this(expected, DEFAULT_LOAD_FACTOR);
    }

    public Float2ObjectOpenHashMap() {
        this(DEFAULT_INITIAL_SIZE, DEFAULT_LOAD_FACTOR);
    }

    @Override
    public void putAll(Map<? extends Float, ? extends V> m) {
        super.putAll(m);
    }

    @Override
    public V put(float k, V v) {
        boolean had = kept.containsKey(k);
        V before = kept.put(k, v);
        return had ? before : defRetValue;
    }

    @Override
    public V remove(float k) {
        boolean had = kept.containsKey(k);
        V before = kept.remove(k);
        return had ? before : defRetValue;
    }

    @Override
    public V get(float k) {
        V v = kept.get(k);
        return v != null || kept.containsKey(k) ? v : defRetValue;
    }

    @Override
    public boolean containsKey(float k) {
        return kept.containsKey(k);
    }

    @Override
    public boolean containsValue(Object v) {
        return kept.containsValue(v);
    }

    @Override
    public V getOrDefault(float k, V defaultValue) {
        return kept.containsKey(k) ? kept.get(k) : defaultValue;
    }

    @Override
    public void clear() {
        kept.clear();
    }

    @Override
    public int size() {
        return kept.size();
    }

    @Override
    public boolean isEmpty() {
        return kept.isEmpty();
    }

    @Override
    public FloatSet keySet() {
        throw entries();
    }

    @Override
    public ObjectCollection<V> values() {
        throw entries();
    }

    @Override
    public Set<Map.Entry<Float, V>> entrySet() {
        throw entries();
    }

    @Override
    public Float2ObjectOpenHashMap<V> clone() {
        Float2ObjectOpenHashMap<V> c = new Float2ObjectOpenHashMap<>();
        c.defRetValue = defRetValue;
        c.kept = new HashMap<>(kept);
        return c;
    }

    @Override
    public int hashCode() {
        throw entries();
    }
}
