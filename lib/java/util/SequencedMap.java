package java.util;

/**
 * The model of java.util.SequencedMap (Java 21): its defaults as the API specifies them, returning
 * NullableKeyValueHolder copies from firstEntry/lastEntry/pollFirstEntry/pollLastEntry and SequencedMapView
 * wrappers for sequenced views.
 */
public interface SequencedMap<K, V> extends Map<K, V> {
    SequencedMap<K, V> reversed();

    default Map.Entry<K, V> firstEntry() {
        Iterator<Map.Entry<K, V>> it = entrySet().iterator();
        return it.hasNext() ? new jdk.internal.util.NullableKeyValueHolder<>(it.next()) : null;
    }

    default Map.Entry<K, V> lastEntry() {
        Iterator<Map.Entry<K, V>> it = reversed().entrySet().iterator();
        return it.hasNext() ? new jdk.internal.util.NullableKeyValueHolder<>(it.next()) : null;
    }

    default Map.Entry<K, V> pollFirstEntry() {
        Iterator<Map.Entry<K, V>> it = entrySet().iterator();
        if (!it.hasNext()) return null;
        Map.Entry<K, V> copy = new jdk.internal.util.NullableKeyValueHolder<>(it.next());
        it.remove();
        return copy;
    }

    default Map.Entry<K, V> pollLastEntry() {
        Iterator<Map.Entry<K, V>> it = reversed().entrySet().iterator();
        if (!it.hasNext()) return null;
        Map.Entry<K, V> copy = new jdk.internal.util.NullableKeyValueHolder<>(it.next());
        it.remove();
        return copy;
    }

    default V putFirst(K k, V v) {
        throw new UnsupportedOperationException();
    }

    default V putLast(K k, V v) {
        throw new UnsupportedOperationException();
    }

    default SequencedCollection<V> sequencedValues() {
        return new SequencedMapView<>(values(), () -> reversed().sequencedValues());
    }

    default SequencedSet<K> sequencedKeySet() {
        return new SequencedMapView.OfSet<>(keySet(), () -> reversed().sequencedKeySet());
    }

    default SequencedSet<Map.Entry<K, V>> sequencedEntrySet() {
        return new SequencedMapView.OfSet<>(entrySet(), () -> reversed().sequencedEntrySet());
    }
}
