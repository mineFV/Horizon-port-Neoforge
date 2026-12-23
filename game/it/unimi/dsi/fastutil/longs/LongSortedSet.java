package it.unimi.dsi.fastutil.longs;

/** The stand-in for fastutil's LongSortedSet: a set of longs gone through in order, both ways (LongRBTreeSet, a sorted map's keys). */
public interface LongSortedSet extends LongSet, java.util.SortedSet<Long>, LongBidirectionalIterable {
    LongBidirectionalIterator iterator(long fromElement);

    @Override
    LongBidirectionalIterator iterator();

    LongSortedSet subSet(long fromElement, long toElement);

    LongSortedSet headSet(long toElement);

    LongSortedSet tailSet(long fromElement);

    @Override
    LongComparator comparator();

    long firstLong();

    long lastLong();

    default LongSortedSet subSet(Long from, Long to) {
        return subSet(from.longValue(), to.longValue());
    }

    default LongSortedSet headSet(Long to) {
        return headSet(to.longValue());
    }

    default LongSortedSet tailSet(Long from) {
        return tailSet(from.longValue());
    }

    @Override
    default Long first() {
        return Long.valueOf(firstLong());
    }

    @Override
    default Long last() {
        return Long.valueOf(lastLong());
    }
}
