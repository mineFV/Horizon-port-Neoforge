package it.unimi.dsi.fastutil.longs;

/** The stand-in for fastutil's LongComparator: a comparator of ints, its boxed form comparing their values. */
@FunctionalInterface
public interface LongComparator extends java.util.Comparator<Long> {
    int compare(long k1, long k2);

    @Override
    default int compare(Long ok1, Long ok2) {
        return compare(ok1.longValue(), ok2.longValue());
    }
}
