package it.unimi.dsi.fastutil.bytes;

import java.util.Comparator;
import java.util.List;

/**
 * The stand-in for fastutil's ByteList: a list of longs, whose boxed methods take and give Bytes (an index of an
 * Object is a ClassCastException unless it is a Byte, a NullPointerException for null). Not here: sorting, its
 * elements in bulk (getElements, setElements...), replaceAll, ByteComparator, static factories.
 */
public interface ByteList extends List<Byte>, Comparable<List<? extends Byte>>, ByteCollection {
    @Override
    ByteListIterator iterator();

    ByteListIterator listIterator();

    ByteListIterator listIterator(int index);

    @Override
    ByteList subList(int from, int to);

    void size(int size);

    @Override
    boolean add(byte key);

    void add(int index, byte key);

    @Override
    default void add(int index, Byte key) {
        add(index, key.byteValue());
    }

    boolean addAll(int index, ByteCollection c);

    byte set(int index, byte k);

    byte getByte(int index);

    int indexOf(byte k);

    int lastIndexOf(byte k);

    @Override
    default boolean contains(Object key) {
        return ByteCollection.super.contains(key);
    }

    @Override
    default Byte get(int index) {
        return Byte.valueOf(getByte(index));
    }

    @Override
    default int indexOf(Object o) {
        return indexOf(((Byte) o).byteValue());
    }

    @Override
    default int lastIndexOf(Object o) {
        return lastIndexOf(((Byte) o).byteValue());
    }

    @Override
    default boolean add(Byte k) {
        return add(k.byteValue());
    }

    byte removeByte(int index);

    @Override
    default boolean remove(Object key) {
        return ByteCollection.super.remove(key);
    }

    @Override
    default Byte remove(int index) {
        return Byte.valueOf(removeByte(index));
    }

    @Override
    default Byte set(int index, Byte k) {
        return Byte.valueOf(set(index, k.byteValue()));
    }

    @Override
    default void sort(Comparator<? super Byte> comparator) {
        throw new UnsupportedOperationException("sorting a fastutil list of longs isn't modelled (horizon-port-neoforge)");
    }
}
