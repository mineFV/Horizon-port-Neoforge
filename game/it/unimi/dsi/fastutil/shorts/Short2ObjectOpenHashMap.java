package it.unimi.dsi.fastutil.shorts;

import it.unimi.dsi.fastutil.Hash;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** The stand-in for fastutil's Short2ObjectOpenHashMap, asked by its keys: the order its table gives its entries isn't modelled, and going through them refuses. */
public class Short2ObjectOpenHashMap<V> extends AbstractShort2ObjectMap<V> implements java.io.Serializable, Cloneable, Hash {
    private HashMap<Short, V> kept = new HashMap<>();

    public Short2ObjectOpenHashMap(int expected, float f) {
        if (f <= 0 || f >= 1) throw new IllegalArgumentException("Load factor must be greater than 0 and smaller than 1");
        if (expected < 0) throw new IllegalArgumentException("The expected number of elements must be nonnegative");
    }

    public Short2ObjectOpenHashMap(int expected) {
        this(expected, DEFAULT_LOAD_FACTOR);
    }

    public Short2ObjectOpenHashMap() {
        this(DEFAULT_INITIAL_SIZE, DEFAULT_LOAD_FACTOR);
    }

    @Override
    public void putAll(Map<? extends Short, ? extends V> m) {
        super.putAll(m);
    }

    @Override
    public V put(short k, V v) {
        boolean had = kept.containsKey((Short) k);
        V before = kept.put(k, v);
        return had ? before : defRetValue;
    }

    @Override
    public V remove(short k) {
        boolean had = kept.containsKey((Short) k);
        V before = kept.remove((Short) k);
        return had ? before : defRetValue;
    }

    @Override
    public V get(short k) {
        V v = kept.get((Short) k);
        return v != null || kept.containsKey((Short) k) ? v : defRetValue;
    }

    @Override
    public boolean containsKey(short k) {
        return kept.containsKey((Short) k);
    }

    @Override
    public boolean containsValue(Object v) {
        return kept.containsValue(v);
    }

    @Override
    public V getOrDefault(short k, V defaultValue) {
        return kept.containsKey((Short) k) ? kept.get((Short) k) : defaultValue;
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
    public Set<Short> keySet() {
        throw entries();
    }

    @Override
    public Collection<V> values() {
        throw entries();
    }

    @Override
    public Set<Map.Entry<Short, V>> entrySet() {
        throw entries();
    }

    @Override
    public Short2ObjectOpenHashMap<V> clone() {
        Short2ObjectOpenHashMap<V> c = new Short2ObjectOpenHashMap<>();
        c.defRetValue = defRetValue;
        c.kept = new HashMap<>(kept);
        return c;
    }

    @Override
    public int hashCode() {
        throw entries();
    }
}
