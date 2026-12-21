package it.unimi.dsi.fastutil.objects;

/** The stand-in for fastutil's ObjectBidirectionalIterable. */
public interface ObjectBidirectionalIterable<K> extends ObjectIterable<K> {
    @Override
    ObjectBidirectionalIterator<K> iterator();
}
