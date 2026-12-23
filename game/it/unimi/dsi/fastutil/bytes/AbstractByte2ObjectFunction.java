package it.unimi.dsi.fastutil.bytes;

/** The stand-in for fastutil's AbstractByte2ObjectFunction: its default return value. */
public abstract class AbstractByte2ObjectFunction<V> implements Byte2ObjectFunction<V>, java.io.Serializable {
    protected V defRetValue;

    protected AbstractByte2ObjectFunction() {}

    @Override
    public void defaultReturnValue(V rv) {
        defRetValue = rv;
    }

    @Override
    public V defaultReturnValue() {
        return defRetValue;
    }
}
