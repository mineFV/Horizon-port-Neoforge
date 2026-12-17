package it.unimi.dsi.fastutil.doubles;

import java.util.function.Consumer;

/** The stand-in for fastutil's DoubleIterator: an iterator of doubles, boxing them where it is asked for Doubles. */
public interface DoubleIterator extends java.util.PrimitiveIterator.OfDouble {
    @Override
    double nextDouble();

    @Override
    default Double next() {
        return Double.valueOf(nextDouble());
    }

    @Override
    default void forEachRemaining(Consumer<? super Double> action) {
        forEachRemaining(action instanceof java.util.function.DoubleConsumer ? (java.util.function.DoubleConsumer) action : (java.util.function.DoubleConsumer) action::accept);
    }

    /** Skips n elements (or as many as there are): how many were skipped. */
    default int skip(int n) {
        if (n < 0) throw new IllegalArgumentException("Argument must be nonnegative: " + n);
        int i = n;
        while (i-- != 0 && hasNext()) nextDouble();
        return n - i - 1;
    }
}
