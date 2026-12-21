package it.unimi.dsi.fastutil.longs;

/** The stand-in for fastutil's AbstractLong2LongFunction: its default return value. */
public abstract class AbstractLong2LongFunction implements Long2LongFunction, java.io.Serializable {
    private static final long serialVersionUID = -4940583368468432370L;

    protected long defRetValue;

    protected AbstractLong2LongFunction() {}

    @Override
    public void defaultReturnValue(long rv) {
        defRetValue = rv;
    }

    @Override
    public long defaultReturnValue() {
        return defRetValue;
    }
}
