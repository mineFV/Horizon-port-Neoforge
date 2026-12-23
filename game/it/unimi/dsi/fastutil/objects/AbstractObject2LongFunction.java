package it.unimi.dsi.fastutil.objects;

/** The stand-in for fastutil's AbstractObject2LongFunction: its default return value, 0 until set. */
public abstract class AbstractObject2LongFunction<K> implements Object2LongFunction<K>, java.io.Serializable {
    protected long defRetValue;

    protected AbstractObject2LongFunction() {}

    @Override
    public void defaultReturnValue(long rv) {
        defRetValue = rv;
    }

    @Override
    public long defaultReturnValue() {
        return defRetValue;
    }
}
