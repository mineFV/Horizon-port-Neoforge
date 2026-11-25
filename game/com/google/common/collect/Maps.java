package com.google.common.collect;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public final class Maps {
    public Maps() {
        throw net.minecraft.HorizonRefused.of("com.google.common.collect.Maps.<init>");
    }
    public static java.util.Map transformValues(java.util.Map p0, com.google.common.base.Function p1) {
        throw net.minecraft.HorizonRefused.of("com.google.common.collect.Maps.transformValues");
    }

    /** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
    static abstract class IteratorBasedAbstractMap extends java.util.AbstractMap {
        public IteratorBasedAbstractMap() {
            super();
            throw net.minecraft.HorizonRefused.of("com.google.common.collect.Maps$IteratorBasedAbstractMap.<init>");
        }
        public void clear() {
            throw net.minecraft.HorizonRefused.of("com.google.common.collect.Maps$IteratorBasedAbstractMap.clear");
        }
        public java.util.Set entrySet() {
            throw net.minecraft.HorizonRefused.of("com.google.common.collect.Maps$IteratorBasedAbstractMap.entrySet");
        }
        public abstract int size();
    }
}
