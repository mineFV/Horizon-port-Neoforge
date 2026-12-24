package it.unimi.dsi.fastutil.doubles;

import java.util.Collection;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * The stand-in for fastutil's DoubleCollection: a collection of doubles, whose boxed methods take a Double (null is in
 * no such collection; another object is a ClassCastException).
 */
public interface DoubleCollection extends Collection<Double>, DoubleIterable {
    @Override
    DoubleIterator iterator();

    boolean add(double key);

    boolean contains(double key);

    boolean rem(double key);

    @Override
    default boolean add(Double key) {
        return add(key.doubleValue());
    }

    @Override
    default boolean contains(Object key) {
        if (key == null) return false;
        return contains(((Double) key).doubleValue());
    }

    @Override
    default boolean remove(Object key) {
        if (key == null) return false;
        return rem(((Double) key).doubleValue());
    }

    double[] toDoubleArray();

    default double[] toDoubleArray(double[] a) {
        return toArray(a);
    }

    double[] toArray(double[] a);

    boolean addAll(DoubleCollection c);

    boolean containsAll(DoubleCollection c);

    boolean removeAll(DoubleCollection c);

    @Override
    default boolean removeIf(Predicate<? super Double> filter) {
        return removeIf(filter instanceof java.util.function.DoublePredicate ? (java.util.function.DoublePredicate) filter
                : (java.util.function.DoublePredicate) key -> filter.test(Double.valueOf(key)));
    }

    default boolean removeIf(java.util.function.DoublePredicate filter) {
        Objects.requireNonNull(filter);
        boolean removed = false;
        DoubleIterator each = iterator();
        while (each.hasNext()) {
            if (filter.test(each.nextDouble())) {
                each.remove();
                removed = true;
            }
        }
        return removed;
    }

    boolean retainAll(DoubleCollection c);

    /** Its elements in its iterator's order. */
    default java.util.stream.DoubleStream doubleStream() {
        java.util.List<Double> all = new java.util.ArrayList<>();
        for (DoubleIterator i = iterator(); i.hasNext();) all.add(i.nextDouble());
        return all.stream().mapToDouble(x -> x);
    }
}
