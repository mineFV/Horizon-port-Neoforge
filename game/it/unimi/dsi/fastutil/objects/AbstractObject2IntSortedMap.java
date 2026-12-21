package it.unimi.dsi.fastutil.objects;

/**
 * The stand-in for fastutil's AbstractObject2IntSortedMap. Not here: its keys and values as views of its entries
 * (fastutil's KeySet and ValuesCollection), which its subclasses here give of their own.
 */
public abstract class AbstractObject2IntSortedMap<K> extends AbstractObject2IntMap<K> implements Object2IntSortedMap<K> {
    protected AbstractObject2IntSortedMap() {}
}
