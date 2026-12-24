package java.lang.invoke;

/** The model of java.lang.invoke.ConstantCallSite. */
public class ConstantCallSite extends CallSite {
    private final MethodHandle target;

    public ConstantCallSite(MethodHandle target) {
        if (target == null) throw new NullPointerException();
        this.target = target;
    }

    @Override
    public final MethodHandle getTarget() {
        return target;
    }
}
