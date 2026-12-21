package it.unimi.dsi.fastutil.longs;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * The stand-in for fastutil's AbstractLongList: a list of longs from getLong and size (changing it refused unless
 * the list does it), its text, equality, hash and order as fastutil's: a long is found by ==, two lists of longs are
 * equal when their longs are, the hash adds each long's halves xored (HashCommon.long2int, Long.hashCode's), the order
 * is Long.compare's. Made as AbstractDoubleList's, for Mekanism's transporters' paths. Its iterator is an index-based one (not
 * fastutil's class). A part of it as a view (subList) refuses: its indices are checked, then it says it isn't modelled.
 */
public abstract class AbstractLongList extends AbstractLongCollection implements LongList, LongStack {
    protected AbstractLongList() {}

    protected void ensureIndex(int index) {
        if (index < 0) throw new IndexOutOfBoundsException("Index (" + index + ") is negative");
        if (index > size()) throw new IndexOutOfBoundsException("Index (" + index + ") is greater than list size (" + size() + ")");
    }

    protected void ensureRestrictedIndex(int index) {
        if (index < 0) throw new IndexOutOfBoundsException("Index (" + index + ") is negative");
        if (index >= size()) throw new IndexOutOfBoundsException("Index (" + index + ") is greater than or equal to list size (" + size() + ")");
    }

    @Override
    public void add(int index, long k) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean add(long k) {
        add(size(), k);
        return true;
    }

    @Override
    public long removeLong(int i) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long set(int index, long k) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(int index, Collection<? extends Long> c) {
        if (c instanceof LongCollection longs) return addAll(index, longs);
        ensureIndex(index);
        Iterator<? extends Long> i = c.iterator();
        boolean retVal = i.hasNext();
        while (i.hasNext()) add(index++, i.next().longValue());
        return retVal;
    }

    @Override
    public boolean addAll(Collection<? extends Long> c) {
        return addAll(size(), c);
    }

    @Override
    public LongListIterator iterator() {
        return listIterator();
    }

    @Override
    public LongListIterator listIterator() {
        return listIterator(0);
    }

    @Override
    public LongListIterator listIterator(int index) {
        ensureIndex(index);
        return new HorizonLongs.ListIterator(this, index);
    }

    @Override
    public boolean contains(long k) {
        return indexOf(k) >= 0;
    }

    @Override
    public int indexOf(long k) {
        LongListIterator i = listIterator();
        while (i.hasNext()) if (k == i.nextLong()) return i.previousIndex();
        return -1;
    }

    @Override
    public int lastIndexOf(long k) {
        LongListIterator i = listIterator(size());
        while (i.hasPrevious()) if (k == i.previousLong()) return i.nextIndex();
        return -1;
    }

    @Override
    public void size(int size) {
        int i = size();
        if (size > i) while (i++ < size) add(0);
        else while (i-- != size) removeLong(i);
    }

    @Override
    public LongList subList(int from, int to) {
        ensureIndex(from);
        ensureIndex(to);
        if (from > to) throw new IndexOutOfBoundsException("Start index (" + from + ") is greater than end index (" + to + ")");
        throw new UnsupportedOperationException("a part of a fastutil list as a view isn't modelled (horizon-port-neoforge)");
    }

    @Override
    public void forEach(java.util.function.LongConsumer action) {
        if (this instanceof java.util.RandomAccess) {
            for (int i = 0, max = size(); i < max; ++i) action.accept(getLong(i));
        } else {
            LongList.super.forEach(action);
        }
    }

    @Override
    public void clear() {
        LongListIterator i = listIterator(0);
        int n = size();
        while (n-- != 0) {
            i.nextLong();
            i.remove();
        }
    }

    /** As a List's: 31 times the hash so far plus each long's (HashCommon.long2int), from 1. */
    @Override
    public int hashCode() {
        LongIterator i = iterator();
        int h = 1, s = size();
        while (s-- != 0) h = 31 * h + it.unimi.dsi.fastutil.HashCommon.long2int(i.nextLong());
        return h;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof List<?> l)) return false;
        int s = size();
        if (s != l.size()) return false;
        if (l instanceof LongList longs) {
            LongListIterator i1 = listIterator(), i2 = longs.listIterator();
            while (s-- != 0) if (i1.nextLong() != i2.nextLong()) return false;
            return true;
        }
        Iterator<?> i1 = listIterator(), i2 = l.iterator();
        while (s-- != 0) if (!java.util.Objects.equals(i1.next(), i2.next())) return false;
        return true;
    }

    /** Element by element (Long.compare), then the shorter first. */
    @Override
    @SuppressWarnings("unchecked")
    public int compareTo(List<? extends Long> l) {
        if (l == this) return 0;
        if (l instanceof LongList longs) {
            LongListIterator i1 = listIterator(), i2 = longs.listIterator();
            int r;
            while (i1.hasNext() && i2.hasNext()) if ((r = Long.compare(i1.nextLong(), i2.nextLong())) != 0) return r;
            return i2.hasNext() ? -1 : (i1.hasNext() ? 1 : 0);
        }
        Iterator<? extends Long> i1 = listIterator(), i2 = l.iterator();
        int r;
        while (i1.hasNext() && i2.hasNext()) if ((r = ((Comparable<? super Long>) i1.next()).compareTo(i2.next())) != 0) return r;
        return i2.hasNext() ? -1 : (i1.hasNext() ? 1 : 0);
    }

    @Override
    public void push(long o) {
        add(o);
    }

    @Override
    public long popLong() {
        if (isEmpty()) throw new NoSuchElementException();
        return removeLong(size() - 1);
    }

    @Override
    public long topLong() {
        if (isEmpty()) throw new NoSuchElementException();
        return getLong(size() - 1);
    }

    @Override
    public long peekLong(int i) {
        return getLong(size() - 1 - i);
    }

    @Override
    public boolean rem(long k) {
        int index = indexOf(k);
        if (index == -1) return false;
        removeLong(index);
        return true;
    }

    @Override
    public long[] toLongArray() {
        int size = size();
        if (size == 0) return LongArrays.EMPTY_ARRAY;
        long[] ret = new long[size];
        for (int i = 0; i < size; i++) ret[i] = getLong(i);
        return ret;
    }

    @Override
    public long[] toArray(long[] a) {
        int size = size();
        if (a == null) a = new long[size];
        else if (a.length < size) a = java.util.Arrays.copyOf(a, size);
        for (int i = 0; i < size; i++) a[i] = getLong(i);
        return a;
    }

    @Override
    public boolean addAll(int index, LongCollection c) {
        ensureIndex(index);
        LongIterator i = c.iterator();
        boolean retVal = i.hasNext();
        while (i.hasNext()) add(index++, i.nextLong());
        return retVal;
    }

    @Override
    public boolean addAll(LongCollection c) {
        return addAll(size(), c);
    }

    /** [a, b]: a list's text. */
    @Override
    public String toString() {
        StringBuilder s = new StringBuilder();
        LongIterator i = iterator();
        int n = size();
        boolean first = true;
        s.append("[");
        while (n-- != 0) {
            if (first) first = false;
            else s.append(", ");
            s.append(String.valueOf(i.nextLong()));
        }
        s.append("]");
        return s.toString();
    }
}
