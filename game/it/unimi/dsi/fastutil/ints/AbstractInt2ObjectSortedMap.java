package it.unimi.dsi.fastutil.ints;

import it.unimi.dsi.fastutil.objects.ObjectCollection;

/** The stand-in for fastutil's AbstractInt2ObjectSortedMap: its keys' and values' views aren't modelled. */
public abstract class AbstractInt2ObjectSortedMap<V> extends AbstractInt2ObjectMap<V> implements Int2ObjectSortedMap<V> {
    protected AbstractInt2ObjectSortedMap() {}

    @Override
    public IntSortedSet keySet() {
        throw new UnsupportedOperationException("a fastutil sorted map's keys as a view aren't modelled (horizon-port-neoforge)");
    }

    @Override
    public ObjectCollection<V> values() {
        throw new UnsupportedOperationException("a fastutil sorted map's values as a view aren't modelled (horizon-port-neoforge)");
    }
}
