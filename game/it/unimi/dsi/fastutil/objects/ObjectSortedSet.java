package it.unimi.dsi.fastutil.objects;

/** The stand-in for fastutil's ObjectSortedSet: its iterators from an element; its parts as their own sets. */
public interface ObjectSortedSet<K> extends ObjectSet<K>, java.util.SortedSet<K>, ObjectBidirectionalIterable<K> {
    ObjectBidirectionalIterator<K> iterator(K fromElement);

    @Override
    ObjectBidirectionalIterator<K> iterator();

    ObjectSortedSet<K> subSet(K fromElement, K toElement);

    ObjectSortedSet<K> headSet(K toElement);

    ObjectSortedSet<K> tailSet(K fromElement);
}
