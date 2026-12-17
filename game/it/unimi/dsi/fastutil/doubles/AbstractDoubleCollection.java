package it.unimi.dsi.fastutil.doubles;

import java.util.Collection;

/**
 * The stand-in for fastutil's AbstractDoubleCollection: what a collection of doubles does from its iterator, a
 * DoubleCollection given to its bulk methods taken double by double, any other collection as Java's
 * AbstractCollection takes it. Two doubles are the same one when their bits are (Double.doubleToLongBits: NaN is
 * NaN, 0.0 isn't -0.0), as fastutil compares keys. Its spliterator and streams refuse.
 */
public abstract class AbstractDoubleCollection extends java.util.AbstractCollection<Double> implements DoubleCollection {
    protected AbstractDoubleCollection() {}

    @Override
    public abstract DoubleIterator iterator();

    @Override
    public boolean add(double k) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean contains(double k) {
        DoubleIterator iterator = iterator();
        while (iterator.hasNext()) if (Double.doubleToLongBits(k) == Double.doubleToLongBits(iterator.nextDouble())) return true;
        return false;
    }

    @Override
    public boolean rem(double k) {
        DoubleIterator iterator = iterator();
        while (iterator.hasNext()) {
            if (Double.doubleToLongBits(k) == Double.doubleToLongBits(iterator.nextDouble())) {
                iterator.remove();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean add(Double key) {
        return DoubleCollection.super.add(key);
    }

    @Override
    public boolean contains(Object k) {
        return DoubleCollection.super.contains(k);
    }

    @Override
    public boolean remove(Object k) {
        return DoubleCollection.super.remove(k);
    }

    @Override
    public double[] toArray(double[] a) {
        int size = size();
        if (a == null) a = new double[size];
        else if (a.length < size) a = java.util.Arrays.copyOf(a, size);
        DoubleIterator i = iterator();
        for (int j = 0; j < size; j++) a[j] = i.nextDouble();
        return a;
    }

    @Override
    public double[] toDoubleArray() {
        int size = size();
        if (size == 0) return DoubleArrays.EMPTY_ARRAY;
        double[] a = new double[size];
        DoubleIterator i = iterator();
        for (int j = 0; j < size; j++) a[j] = i.nextDouble();
        return a;
    }

    @Override
    public double[] toDoubleArray(double[] a) {
        return toArray(a);
    }

    @Override
    public boolean addAll(DoubleCollection c) {
        boolean retVal = false;
        for (DoubleIterator i = c.iterator(); i.hasNext();) if (add(i.nextDouble())) retVal = true;
        return retVal;
    }

    @Override
    public boolean addAll(Collection<? extends Double> c) {
        if (c instanceof DoubleCollection doubles) return addAll(doubles);
        return super.addAll(c);
    }

    @Override
    public boolean containsAll(DoubleCollection c) {
        for (DoubleIterator i = c.iterator(); i.hasNext();) if (!contains(i.nextDouble())) return false;
        return true;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        if (c instanceof DoubleCollection doubles) return containsAll(doubles);
        return super.containsAll(c);
    }

    @Override
    public boolean removeAll(DoubleCollection c) {
        boolean retVal = false;
        for (DoubleIterator i = c.iterator(); i.hasNext();) if (rem(i.nextDouble())) retVal = true;
        return retVal;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        if (c instanceof DoubleCollection doubles) return removeAll(doubles);
        return super.removeAll(c);
    }

    @Override
    public boolean retainAll(DoubleCollection c) {
        boolean retVal = false;
        for (DoubleIterator i = iterator(); i.hasNext();) {
            if (!c.contains(i.nextDouble())) {
                i.remove();
                retVal = true;
            }
        }
        return retVal;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        if (c instanceof DoubleCollection doubles) return retainAll(doubles);
        return super.retainAll(c);
    }

    @Override
    public java.util.Spliterator<Double> spliterator() {
        throw new UnsupportedOperationException("a fastutil collection of doubles' spliterator isn't modelled (horizon-port-neoforge)");
    }

    /** {a, b}: a collection's text (a list's is in brackets). */
    @Override
    public String toString() {
        StringBuilder s = new StringBuilder();
        DoubleIterator i = iterator();
        int n = size();
        boolean first = true;
        s.append("{");
        while (n-- != 0) {
            if (first) first = false;
            else s.append(", ");
            s.append(String.valueOf(i.nextDouble()));
        }
        s.append("}");
        return s.toString();
    }
}
