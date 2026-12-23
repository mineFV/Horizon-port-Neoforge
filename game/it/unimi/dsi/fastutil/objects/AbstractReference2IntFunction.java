package it.unimi.dsi.fastutil.objects;

/**
 * The stand-in for fastutil's AbstractReference2IntFunction: AbstractObject2IntFunction's (see there) with its keys told apart by identity.
 * Observed against fastutil (FastutilMoreProbe).
 */
public abstract class AbstractReference2IntFunction<K> implements Reference2IntFunction<K>, java.io.Serializable {
    protected int defRetValue;

    protected AbstractReference2IntFunction() {}

    @Override
    public void defaultReturnValue(int rv) {
        defRetValue = rv;
    }

    @Override
    public int defaultReturnValue() {
        return defRetValue;
    }
}
