package it.unimi.dsi.fastutil.ints;

/** The stand-in for fastutil's IntComparator: a comparator of ints, its boxed form comparing their values. */
@FunctionalInterface
public interface IntComparator extends java.util.Comparator<Integer> {
    int compare(int k1, int k2);

    @Override
    default int compare(Integer ok1, Integer ok2) {
        return compare(ok1.intValue(), ok2.intValue());
    }
}
