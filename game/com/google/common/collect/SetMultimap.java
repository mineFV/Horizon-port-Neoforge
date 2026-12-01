package com.google.common.collect;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public interface SetMultimap extends com.google.common.collect.Multimap {
    java.util.Set entries();
    boolean equals(java.lang.Object p0);
    java.util.Set get(java.lang.Object p0);
    java.util.Set removeAll(java.lang.Object p0);
}
