package it.unimi.dsi.fastutil.bytes;

/** The stand-in for fastutil's AbstractByte2IntFunction: its default return value. */
public abstract class AbstractByte2IntFunction implements Byte2IntFunction, java.io.Serializable {
    protected int defRetValue;

    protected AbstractByte2IntFunction() {}

    @Override
    public void defaultReturnValue(int rv) {
        defRetValue = rv;
    }

    @Override
    public int defaultReturnValue() {
        return defRetValue;
    }
}
