package it.unimi.dsi.fastutil.doubles;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * The stand-in for fastutil's AbstractDoubleList: a list of doubles from getDouble and size (changing it refused unless
 * the list does it), its text, equality, hash and order as fastutil's: an index and a removal find a double by its bits
 * (Double.doubleToLongBits), two lists of doubles are equal when their doubles are ==, the hash adds each double's
 * bits' halves xored (HashCommon.double2int), the order is Double.compare's. Its iterator is an index-based one (not
 * fastutil's class). A part of it as a view (subList) refuses: its indices are checked, then it says it isn't modelled.
 */
public abstract class AbstractDoubleList extends AbstractDoubleCollection implements DoubleList, DoubleStack {
    protected AbstractDoubleList() {}

    protected void ensureIndex(int index) {
        if (index < 0) throw new IndexOutOfBoundsException("Index (" + index + ") is negative");
        if (index > size()) throw new IndexOutOfBoundsException("Index (" + index + ") is greater than list size (" + size() + ")");
    }

    protected void ensureRestrictedIndex(int index) {
        if (index < 0) throw new IndexOutOfBoundsException("Index (" + index + ") is negative");
        if (index >= size()) throw new IndexOutOfBoundsException("Index (" + index + ") is greater than or equal to list size (" + size() + ")");
    }

    @Override
    public void add(int index, double k) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean add(double k) {
        add(size(), k);
        return true;
    }

    @Override
    public double removeDouble(int i) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double set(int index, double k) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(int index, Collection<? extends Double> c) {
        if (c instanceof DoubleCollection doubles) return addAll(index, doubles);
        ensureIndex(index);
        Iterator<? extends Double> i = c.iterator();
        boolean retVal = i.hasNext();
        while (i.hasNext()) add(index++, i.next().doubleValue());
        return retVal;
    }

    @Override
    public boolean addAll(Collection<? extends Double> c) {
        return addAll(size(), c);
    }

    @Override
    public DoubleListIterator iterator() {
        return listIterator();
    }

    @Override
    public DoubleListIterator listIterator() {
        return listIterator(0);
    }

    @Override
    public DoubleListIterator listIterator(int index) {
        ensureIndex(index);
        return new HorizonDoubles.ListIterator(this, index);
    }

    @Override
    public boolean contains(double k) {
        return indexOf(k) >= 0;
    }

    @Override
    public int indexOf(double k) {
        DoubleListIterator i = listIterator();
        while (i.hasNext()) if (Double.doubleToLongBits(k) == Double.doubleToLongBits(i.nextDouble())) return i.previousIndex();
        return -1;
    }

    @Override
    public int lastIndexOf(double k) {
        DoubleListIterator i = listIterator(size());
        while (i.hasPrevious()) if (Double.doubleToLongBits(k) == Double.doubleToLongBits(i.previousDouble())) return i.nextIndex();
        return -1;
    }

    @Override
    public void size(int size) {
        int i = size();
        if (size > i) while (i++ < size) add(0);
        else while (i-- != size) removeDouble(i);
    }

    @Override
    public DoubleList subList(int from, int to) {
        ensureIndex(from);
        ensureIndex(to);
        if (from > to) throw new IndexOutOfBoundsException("Start index (" + from + ") is greater than end index (" + to + ")");
        throw new UnsupportedOperationException("a part of a fastutil list as a view isn't modelled (horizon-port-neoforge)");
    }

    @Override
    public void forEach(java.util.function.DoubleConsumer action) {
        if (this instanceof java.util.RandomAccess) {
            for (int i = 0, max = size(); i < max; ++i) action.accept(getDouble(i));
        } else {
            DoubleList.super.forEach(action);
        }
    }

    @Override
    public void clear() {
        DoubleListIterator i = listIterator(0);
        int n = size();
        while (n-- != 0) {
            i.nextDouble();
            i.remove();
        }
    }

    /** As a List's: 31 times the hash so far plus each double's (HashCommon.double2int), from 1. */
    @Override
    public int hashCode() {
        DoubleIterator i = iterator();
        int h = 1, s = size();
        while (s-- != 0) h = 31 * h + it.unimi.dsi.fastutil.HashCommon.double2int(i.nextDouble());
        return h;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof List<?> l)) return false;
        int s = size();
        if (s != l.size()) return false;
        if (l instanceof DoubleList doubles) {
            DoubleListIterator i1 = listIterator(), i2 = doubles.listIterator();
            while (s-- != 0) if (i1.nextDouble() != i2.nextDouble()) return false;
            return true;
        }
        Iterator<?> i1 = listIterator(), i2 = l.iterator();
        while (s-- != 0) if (!java.util.Objects.equals(i1.next(), i2.next())) return false;
        return true;
    }

    /** Element by element (Double.compare), then the shorter first. */
    @Override
    @SuppressWarnings("unchecked")
    public int compareTo(List<? extends Double> l) {
        if (l == this) return 0;
        if (l instanceof DoubleList doubles) {
            DoubleListIterator i1 = listIterator(), i2 = doubles.listIterator();
            int r;
            while (i1.hasNext() && i2.hasNext()) if ((r = Double.compare(i1.nextDouble(), i2.nextDouble())) != 0) return r;
            return i2.hasNext() ? -1 : (i1.hasNext() ? 1 : 0);
        }
        Iterator<? extends Double> i1 = listIterator(), i2 = l.iterator();
        int r;
        while (i1.hasNext() && i2.hasNext()) if ((r = ((Comparable<? super Double>) i1.next()).compareTo(i2.next())) != 0) return r;
        return i2.hasNext() ? -1 : (i1.hasNext() ? 1 : 0);
    }

    @Override
    public void push(double o) {
        add(o);
    }

    @Override
    public double popDouble() {
        if (isEmpty()) throw new NoSuchElementException();
        return removeDouble(size() - 1);
    }

    @Override
    public double topDouble() {
        if (isEmpty()) throw new NoSuchElementException();
        return getDouble(size() - 1);
    }

    @Override
    public double peekDouble(int i) {
        return getDouble(size() - 1 - i);
    }

    @Override
    public boolean rem(double k) {
        int index = indexOf(k);
        if (index == -1) return false;
        removeDouble(index);
        return true;
    }

    @Override
    public double[] toDoubleArray() {
        int size = size();
        if (size == 0) return DoubleArrays.EMPTY_ARRAY;
        double[] ret = new double[size];
        for (int i = 0; i < size; i++) ret[i] = getDouble(i);
        return ret;
    }

    @Override
    public double[] toArray(double[] a) {
        int size = size();
        if (a == null) a = new double[size];
        else if (a.length < size) a = java.util.Arrays.copyOf(a, size);
        for (int i = 0; i < size; i++) a[i] = getDouble(i);
        return a;
    }

    @Override
    public boolean addAll(int index, DoubleCollection c) {
        ensureIndex(index);
        DoubleIterator i = c.iterator();
        boolean retVal = i.hasNext();
        while (i.hasNext()) add(index++, i.nextDouble());
        return retVal;
    }

    @Override
    public boolean addAll(DoubleCollection c) {
        return addAll(size(), c);
    }

    /** [a, b]: a list's text. */
    @Override
    public String toString() {
        StringBuilder s = new StringBuilder();
        DoubleIterator i = iterator();
        int n = size();
        boolean first = true;
        s.append("[");
        while (n-- != 0) {
            if (first) first = false;
            else s.append(", ");
            s.append(String.valueOf(i.nextDouble()));
        }
        s.append("]");
        return s.toString();
    }
}
