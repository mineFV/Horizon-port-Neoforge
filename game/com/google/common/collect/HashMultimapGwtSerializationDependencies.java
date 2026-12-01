package com.google.common.collect;

/**
 * The stand-in for Guava's HashMultimapGwtSerializationDependencies: made, as HashMultimap.create makes one (Mekanism's construction makes one in
 * TransmitterNetworkRegistry's initializer); its other members, made from its signatures, refusing.
 */
abstract class HashMultimapGwtSerializationDependencies extends com.google.common.collect.AbstractSetMultimap {
    HashMultimapGwtSerializationDependencies(java.util.Map map) {
        super(map);
    }
}
