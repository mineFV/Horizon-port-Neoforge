package com.google.common.collect;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public interface Multimap {
    void clear();
    boolean containsKey(java.lang.Object p0);
    boolean equals(java.lang.Object p0);
    java.util.Collection get(java.lang.Object p0);
    int hashCode();
    boolean put(java.lang.Object p0, java.lang.Object p1);
    boolean remove(java.lang.Object p0, java.lang.Object p1);
}
