package com.google.common.base;

/** The stand-in for Guava's Function: Java's own, under Guava's name. */
@FunctionalInterface
public interface Function<F, T> extends java.util.function.Function<F, T> {
    @Override
    T apply(F input);

    @Override
    boolean equals(Object object);
}
