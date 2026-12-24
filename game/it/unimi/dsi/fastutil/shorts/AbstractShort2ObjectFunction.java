package it.unimi.dsi.fastutil.shorts;

/** The stand-in for fastutil's AbstractShort2ObjectFunction: its default return value. */
public abstract class AbstractShort2ObjectFunction<V> implements Short2ObjectFunction<V>, java.io.Serializable {
    protected V defRetValue;

    protected AbstractShort2ObjectFunction() {}

    @Override
    public void defaultReturnValue(V rv) {
        defRetValue = rv;
    }

    @Override
    public V defaultReturnValue() {
        return defRetValue;
    }
}
