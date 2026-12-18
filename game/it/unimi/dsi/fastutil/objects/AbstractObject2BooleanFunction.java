package it.unimi.dsi.fastutil.objects;

/** The stand-in for fastutil's AbstractObject2BooleanFunction: its default return value. */
public abstract class AbstractObject2BooleanFunction<K> implements Object2BooleanFunction<K>, java.io.Serializable {
    protected boolean defRetValue;

    protected AbstractObject2BooleanFunction() {}

    @Override
    public void defaultReturnValue(boolean rv) {
        defRetValue = rv;
    }

    @Override
    public boolean defaultReturnValue() {
        return defRetValue;
    }
}
