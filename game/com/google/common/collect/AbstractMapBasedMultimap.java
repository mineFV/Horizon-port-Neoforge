package com.google.common.collect;

/**
 * The stand-in for Guava's AbstractMapBasedMultimap: made, as HashMultimap.create makes one (Mekanism's construction makes one in
 * TransmitterNetworkRegistry's initializer); its other members, made from its signatures, refusing.
 */
abstract class AbstractMapBasedMultimap extends com.google.common.collect.AbstractMultimap implements java.io.Serializable {
    /** The map holding each key's values (Guava's), kept: nothing reads it here yet. */
    private final java.util.Map map;

    protected AbstractMapBasedMultimap(java.util.Map map) {
        super();
        this.map = map;
    }
}
