package java.lang.reflect;

/** The model of java.lang.reflect.AccessibleObject: a member of the mod's own is always there to its own code. */
public class AccessibleObject implements AnnotatedElement {
    private boolean accessible;

    @Deprecated
    protected AccessibleObject() {}

    public void setAccessible(boolean flag) {
        accessible = flag;
    }

    public final boolean trySetAccessible() {
        accessible = true;
        return true;
    }

    @Deprecated
    public boolean isAccessible() {
        return accessible;
    }
}
