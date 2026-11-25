package jdk.internal.util;

import java.util.Map;
import java.util.Objects;

/**
 * The model of the JDK's NullableKeyValueHolder: the unmodifiable copy of an entry a SequencedMap's firstEntry and kin
 * give, its key and value either of them null, as observed on Java 21 and 25 (text key=value, equal to any entry of
 * the same key and value, setValue refused "not supported").
 */
public final class NullableKeyValueHolder<K, V> implements Map.Entry<K, V> {
    final K key;
    final V value;

    public NullableKeyValueHolder(K k, V v) {
        key = k;
        value = v;
    }

    public NullableKeyValueHolder(Map.Entry<K, V> entry) {
        key = entry.getKey();
        value = entry.getValue();
    }

    public K getKey() {
        return key;
    }

    public V getValue() {
        return value;
    }

    public V setValue(V value) {
        throw new UnsupportedOperationException("not supported");
    }

    public boolean equals(Object o) {
        return o instanceof Map.Entry<?, ?> e && Objects.equals(key, e.getKey()) && Objects.equals(value, e.getValue());
    }

    public int hashCode() {
        return Objects.hashCode(key) ^ Objects.hashCode(value);
    }

    public String toString() {
        return String.valueOf(key).concat("=").concat(String.valueOf(value));
    }
}
