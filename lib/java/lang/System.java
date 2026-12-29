package java.lang;

/**
 * The model of java.lang.System: arraycopy, the time, identity hashes, the output and the errors (out, err).
 * The properties are the system's own few (its separators, the folder it runs in), those of the JVM itself refused, any other unset until it is set.
 * Not modelled: in, the whole of the properties at once, the environment, exit.
 */
public final class System {
    public static final java.io.PrintStream out = java.io.PrintStream.jOf(false), err = java.io.PrintStream.jOf(true);

    private System() {}

    public static native void arraycopy(Object src, int srcPos, Object dest, int destPos, int length);

    /** The milliseconds since 1970-01-01T00:00Z, by the machine's clock. */
    public static native long currentTimeMillis();

    /** Nanoseconds from an origin of the run's own (the JDK's is arbitrary too). */
    public static native long nanoTime();

    /** Those set since. */
    private static final java.util.HashMap<String, String> SET = new java.util.HashMap<>();

    private static void checked(String key) {
        if (key == null) throw new NullPointerException("key can't be null");
        if (key.isEmpty()) throw new IllegalArgumentException("key can't be empty");
    }

    public static String getProperty(String key) {
        checked(key);
        synchronized (SET) {
            if (SET.containsKey(key)) return SET.get(key);
        }
        String own = jProperty(key);
        if (own != null) return own;
        if (key.startsWith("java.") || key.startsWith("sun.") || key.startsWith("jdk.")) throw new UnsupportedOperationException("no JVM runs here to say what " + key + " is (horizon-port-neoforge)");
        return null;
    }

    public static String getProperty(String key, String def) {
        String value = getProperty(key);
        return value == null ? def : value;
    }

    public static String setProperty(String key, String value) {
        String before = getProperty(key);
        if (value == null) throw new NullPointerException();
        synchronized (SET) {
            SET.put(key, value);
        }
        return before;
    }

    public static String clearProperty(String key) {
        String before = getProperty(key);
        synchronized (SET) {
            SET.put(key, null);
        }
        return before;
    }

    public static String lineSeparator() {
        return jProperty("line.separator");
    }

    /** What the system itself says; null for any other. */
    private static native String jProperty(String key);

    public static int identityHashCode(Object x) {
        return x == null ? 0 : jIdentity(x);
    }

    /** Object.hashCode's identity, whatever the class's own hashCode is. */
    private static native int jIdentity(Object x);
}
