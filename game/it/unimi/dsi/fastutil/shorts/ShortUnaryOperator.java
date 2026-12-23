package it.unimi.dsi.fastutil.shorts;

import java.util.function.IntUnaryOperator;
import java.util.function.UnaryOperator;

/** The stand-in for fastutil's ShortUnaryOperator: a short's operator, an int's too within a short's range (observed, FastutilMoreProbe). */
@FunctionalInterface
public interface ShortUnaryOperator extends UnaryOperator<Short>, IntUnaryOperator {
    short apply(short x);

    static ShortUnaryOperator identity() {
        return i -> i;
    }

    static ShortUnaryOperator negation() {
        return i -> (short) -i;
    }

    @Override
    default int applyAsInt(int x) {
        if (x < -32768 || 32767 < x) throw new IllegalArgumentException(x + " can't be represented as short (out of range)");
        return apply((short) x);
    }

    @Override
    default Short apply(Short x) {
        return Short.valueOf(apply(x.shortValue()));
    }
}
