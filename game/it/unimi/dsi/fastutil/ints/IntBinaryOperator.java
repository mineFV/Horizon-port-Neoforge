package it.unimi.dsi.fastutil.ints;

/**
 * The stand-in for fastutil's IntBinaryOperator: an operator on two ints, Java's applyAsInt and the boxed apply as
 * fastutil's defaults give them (read in its bytecode; fastutil is Apache 2.0).
 */
@FunctionalInterface
public interface IntBinaryOperator extends java.util.function.BinaryOperator<Integer>, java.util.function.IntBinaryOperator {
    int apply(int x, int y);

    @Override
    default int applyAsInt(int x, int y) {
        return apply(x, y);
    }

    @Deprecated
    @Override
    default Integer apply(Integer x, Integer y) {
        return Integer.valueOf(apply(x.intValue(), y.intValue()));
    }
}
