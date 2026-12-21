package it.unimi.dsi.fastutil.ints;

/** The stand-in for fastutil's AbstractInt2IntFunction: its default return value. */
public abstract class AbstractInt2IntFunction implements Int2IntFunction, java.io.Serializable {
    private static final long serialVersionUID = -4940583368468432370L;

    protected int defRetValue;

    protected AbstractInt2IntFunction() {}

    @Override
    public void defaultReturnValue(int rv) {
        defRetValue = rv;
    }

    @Override
    public int defaultReturnValue() {
        return defRetValue;
    }
}
