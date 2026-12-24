package org.apache.commons.lang3.mutable;

/** The stand-in for commons-lang3's Mutable. */
public interface Mutable<T> {
    T getValue();

    void setValue(T value);
}
