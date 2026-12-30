package java.util;

import java.io.Serializable;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * The model of java.util.Hashtable: synchronized hash map rejecting null keys and values,
 * backed by an internal LinkedHashMap-free array of buckets (using HashMap internally for simplicity).
 */
public class Hashtable<K, V> extends Dictionary<K, V> implements Map<K, V>, Cloneable, Serializable {
    private HashMap<K, V> store;
    private final float loadFactor;

    public Hashtable(int initialCapacity, float loadFactor) {
        if (initialCapacity < 0) throw new IllegalArgumentException("Illegal Capacity: " + initialCapacity);
        if (loadFactor <= 0 || Float.isNaN(loadFactor)) throw new IllegalArgumentException("Illegal Load: " + loadFactor);
        this.loadFactor = loadFactor;
        this.store = new HashMap<>(Math.max(initialCapacity, 1), loadFactor);
    }

    public Hashtable(int initialCapacity) {
        this(initialCapacity, 0.75f);
    }

    public Hashtable() {
        this(11, 0.75f);
    }

    public Hashtable(Map<? extends K, ? extends V> t) {
        this(Math.max(2 * t.size(), 11), 0.75f);
        putAll(t);
    }

    @Override
    public synchronized int size() { return store.size(); }

    @Override
    public synchronized boolean isEmpty() { return store.isEmpty(); }

    @Override
    public synchronized Enumeration<K> keys() {
        return Collections.enumeration(new ArrayList<>(store.keySet()));
    }

    @Override
    public synchronized Enumeration<V> elements() {
        return Collections.enumeration(new ArrayList<>(store.values()));
    }

    public synchronized boolean contains(Object value) {
        Objects.requireNonNull(value);
        return store.containsValue(value);
    }

    @Override
    public boolean containsValue(Object value) {
        return contains(value);
    }

    @Override
    public synchronized boolean containsKey(Object key) {
        Objects.requireNonNull(key);
        return store.containsKey(key);
    }

    @Override
    public synchronized V get(Object key) {
        Objects.requireNonNull(key);
        return store.get(key);
    }

    protected void rehash() {}

    @Override
    public synchronized V put(K key, V value) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(value);
        return store.put(key, value);
    }

    @Override
    public synchronized V remove(Object key) {
        Objects.requireNonNull(key);
        return store.remove(key);
    }

    @Override
    public synchronized void putAll(Map<? extends K, ? extends V> t) {
        for (Map.Entry<? extends K, ? extends V> e : t.entrySet()) {
            put(e.getKey(), e.getValue());
        }
    }

    @Override
    public synchronized void clear() { store.clear(); }

    @Override
    @SuppressWarnings("unchecked")
    public synchronized Object clone() {
        try {
            Hashtable<K, V> copy = (Hashtable<K, V>) super.clone();
            copy.store = new HashMap<>(store);
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new InternalError(e);
        }
    }

    @Override
    public synchronized String toString() {
        int last = size() - 1;
        if (last < 0) return "{}";
        StringBuilder b = new StringBuilder();
        b.append('{');
        int i = 0;
        for (Map.Entry<K, V> e : store.entrySet()) {
            K k = e.getKey();
            V v = e.getValue();
            b.append(k == this ? "(this Map)" : k).append('=').append(v == this ? "(this Map)" : v);
            if (i++ < last) b.append(", ");
        }
        return b.append('}').toString();
    }

    @Override
    public Set<K> keySet() {
        return Collections.synchronizedSet(store.keySet());
    }

    @Override
    public Set<Map.Entry<K, V>> entrySet() {
        return Collections.synchronizedSet(store.entrySet());
    }

    @Override
    public Collection<V> values() {
        return Collections.synchronizedCollection(store.values());
    }

    @Override
    public synchronized boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof Map<?, ?> m) || m.size() != size()) return false;
        for (Map.Entry<K, V> e : store.entrySet()) {
            if (!e.getValue().equals(m.get(e.getKey()))) return false;
        }
        return true;
    }

    @Override
    public synchronized int hashCode() {
        int h = 0;
        for (Map.Entry<K, V> e : store.entrySet()) {
            h += e.getKey().hashCode() ^ e.getValue().hashCode();
        }
        return h;
    }

    @Override
    public synchronized V getOrDefault(Object key, V defaultValue) {
        V v = get(key);
        return v != null ? v : defaultValue;
    }

    @Override
    public synchronized void forEach(BiConsumer<? super K, ? super V> action) {
        Objects.requireNonNull(action);
        store.forEach(action);
    }

    @Override
    public synchronized void replaceAll(BiFunction<? super K, ? super V, ? extends V> function) {
        Objects.requireNonNull(function);
        for (Map.Entry<K, V> e : store.entrySet()) {
            e.setValue(Objects.requireNonNull(function.apply(e.getKey(), e.getValue())));
        }
    }

    @Override
    public synchronized V putIfAbsent(K key, V value) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(value);
        return store.putIfAbsent(key, value);
    }

    @Override
    public synchronized boolean remove(Object key, Object value) {
        Objects.requireNonNull(key);
        if (value == null) return false;
        return store.remove(key, value);
    }

    @Override
    public synchronized boolean replace(K key, V oldValue, V newValue) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(oldValue);
        Objects.requireNonNull(newValue);
        return store.replace(key, oldValue, newValue);
    }

    @Override
    public synchronized V replace(K key, V value) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(value);
        return store.replace(key, value);
    }

    @Override
    public synchronized V computeIfAbsent(K key, Function<? super K, ? extends V> mappingFunction) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(mappingFunction);
        V v = store.get(key);
        if (v == null) {
            v = mappingFunction.apply(key);
            if (v != null) store.put(key, v);
        }
        return v;
    }

    @Override
    public synchronized V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(remappingFunction);
        V old = store.get(key);
        if (old == null) return null;
        V nw = remappingFunction.apply(key, old);
        if (nw != null) store.put(key, nw);
        else store.remove(key);
        return nw;
    }

    @Override
    public synchronized V compute(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(remappingFunction);
        V old = store.get(key);
        V nw = remappingFunction.apply(key, old);
        if (nw != null) store.put(key, nw);
        else store.remove(key);
        return nw;
    }

    @Override
    public synchronized V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(value);
        Objects.requireNonNull(remappingFunction);
        V old = store.get(key);
        V nw = old == null ? value : remappingFunction.apply(old, value);
        if (nw != null) store.put(key, nw);
        else store.remove(key);
        return nw;
    }
}
