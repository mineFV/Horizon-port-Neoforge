package com.google.common.base;

/**
 * The stand-in for Guava's Preconditions: checkState and checkArgument as Guava documents them (an exception whose
 * message is String.valueOf the one given, observed); its other members, made from its signatures, refusing.
 */
public final class Preconditions {
    private Preconditions() {}
    public static void checkArgument(boolean expression, java.lang.Object errorMessage) {
        if (!expression) throw new IllegalArgumentException(String.valueOf(errorMessage));
    }
    public static java.lang.Object checkNotNull(java.lang.Object p0, java.lang.Object p1) {
        throw net.minecraft.HorizonRefused.of("com.google.common.base.Preconditions.checkNotNull");
    }
    public static java.lang.Object checkNotNull(java.lang.Object p0, java.lang.String p1, java.lang.Object p2) {
        throw net.minecraft.HorizonRefused.of("com.google.common.base.Preconditions.checkNotNull");
    }
    public static void checkState(boolean expression, java.lang.Object errorMessage) {
        if (!expression) throw new IllegalStateException(String.valueOf(errorMessage));
    }
}
