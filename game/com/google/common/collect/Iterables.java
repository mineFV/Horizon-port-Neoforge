package com.google.common.collect;

/** The stand-in for Guava's Iterables: two one after the other (Mekanism's recipes found by an item, then by its components). */
public final class Iterables {
    private Iterables() {}

    /** Both, one after the other, each walked again each time; null ones refused at once. */
    public static <T> Iterable<T> concat(Iterable<? extends T> a, Iterable<? extends T> b) {
        if (a == null || b == null) throw new NullPointerException();
        return new HorizonConcat<>(a, b);
    }
}
