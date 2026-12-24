package java.lang;

/**
 * The model of java.lang.System: arraycopy, the time, identity hashes, the output and the errors (out, err).
 * Not modelled: in, properties, the environment, exit.
 */
public final class System {
    public static final java.io.PrintStream out = java.io.PrintStream.jOf(false), err = java.io.PrintStream.jOf(true);

    private System() {}

    public static native void arraycopy(Object src, int srcPos, Object dest, int destPos, int length);

    /** The milliseconds since 1970-01-01T00:00Z, by the machine's clock. */
    public static native long currentTimeMillis();

    /** Nanoseconds from an origin of the run's own (the JDK's is arbitrary too). */
    public static native long nanoTime();

    public static int identityHashCode(Object x) {
        return x == null ? 0 : jIdentity(x);
    }

    /** Object.hashCode's identity, whatever the class's own hashCode is. */
    private static native int jIdentity(Object x);
}
