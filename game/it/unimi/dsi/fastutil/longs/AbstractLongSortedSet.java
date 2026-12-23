package it.unimi.dsi.fastutil.longs;

/** The stand-in for fastutil's AbstractLongSortedSet: a set's, gone through both ways. */
public abstract class AbstractLongSortedSet extends AbstractLongSet implements LongSortedSet {
    protected AbstractLongSortedSet() {}

    @Override
    public abstract LongBidirectionalIterator iterator();
}
