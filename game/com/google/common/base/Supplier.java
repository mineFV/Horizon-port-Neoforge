package com.google.common.base;

/** The stand-in for Guava's Supplier: Java's, under Guava's name. */
@FunctionalInterface
public interface Supplier<T> extends java.util.function.Supplier<T> {
    @Override
    T get();
}
