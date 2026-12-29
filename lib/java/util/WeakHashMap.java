package java.util;

/**
 * The model of java.util.WeakHashMap: the collector never clears an entry (Reference), which is one of the runs the JDK allows. The
 * order its entries come in isn't a HashMap's, and isn't modelled: going through more than one refuses.
 */
public class WeakHashMap<K, V> extends AbstractMap<K, V> implements Map<K, V> {
    private final HashMap<K, V> kept;

    public WeakHashMap() {
        kept = new HashMap<>();
    }

    public WeakHashMap(int initialCapacity) {
        kept = new HashMap<>(initialCapacity);
    }

    public WeakHashMap(int initialCapacity, float loadFactor) {
        kept = new HashMap<>(initialCapacity, loadFactor);
    }

    public WeakHashMap(Map<? extends K, ? extends V> m) {
        kept = new HashMap<>(m);
    }

    public static <K, V> WeakHashMap<K, V> newWeakHashMap(int numMappings) {
        if (numMappings < 0) {
            throw new IllegalArgumentException("Negative number of mappings: ".concat(Integer.toString(numMappings)));
        }
        return new WeakHashMap<>(HashMap.capacityFor(numMappings));
    }

    @Override
    public void putAll(Map<? extends K, ? extends V> m) {
        kept.putAll(m);
    }

    @Override
    public void forEach(java.util.function.BiConsumer<? super K, ? super V> action) {
        Objects.requireNonNull(action);
        ordered();
        kept.forEach(action);
    }

    @Override
    public void replaceAll(java.util.function.BiFunction<? super K, ? super V, ? extends V> function) {
        Objects.requireNonNull(function);
        ordered();
        kept.replaceAll(function);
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
    public V get(Object key) {
        return kept.get(key);
    }

    @Override
    public boolean containsKey(Object key) {
        return kept.containsKey(key);
    }

    @Override
    public V put(K key, V value) {
        return kept.put(key, value);
    }

    @Override
    public V remove(Object key) {
        return kept.remove(key);
    }

    @Override
    public void clear() {
        kept.clear();
    }

    @Override
    public boolean containsValue(Object value) {
        return kept.containsValue(value);
    }

    private void ordered() {
        if (kept.size() > 1) throw new UnsupportedOperationException("the order of a WeakHashMap's entries isn't modelled (horizon-port-neoforge)");
    }

    @Override
    public Set<K> keySet() {
        ordered();
        return kept.keySet();
    }

    @Override
    public Collection<V> values() {
        ordered();
        return kept.values();
    }

    @Override
    public Set<Map.Entry<K, V>> entrySet() {
        ordered();
        return kept.entrySet();
    }
}
