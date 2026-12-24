package it.unimi.dsi.fastutil.floats;

import it.unimi.dsi.fastutil.objects.ObjectCollection;
import java.util.Map;

/** The stand-in for fastutil's AbstractFloat2ObjectMap: what a map does with its entries isn't modelled. */
public abstract class AbstractFloat2ObjectMap<V> extends AbstractFloat2ObjectFunction<V> implements Float2ObjectMap<V>, java.io.Serializable {
    protected AbstractFloat2ObjectMap() {}

    static UnsupportedOperationException entries() {
        return new UnsupportedOperationException("the entries of a fastutil map of floats aren't modelled (horizon-port-neoforge)");
    }

    @Override
    public boolean containsKey(float k) {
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
    public FloatSet keySet() {
        throw entries();
    }

    @Override
    public ObjectCollection<V> values() {
        throw entries();
    }

    @Override
    public void putAll(Map<? extends Float, ? extends V> m) {
        for (Map.Entry<? extends Float, ? extends V> e : m.entrySet()) put(e.getKey(), e.getValue());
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
