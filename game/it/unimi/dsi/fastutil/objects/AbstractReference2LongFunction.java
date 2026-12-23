package it.unimi.dsi.fastutil.objects;

/**
 * The stand-in for fastutil's AbstractReference2LongFunction: AbstractObject2LongFunction's (see there) with its keys told apart by identity.
 * Observed against fastutil (FastutilMoreProbe).
 */
public abstract class AbstractReference2LongFunction<K> implements Reference2LongFunction<K>, java.io.Serializable {
    protected long defRetValue;

    protected AbstractReference2LongFunction() {}

    @Override
    public void defaultReturnValue(long rv) {
        defRetValue = rv;
    }

    @Override
    public long defaultReturnValue() {
        return defRetValue;
    }
}
