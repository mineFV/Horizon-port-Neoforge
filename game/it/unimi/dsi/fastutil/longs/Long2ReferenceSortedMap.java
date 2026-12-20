package it.unimi.dsi.fastutil.longs;

/** The stand-in for fastutil's Long2ReferenceSortedMap: a Long2ReferenceMap that is a SortedMap (its sorted views aren't modelled). */
public interface Long2ReferenceSortedMap<V> extends Long2ReferenceMap<V>, java.util.SortedMap<Long, V> {
}
