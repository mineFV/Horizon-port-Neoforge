package it.unimi.dsi.fastutil.objects;

/**
 * The stand-in for fastutil's AbstractObject2LongSortedMap. Not here: its keys and values as views of its entries
 * (fastutil's KeySet and ValuesCollection), which its subclasses here give of their own.
 */
public abstract class AbstractObject2LongSortedMap<K> extends AbstractObject2LongMap<K> implements Object2LongSortedMap<K> {
    protected AbstractObject2LongSortedMap() {}
}
