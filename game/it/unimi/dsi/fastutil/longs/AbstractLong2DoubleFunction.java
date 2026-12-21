package it.unimi.dsi.fastutil.longs;

/** The stand-in for fastutil's AbstractLong2DoubleFunction: its default return value. */
public abstract class AbstractLong2DoubleFunction implements Long2DoubleFunction, java.io.Serializable {
    private static final long serialVersionUID = -4940583368468432370L;

    protected double defRetValue;

    protected AbstractLong2DoubleFunction() {}

    @Override
    public void defaultReturnValue(double rv) {
        defRetValue = rv;
    }

    @Override
    public double defaultReturnValue() {
        return defRetValue;
    }
}
