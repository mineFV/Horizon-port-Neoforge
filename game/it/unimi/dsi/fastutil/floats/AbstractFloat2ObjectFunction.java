package it.unimi.dsi.fastutil.floats;

/** The stand-in for fastutil's AbstractFloat2ObjectFunction: its default return value. */
public abstract class AbstractFloat2ObjectFunction<V> implements Float2ObjectFunction<V>, java.io.Serializable {
    protected V defRetValue;

    protected AbstractFloat2ObjectFunction() {}

    @Override
    public void defaultReturnValue(V rv) {
        defRetValue = rv;
    }

    @Override
    public V defaultReturnValue() {
        return defRetValue;
    }
}
