package it.unimi.dsi.fastutil.ints;

/** The stand-in for fastutil's IntBidirectionalIterable. */
public interface IntBidirectionalIterable extends IntIterable {
    @Override
    IntBidirectionalIterator iterator();
}
