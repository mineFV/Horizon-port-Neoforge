package it.unimi.dsi.fastutil.objects;

/**
 * The stand-in for fastutil's AbstractReference2BooleanFunction: AbstractObject2BooleanFunction's (see there) with its keys told apart by identity.
 * Observed against fastutil (FastutilMoreProbe).
 */
public abstract class AbstractReference2BooleanFunction<K> implements Reference2BooleanFunction<K>, java.io.Serializable {
    protected boolean defRetValue;

    protected AbstractReference2BooleanFunction() {}

    @Override
    public void defaultReturnValue(boolean rv) {
        defRetValue = rv;
    }

    @Override
    public boolean defaultReturnValue() {
        return defRetValue;
    }
}
