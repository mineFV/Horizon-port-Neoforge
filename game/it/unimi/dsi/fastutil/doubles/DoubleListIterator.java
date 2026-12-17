package it.unimi.dsi.fastutil.doubles;

/** The stand-in for fastutil's DoubleListIterator: changing the list through it is refused unless the list's allows it. */
public interface DoubleListIterator extends DoubleBidirectionalIterator, java.util.ListIterator<Double> {
    default void set(double k) {
        throw new UnsupportedOperationException();
    }

    default void add(double k) {
        throw new UnsupportedOperationException();
    }

    @Override
    default void remove() {
        throw new UnsupportedOperationException();
    }

    @Override
    default void set(Double k) {
        set(k.doubleValue());
    }

    @Override
    default void add(Double k) {
        add(k.doubleValue());
    }

    @Override
    default Double next() {
        return Double.valueOf(nextDouble());
    }

    @Override
    default Double previous() {
        return Double.valueOf(previousDouble());
    }
}
