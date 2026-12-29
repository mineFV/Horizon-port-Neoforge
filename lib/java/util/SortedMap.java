package java.util;

/** The model of java.util.SortedMap. */
public interface SortedMap<K, V> extends SequencedMap<K, V> {
    Comparator<? super K> comparator();

    SortedMap<K, V> subMap(K fromKey, K toKey);

    SortedMap<K, V> headMap(K toKey);

    SortedMap<K, V> tailMap(K fromKey);

    K firstKey();

    K lastKey();

    @Override
    Set<K> keySet();

    @Override
    Collection<V> values();

    @Override
    Set<Map.Entry<K, V>> entrySet();

    @Override
    default V putFirst(K k, V v) {
        throw new UnsupportedOperationException();
    }

    @Override
    default V putLast(K k, V v) {
        throw new UnsupportedOperationException();
    }

    @Override
    default SortedMap<K, V> reversed() {
        throw new UnsupportedOperationException("SortedMap.reversed isn't modelled (horizon-port-neoforge)");
    }
}
