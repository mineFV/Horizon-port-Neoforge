package java.lang.invoke;

/**
 * The model of java.lang.invoke.MethodHandle: something called with values, as MethodHandles makes it. A call of invokeExact or invoke, each of its own
 * descriptor in a class file, is the translator's to hand here (jInvoke), its values in their boxes. That the call's types are exactly the
 * handle's isn't checked: how many there are is.
 */
public abstract class MethodHandle {
    private final MethodType type;

    MethodHandle(MethodType type) {
        this.type = type;
    }

    public MethodType type() {
        return type;
    }

    /** What it does with those values, in their boxes; what it gives in its box, null for nothing. */
    abstract Object run(Object[] given) throws Throwable;

    /** Called by the translation. Not the JDK's API. */
    public final Object jInvoke(Object[] given) throws Throwable {
        if (given.length != type.parameterCount()) throw new WrongMethodTypeException("expected ".concat(type.toString()).concat(" but was called with ").concat(String.valueOf(given.length)));
        return run(given);
    }

    public final Object invokeExact(Object... args) throws Throwable {
        return jInvoke(args);
    }

    public final Object invoke(Object... args) throws Throwable {
        return jInvoke(args);
    }

    public Object invokeWithArguments(Object... arguments) throws Throwable {
        return jInvoke(arguments);
    }

    @Override
    public String toString() {
        return "MethodHandle".concat(type.toString());
    }
}
