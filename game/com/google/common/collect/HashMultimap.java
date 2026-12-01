package com.google.common.collect;

/**
 * The stand-in for Guava's HashMultimap: made, as HashMultimap.create makes one (Mekanism's construction makes one in
 * TransmitterNetworkRegistry's initializer); its other members, made from its signatures, refusing.
 */
public final class HashMultimap extends com.google.common.collect.HashMultimapGwtSerializationDependencies {
    private HashMultimap() {
        super(new java.util.HashMap<>());
    }
    public static com.google.common.collect.HashMultimap create() {
        return new HashMultimap();
    }
    public void clear() {
        throw net.minecraft.HorizonRefused.of("com.google.common.collect.HashMultimap.clear");
    }
    public boolean containsKey(java.lang.Object p0) {
        throw net.minecraft.HorizonRefused.of("com.google.common.collect.HashMultimap.containsKey");
    }
    public java.util.Set entries() {
        throw net.minecraft.HorizonRefused.of("com.google.common.collect.HashMultimap.entries");
    }
    public java.util.Set get(java.lang.Object p0) {
        throw net.minecraft.HorizonRefused.of("com.google.common.collect.HashMultimap.get");
    }
    public boolean put(java.lang.Object p0, java.lang.Object p1) {
        throw net.minecraft.HorizonRefused.of("com.google.common.collect.HashMultimap.put");
    }
    public boolean remove(java.lang.Object p0, java.lang.Object p1) {
        throw net.minecraft.HorizonRefused.of("com.google.common.collect.HashMultimap.remove");
    }
    public java.util.Set removeAll(java.lang.Object p0) {
        throw net.minecraft.HorizonRefused.of("com.google.common.collect.HashMultimap.removeAll");
    }
}
