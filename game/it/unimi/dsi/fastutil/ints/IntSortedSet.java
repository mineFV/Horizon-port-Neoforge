package it.unimi.dsi.fastutil.ints;

/**
 * The stand-in for fastutil's IntSortedSet: the type a sorted map's keys have. No sorted set of ints is modelled yet:
 * nothing here makes one.
 */
public interface IntSortedSet extends IntSet, java.util.SortedSet<Integer>, IntBidirectionalIterable {
    IntBidirectionalIterator iterator(int fromElement);

    @Override
    IntBidirectionalIterator iterator();

    IntSortedSet subSet(int fromElement, int toElement);

    IntSortedSet headSet(int toElement);

    IntSortedSet tailSet(int fromElement);

    @Override
    IntComparator comparator();

    int firstInt();

    int lastInt();
}
