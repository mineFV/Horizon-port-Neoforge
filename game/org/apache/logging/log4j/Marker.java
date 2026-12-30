package org.apache.logging.log4j;

import java.io.Serializable;

/** The stand-in for log4j's Marker: a name a message is marked with, under others. */
public interface Marker extends Serializable {
    Marker addParents(Marker... markers);

    boolean equals(Object obj);

    int hashCode();

    String getName();

    Marker[] getParents();

    boolean hasParents();

    boolean isInstanceOf(Marker m);

    boolean isInstanceOf(String name);

    boolean remove(Marker marker);

    Marker setParents(Marker... markers);
}
