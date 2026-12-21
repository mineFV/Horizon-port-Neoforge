package it.unimi.dsi.fastutil.objects;

/** The stand-in for fastutil's AbstractObjectSortedSet: a sorted set's iterator is bidirectional. */
public abstract class AbstractObjectSortedSet<K> extends AbstractObjectSet<K> implements ObjectSortedSet<K> {
    protected AbstractObjectSortedSet() {}

    @Override
    public abstract ObjectBidirectionalIterator<K> iterator();
}
