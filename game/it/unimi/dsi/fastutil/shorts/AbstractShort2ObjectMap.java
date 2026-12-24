package it.unimi.dsi.fastutil.shorts;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

/** The stand-in for fastutil's AbstractShort2ObjectMap: what a map does with its entries isn't modelled. */
public abstract class AbstractShort2ObjectMap<V> extends AbstractShort2ObjectFunction<V> implements Short2ObjectMap<V>, java.io.Serializable {
    protected AbstractShort2ObjectMap() {}

    static UnsupportedOperationException entries() {
        return new UnsupportedOperationException("the entries of a fastutil map of shorts aren't modelled (horizon-port-neoforge)");
    }

    @Override
    public boolean containsKey(short k) {
        throw entries();
    }

    @Override
    public boolean containsValue(Object v) {
        throw entries();
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public Set<Short> keySet() {
        throw entries();
    }

    @Override
    public Collection<V> values() {
        throw entries();
    }

    @Override
    public void putAll(Map<? extends Short, ? extends V> m) {
        for (Map.Entry<? extends Short, ? extends V> e : m.entrySet()) put(e.getKey(), e.getValue());
    }

    @Override
    public int hashCode() {
        throw entries();
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof Map)) return false;
        throw entries();
    }

    @Override
    public String toString() {
        throw entries();
    }
}
