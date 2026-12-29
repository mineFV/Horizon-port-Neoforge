package java.util;

/**
 * The model of java.util.KeyValueHolder: non-null unmodifiable Map.Entry returned by Map.entry().
 */
final class KeyValueHolder<K, V> implements Map.Entry<K, V> {
    private final K k;
    private final V v;

    KeyValueHolder(K key, V value) {
        this.k = Objects.requireNonNull(key);
        this.v = Objects.requireNonNull(value);
    }

    @Override
    public K getKey() {
        return k;
    }

    @Override
    public V getValue() {
        return v;
    }

    @Override
    public V setValue(V value) {
        throw new UnsupportedOperationException("not supported");
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Map.Entry<?, ?> e && k.equals(e.getKey()) && v.equals(e.getValue());
    }

    @Override
    public int hashCode() {
        return k.hashCode() ^ v.hashCode();
    }

    @Override
    public String toString() {
        return k.toString().concat("=").concat(v.toString());
    }
}
