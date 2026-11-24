package it.unimi.dsi.fastutil.ints;

/** The stand-in for fastutil's AbstractInt2ObjectFunction: its default return value. */
public abstract class AbstractInt2ObjectFunction<V> implements Int2ObjectFunction<V>, java.io.Serializable {
    protected V defRetValue;

    protected AbstractInt2ObjectFunction() {}

    @Override
    public void defaultReturnValue(V rv) {
        defRetValue = rv;
    }

    @Override
    public V defaultReturnValue() {
        return defRetValue;
    }
}
