package com.google.common.collect;

/** The stand-in for Guava's Sets: a HashSet of these (observed, GuavaProbe: its table's size shows in its order). */
public final class Sets {
    private Sets() {}

    @SafeVarargs
    public static <E> java.util.HashSet<E> newHashSet(E... elements) {
        java.util.HashSet<E> set = new java.util.HashSet<>(elements.length < 3 ? elements.length + 1 : (int) Math.ceil(elements.length / 0.75));
        java.util.Collections.addAll(set, elements);
        return set;
    }
}
