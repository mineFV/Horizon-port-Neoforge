package it.unimi.dsi.fastutil.doubles;

import java.util.Comparator;
import java.util.List;

/**
 * The stand-in for fastutil's DoubleList: a list of doubles, whose boxed methods take and give Doubles (an index of an
 * Object is a ClassCastException unless it is a Double, a NullPointerException for null). Not here: sorting, its
 * elements in bulk (getElements, setElements...), replaceAll, DoubleComparator, static factories.
 */
public interface DoubleList extends List<Double>, Comparable<List<? extends Double>>, DoubleCollection {
    @Override
    DoubleListIterator iterator();

    DoubleListIterator listIterator();

    DoubleListIterator listIterator(int index);

    @Override
    DoubleList subList(int from, int to);

    void size(int size);

    @Override
    boolean add(double key);

    void add(int index, double key);

    @Override
    default void add(int index, Double key) {
        add(index, key.doubleValue());
    }

    boolean addAll(int index, DoubleCollection c);

    double set(int index, double k);

    double getDouble(int index);

    int indexOf(double k);

    int lastIndexOf(double k);

    @Override
    default boolean contains(Object key) {
        return DoubleCollection.super.contains(key);
    }

    @Override
    default Double get(int index) {
        return Double.valueOf(getDouble(index));
    }

    @Override
    default int indexOf(Object o) {
        return indexOf(((Double) o).doubleValue());
    }

    @Override
    default int lastIndexOf(Object o) {
        return lastIndexOf(((Double) o).doubleValue());
    }

    @Override
    default boolean add(Double k) {
        return add(k.doubleValue());
    }

    double removeDouble(int index);

    @Override
    default boolean remove(Object key) {
        return DoubleCollection.super.remove(key);
    }

    @Override
    default Double remove(int index) {
        return Double.valueOf(removeDouble(index));
    }

    @Override
    default Double set(int index, Double k) {
        return Double.valueOf(set(index, k.doubleValue()));
    }

    @Override
    default void sort(Comparator<? super Double> comparator) {
        throw new UnsupportedOperationException("sorting a fastutil list of doubles isn't modelled (horizon-port-neoforge)");
    }
}
