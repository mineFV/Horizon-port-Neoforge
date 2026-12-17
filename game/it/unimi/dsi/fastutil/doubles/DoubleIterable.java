package it.unimi.dsi.fastutil.doubles;

import java.util.Objects;
import java.util.function.Consumer;

/** The stand-in for fastutil's DoubleIterable: its iterator is of doubles, and so is forEach where it can be. */
public interface DoubleIterable extends Iterable<Double> {
    @Override
    DoubleIterator iterator();

    default void forEach(java.util.function.DoubleConsumer action) {
        Objects.requireNonNull(action);
        iterator().forEachRemaining(action);
    }

    @Override
    default void forEach(Consumer<? super Double> action) {
        Objects.requireNonNull(action);
        forEach(action instanceof java.util.function.DoubleConsumer ? (java.util.function.DoubleConsumer) action : (java.util.function.DoubleConsumer) action::accept);
    }
}
