package org.apache.logging.log4j.util;

/** The stand-in for log4j's TriConsumer: something done of three things. */
@FunctionalInterface
public interface TriConsumer<K, V, S> {
    void accept(K k, V v, S s);
}
