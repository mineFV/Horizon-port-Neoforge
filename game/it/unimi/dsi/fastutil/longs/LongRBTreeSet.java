package it.unimi.dsi.fastutil.longs;

/**
 * The stand-in for fastutil's LongRBTreeSet: a set of longs in their natural order, gone through both ways, here the keys of a
 * Long2ObjectAVLTreeMap (observed against fastutil, FastutilMoreProbe). Refusing: a comparator, its parts.
 */
public class LongRBTreeSet extends AbstractLongSortedSet implements java.io.Serializable, Cloneable, LongSortedSet {
    private final transient Long2ObjectAVLTreeMap<Boolean> keys = new Long2ObjectAVLTreeMap<>();

    public LongRBTreeSet() {}

    public LongRBTreeSet(LongCollection c) {
        addAll(c);
    }

    public LongRBTreeSet(java.util.Collection<? extends Long> c) {
        addAll(c);
    }

    @Override
    public boolean add(long k) {
        if (keys.containsKey(k)) return false;
        keys.put(k, Boolean.TRUE);
        return true;
    }

    @Override
    public boolean remove(long k) {
        return keys.remove(k) != null;
    }

    @Override
    public boolean contains(long k) {
        return keys.containsKey(k);
    }

    @Override
    public void clear() {
        keys.clear();
    }

    @Override
    public int size() {
        return keys.size();
    }

    @Override
    public boolean isEmpty() {
        return keys.isEmpty();
    }

    @Override
    public long firstLong() {
        return keys.firstLongKey();
    }

    @Override
    public long lastLong() {
        return keys.lastLongKey();
    }

    @Override
    public LongBidirectionalIterator iterator() {
        return new HorizonLongIterators.Sorted(keys.long2ObjectEntrySet().iterator());
    }

    @Override
    public LongBidirectionalIterator iterator(long from) {
        return new HorizonLongIterators.Sorted(keys.long2ObjectEntrySet().iterator(new AbstractLong2ObjectMap.BasicEntry<>(from, null)));
    }

    @Override
    public Object clone() {
        return new LongRBTreeSet((LongCollection) this);
    }

    @Override
    public LongComparator comparator() {
        return null;
    }

    @Override
    public LongSortedSet headSet(long to) {
        throw new UnsupportedOperationException("a fastutil tree set's parts aren't modelled (horizon-port-neoforge)");
    }

    @Override
    public LongSortedSet tailSet(long from) {
        throw new UnsupportedOperationException("a fastutil tree set's parts aren't modelled (horizon-port-neoforge)");
    }

    @Override
    public LongSortedSet subSet(long from, long to) {
        throw new UnsupportedOperationException("a fastutil tree set's parts aren't modelled (horizon-port-neoforge)");
    }
}
