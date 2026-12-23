package it.unimi.dsi.fastutil.bytes;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * The stand-in for fastutil's AbstractByteList: a list of longs from getByte and size (changing it refused unless
 * the list does it), its text, equality, hash and order as fastutil's: a byte is found by ==, two lists of longs are
 * equal when their longs are, the hash adds each byte's halves xored (HashCommon.byte2int, Byte.hashCode's), the order
 * is Byte.compare's. Made as AbstractDoubleList's, for Mekanism's transporters' paths. Its iterator is an index-based one (not
 * fastutil's class). A part of it as a view (subList) refuses: its indices are checked, then it says it isn't modelled.
 */
public abstract class AbstractByteList extends AbstractByteCollection implements ByteList, ByteStack {
    protected AbstractByteList() {}

    protected void ensureIndex(int index) {
        if (index < 0) throw new IndexOutOfBoundsException("Index (" + index + ") is negative");
        if (index > size()) throw new IndexOutOfBoundsException("Index (" + index + ") is greater than list size (" + size() + ")");
    }

    protected void ensureRestrictedIndex(int index) {
        if (index < 0) throw new IndexOutOfBoundsException("Index (" + index + ") is negative");
        if (index >= size()) throw new IndexOutOfBoundsException("Index (" + index + ") is greater than or equal to list size (" + size() + ")");
    }

    @Override
    public void add(int index, byte k) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean add(byte k) {
        add(size(), k);
        return true;
    }

    @Override
    public byte removeByte(int i) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte set(int index, byte k) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(int index, Collection<? extends Byte> c) {
        if (c instanceof ByteCollection longs) return addAll(index, longs);
        ensureIndex(index);
        Iterator<? extends Byte> i = c.iterator();
        boolean retVal = i.hasNext();
        while (i.hasNext()) add(index++, i.next().byteValue());
        return retVal;
    }

    @Override
    public boolean addAll(Collection<? extends Byte> c) {
        return addAll(size(), c);
    }

    @Override
    public ByteListIterator iterator() {
        return listIterator();
    }

    @Override
    public ByteListIterator listIterator() {
        return listIterator(0);
    }

    @Override
    public ByteListIterator listIterator(int index) {
        ensureIndex(index);
        return new HorizonBytes.ListIterator(this, index);
    }

    @Override
    public boolean contains(byte k) {
        return indexOf(k) >= 0;
    }

    @Override
    public int indexOf(byte k) {
        ByteListIterator i = listIterator();
        while (i.hasNext()) if (k == i.nextByte()) return i.previousIndex();
        return -1;
    }

    @Override
    public int lastIndexOf(byte k) {
        ByteListIterator i = listIterator(size());
        while (i.hasPrevious()) if (k == i.previousByte()) return i.nextIndex();
        return -1;
    }

    @Override
    public void size(int size) {
        int i = size();
        if (size > i) while (i++ < size) add((byte) 0);
        else while (i-- != size) removeByte(i);
    }

    @Override
    public ByteList subList(int from, int to) {
        ensureIndex(from);
        ensureIndex(to);
        if (from > to) throw new IndexOutOfBoundsException("Start index (" + from + ") is greater than end index (" + to + ")");
        throw new UnsupportedOperationException("a part of a fastutil list as a view isn't modelled (horizon-port-neoforge)");
    }

    @Override
    public void forEach(ByteConsumer action) {
        if (this instanceof java.util.RandomAccess) {
            for (int i = 0, max = size(); i < max; ++i) action.accept(getByte(i));
        } else {
            ByteList.super.forEach(action);
        }
    }

    @Override
    public void clear() {
        ByteListIterator i = listIterator(0);
        int n = size();
        while (n-- != 0) {
            i.nextByte();
            i.remove();
        }
    }

    /** As a List's: 31 times the hash so far plus each byte's (HashCommon.byte2int), from 1. */
    @Override
    public int hashCode() {
        ByteIterator i = iterator();
        int h = 1, s = size();
        while (s-- != 0) h = 31 * h + i.nextByte();
        return h;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof List<?> l)) return false;
        int s = size();
        if (s != l.size()) return false;
        if (l instanceof ByteList longs) {
            ByteListIterator i1 = listIterator(), i2 = longs.listIterator();
            while (s-- != 0) if (i1.nextByte() != i2.nextByte()) return false;
            return true;
        }
        Iterator<?> i1 = listIterator(), i2 = l.iterator();
        while (s-- != 0) if (!java.util.Objects.equals(i1.next(), i2.next())) return false;
        return true;
    }

    /** Element by element (Byte.compare), then the shorter first. */
    @Override
    @SuppressWarnings("unchecked")
    public int compareTo(List<? extends Byte> l) {
        if (l == this) return 0;
        if (l instanceof ByteList longs) {
            ByteListIterator i1 = listIterator(), i2 = longs.listIterator();
            int r;
            while (i1.hasNext() && i2.hasNext()) if ((r = Byte.compare(i1.nextByte(), i2.nextByte())) != 0) return r;
            return i2.hasNext() ? -1 : (i1.hasNext() ? 1 : 0);
        }
        Iterator<? extends Byte> i1 = listIterator(), i2 = l.iterator();
        int r;
        while (i1.hasNext() && i2.hasNext()) if ((r = ((Comparable<? super Byte>) i1.next()).compareTo(i2.next())) != 0) return r;
        return i2.hasNext() ? -1 : (i1.hasNext() ? 1 : 0);
    }

    @Override
    public void push(byte o) {
        add(o);
    }

    @Override
    public byte popByte() {
        if (isEmpty()) throw new NoSuchElementException();
        return removeByte(size() - 1);
    }

    @Override
    public byte topByte() {
        if (isEmpty()) throw new NoSuchElementException();
        return getByte(size() - 1);
    }

    @Override
    public byte peekByte(int i) {
        return getByte(size() - 1 - i);
    }

    @Override
    public boolean rem(byte k) {
        int index = indexOf(k);
        if (index == -1) return false;
        removeByte(index);
        return true;
    }

    @Override
    public byte[] toByteArray() {
        int size = size();
        if (size == 0) return ByteArrays.EMPTY_ARRAY;
        byte[] ret = new byte[size];
        for (int i = 0; i < size; i++) ret[i] = getByte(i);
        return ret;
    }

    @Override
    public byte[] toArray(byte[] a) {
        int size = size();
        if (a == null) a = new byte[size];
        else if (a.length < size) a = java.util.Arrays.copyOf(a, size);
        for (int i = 0; i < size; i++) a[i] = getByte(i);
        return a;
    }

    @Override
    public boolean addAll(int index, ByteCollection c) {
        ensureIndex(index);
        ByteIterator i = c.iterator();
        boolean retVal = i.hasNext();
        while (i.hasNext()) add(index++, i.nextByte());
        return retVal;
    }

    @Override
    public boolean addAll(ByteCollection c) {
        return addAll(size(), c);
    }

    /** [a, b]: a list's text. */
    @Override
    public String toString() {
        StringBuilder s = new StringBuilder();
        ByteIterator i = iterator();
        int n = size();
        boolean first = true;
        s.append("[");
        while (n-- != 0) {
            if (first) first = false;
            else s.append(", ");
            s.append(String.valueOf(i.nextByte()));
        }
        s.append("]");
        return s.toString();
    }
}
