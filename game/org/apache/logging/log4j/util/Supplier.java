package org.apache.logging.log4j.util;

/** The stand-in for log4j's Supplier: what is logged, made when it is. */
@FunctionalInterface
public interface Supplier<T> {
    T get();
}
