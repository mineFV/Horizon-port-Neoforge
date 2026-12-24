package org.apache.commons.lang3.tuple;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class Pair implements java.util.Map.Entry, java.lang.Comparable, java.io.Serializable {
    public Pair() {
        throw net.minecraft.HorizonRefused.of("org.apache.commons.lang3.tuple.Pair.<init>");
    }
    public boolean equals(java.lang.Object p0) {
        throw net.minecraft.HorizonRefused.of("org.apache.commons.lang3.tuple.Pair.equals");
    }
    public abstract java.lang.Object getLeft();
    public abstract java.lang.Object getRight();
    public int hashCode() {
        throw net.minecraft.HorizonRefused.of("org.apache.commons.lang3.tuple.Pair.hashCode");
    }
    public static org.apache.commons.lang3.tuple.Pair of(java.lang.Object p0, java.lang.Object p1) {
        throw net.minecraft.HorizonRefused.of("org.apache.commons.lang3.tuple.Pair.of");
    }
    public java.lang.String toString() {
        throw net.minecraft.HorizonRefused.of("org.apache.commons.lang3.tuple.Pair.toString");
    }
}
