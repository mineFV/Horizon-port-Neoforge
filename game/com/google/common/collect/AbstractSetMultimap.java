package com.google.common.collect;

/**
 * The stand-in for Guava's AbstractSetMultimap: made, as HashMultimap.create makes one (Mekanism's construction makes one in
 * TransmitterNetworkRegistry's initializer); its other members, made from its signatures, refusing.
 */
abstract class AbstractSetMultimap extends com.google.common.collect.AbstractMapBasedMultimap implements com.google.common.collect.SetMultimap {
    protected AbstractSetMultimap(java.util.Map map) {
        super(map);
    }
    public boolean equals(java.lang.Object p0) {
        throw net.minecraft.HorizonRefused.of("com.google.common.collect.AbstractSetMultimap.equals");
    }
}
