package java.lang.invoke;

/** The model of java.lang.invoke.CallSite: what holds a method handle. */
public abstract class CallSite {
    CallSite() {}

    public MethodType type() {
        return getTarget().type();
    }

    public abstract MethodHandle getTarget();
}
