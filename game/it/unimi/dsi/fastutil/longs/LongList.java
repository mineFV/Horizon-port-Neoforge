package it.unimi.dsi.fastutil.longs;

import java.util.Comparator;
import java.util.List;

/**
 * The stand-in for fastutil's LongList: a list of longs, whose boxed methods take and give Longs (an index of an
 * Object is a ClassCastException unless it is a Long, a NullPointerException for null). Not here: sorting, its
 * elements in bulk (getElements, setElements...), replaceAll, LongComparator, static factories.
 */
public interface LongList extends List<Long>, Comparable<List<? extends Long>>, LongCollection {
    @Override
    LongListIterator iterator();

    LongListIterator listIterator();

    LongListIterator listIterator(int index);

    @Override
    LongList subList(int from, int to);

    void size(int size);

    @Override
    boolean add(long key);

    void add(int index, long key);

    @Override
    default void add(int index, Long key) {
        add(index, key.longValue());
    }

    boolean addAll(int index, LongCollection c);

    default boolean addAll(int index, LongList l) {
        return addAll(index, (LongCollection) l);
    }

    default boolean addAll(LongList l) {
        return addAll(size(), l);
    }

    long set(int index, long k);

    long getLong(int index);

    int indexOf(long k);

    int lastIndexOf(long k);

    @Override
    default boolean contains(Object key) {
        return LongCollection.super.contains(key);
    }

    @Override
    default Long get(int index) {
        return Long.valueOf(getLong(index));
    }

    @Override
    default int indexOf(Object o) {
        return indexOf(((Long) o).longValue());
    }

    @Override
    default int lastIndexOf(Object o) {
        return lastIndexOf(((Long) o).longValue());
    }

    @Override
    default boolean add(Long k) {
        return add(k.longValue());
    }

    long removeLong(int index);

    @Override
    default boolean remove(Object key) {
        return LongCollection.super.remove(key);
    }

    @Override
    default Long remove(int index) {
        return Long.valueOf(removeLong(index));
    }

    @Override
    default Long set(int index, Long k) {
        return Long.valueOf(set(index, k.longValue()));
    }

    @Override
    default void sort(Comparator<? super Long> comparator) {
        throw new UnsupportedOperationException("sorting a fastutil list of longs isn't modelled (horizon-port-neoforge)");
    }
}
