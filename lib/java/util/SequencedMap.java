package java.util;

/**
 * The model of java.util.SequencedMap (Java 21): Map's methods, called through it, and its first entry taken or
 * removed as its default methods do (a copy of entrySet's first, unmodifiable: the same on Java 21 and 25). The last
 * one is LinkedHashMap's own here (the default reads a reversed view, which isn't modelled); its sequenced views are the
 * default ones (SequencedMapView), LinkedHashMap's too, which the JDK gives as its values(), keySet() and entrySet()
 * themselves; reversed (theirs too) and putFirst aren't modelled.
 */
public interface SequencedMap<K, V> extends Map<K, V> {
    default Map.Entry<K, V> firstEntry() {
        Iterator<Map.Entry<K, V>> it = entrySet().iterator();
        return it.hasNext() ? new jdk.internal.util.NullableKeyValueHolder<>(it.next()) : null;
    }

    default Map.Entry<K, V> pollFirstEntry() {
        Iterator<Map.Entry<K, V>> it = entrySet().iterator();
        if (!it.hasNext()) return null;
        Map.Entry<K, V> copy = new jdk.internal.util.NullableKeyValueHolder<>(it.next());
        it.remove();
        return copy;
    }

    default SequencedCollection<V> sequencedValues() {
        return new SequencedMapView<>(values());
    }

    default SequencedSet<K> sequencedKeySet() {
        return new SequencedMapView.OfSet<>(keySet());
    }

    default SequencedSet<Map.Entry<K, V>> sequencedEntrySet() {
        return new SequencedMapView.OfSet<>(entrySet());
    }
}
