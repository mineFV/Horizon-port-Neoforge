package it.unimi.dsi.fastutil.longs;

/** The stand-in for fastutil's LongBidirectionalIterable. */
public interface LongBidirectionalIterable extends LongIterable {
    @Override
    LongBidirectionalIterator iterator();
}
