package it.unimi.dsi.fastutil.longs;

/** The stand-in for fastutil's AbstractLong2ReferenceFunction: its default return value. */
public abstract class AbstractLong2ReferenceFunction<V> implements Long2ReferenceFunction<V>, java.io.Serializable {
    protected V defRetValue;

    protected AbstractLong2ReferenceFunction() {}

    @Override
    public void defaultReturnValue(V rv) {
        defRetValue = rv;
    }

    @Override
    public V defaultReturnValue() {
        return defRetValue;
    }
}
