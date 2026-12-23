package it.unimi.dsi.fastutil.longs;

/**
 * The stand-in for fastutil's LongBinaryOperator: an operator on two longs, Java's applyAsLong and the boxed apply as
 * fastutil's defaults give them (read in its bytecode; fastutil is Apache 2.0).
 */
@FunctionalInterface
public interface LongBinaryOperator extends java.util.function.BinaryOperator<Long>, java.util.function.LongBinaryOperator {
    long apply(long x, long y);

    @Override
    default long applyAsLong(long x, long y) {
        return apply(x, y);
    }

    @Deprecated
    @Override
    default Long apply(Long x, Long y) {
        return Long.valueOf(apply(x.longValue(), y.longValue()));
    }
}
