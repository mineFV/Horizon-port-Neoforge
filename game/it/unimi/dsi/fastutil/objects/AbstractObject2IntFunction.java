package it.unimi.dsi.fastutil.objects;

/** The stand-in for fastutil's AbstractObject2IntFunction: its default return value, 0 until set. */
public abstract class AbstractObject2IntFunction<K> implements Object2IntFunction<K>, java.io.Serializable {
    protected int defRetValue;

    protected AbstractObject2IntFunction() {}

    @Override
    public void defaultReturnValue(int rv) {
        defRetValue = rv;
    }

    @Override
    public int defaultReturnValue() {
        return defRetValue;
    }
}
