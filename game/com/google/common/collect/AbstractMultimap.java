package com.google.common.collect;

/**
 * The stand-in for Guava's AbstractMultimap: made, as HashMultimap.create makes one (Mekanism's construction makes one in
 * TransmitterNetworkRegistry's initializer); its other members, made from its signatures, refusing.
 */
abstract class AbstractMultimap implements com.google.common.collect.Multimap {
    AbstractMultimap() {}
    public boolean equals(java.lang.Object p0) {
        throw net.minecraft.HorizonRefused.of("com.google.common.collect.AbstractMultimap.equals");
    }
    public int hashCode() {
        throw net.minecraft.HorizonRefused.of("com.google.common.collect.AbstractMultimap.hashCode");
    }
    public java.lang.String toString() {
        throw net.minecraft.HorizonRefused.of("com.google.common.collect.AbstractMultimap.toString");
    }
}
