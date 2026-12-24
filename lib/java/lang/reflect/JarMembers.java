package java.lang.reflect;

/**
 * The fields and methods of the mod's classes that its code finds by their names, each by a number, as the translator listed them (its
 * Reflection: those an annotation the mod looks for is on, those such an annotation names, those named beside their class where a method takes
 * both). Not the JDK's API: a mod, built against the JDK, can't call it.
 */
public final class JarMembers {
    private JarMembers() {}

    /** How many there are. */
    public static native int count();

    /** The class that declares it. */
    public static native Class<?> owner(int i);

    public static native String name(int i);

    /** Its access flags as its class file has them, 0x10000 more for a method. */
    public static native int access(int i);

    /** A field's type, or what a method gives, for -1; a method's parameters' types from 0, null past them. */
    public static native Class<?> type(int i, int which);

    // A field's value in an object, by what the JVM keeps it as: an int (a boolean, a byte, a char and a short too), a long, a float, a double, an object.
    public static native int getI(int i, Object of);

    public static native long getJ(int i, Object of);

    public static native float getF(int i, Object of);

    public static native double getD(int i, Object of);

    public static native Object getA(int i, Object of);

    public static native void putI(int i, Object of, int value);

    public static native void putJ(int i, Object of, long value);

    public static native void putF(int i, Object of, float value);

    public static native void putD(int i, Object of, double value);

    public static native void putA(int i, Object of, Object value);

    // A method called on an object, its one parameter (if it has one) the value of its kind among those given; what it gives, by its kind.
    public static native void callV(int i, Object on, Object a, int n, long l, float f, double d);

    public static native int callI(int i, Object on, Object a, int n, long l, float f, double d);

    public static native long callJ(int i, Object on, Object a, int n, long l, float f, double d);

    public static native float callF(int i, Object on, Object a, int n, long l, float f, double d);

    public static native double callD(int i, Object on, Object a, int n, long l, float f, double d);

    public static native Object callA(int i, Object on, Object a, int n, long l, float f, double d);

    /** The class of a name among those that own one of these, or that a scan of the mod names, initialized; null for any other. */
    public static native Class<?> named(String name);

    static UnsupportedOperationException unknown(Class<?> owner, String what, String name) {
        return new UnsupportedOperationException("the ".concat(what).concat(" ").concat(owner.getName()).concat(".").concat(name)
                .concat(" isn't among those the translation finds by their names (horizon-port-neoforge)"));
    }

    /** Whether a member of that number is its class's own, of that name, a method or a field. */
    static boolean is(int i, Class<?> owner, String name, boolean method) {
        return (access(i) & 0x10000) != 0 == method && owner(i) == owner && name(i).equals(name);
    }

    /** A value in the box of its primitive type, from the one of another that widens to it (as Field.set and a method handle take them). */
    static Object boxed(Class<?> type, int n) {
        return type == Boolean.TYPE ? Boolean.valueOf(n != 0) : type == Byte.TYPE ? Byte.valueOf((byte) n) : type == Character.TYPE ? Character.valueOf((char) n)
                : type == Short.TYPE ? Short.valueOf((short) n) : (Object) Integer.valueOf(n);
    }

    static IllegalArgumentException wrong(Class<?> type, Object value) {
        return new IllegalArgumentException("a ".concat(type.getName()).concat(" isn't a ").concat(value == null ? "null" : value.getClass().getName()));
    }

    /** Whether a value in its box is one of that primitive type, or widens to it. */
    static boolean fits(Class<?> type, Object value) {
        try {
            if (type == Long.TYPE) toLong(type, value);
            else if (type == Float.TYPE) toFloat(type, value);
            else if (type == Double.TYPE) toDouble(type, value);
            else toInt(type, value);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    static int toInt(Class<?> type, Object value) {
        if (type == Boolean.TYPE && value instanceof Boolean b) return b.booleanValue() ? 1 : 0;
        if (type == Byte.TYPE && value instanceof Byte b) return b.byteValue();
        if (type == Character.TYPE && value instanceof Character c) return c.charValue();
        if (type == Short.TYPE && (value instanceof Short || value instanceof Byte)) return ((Number) value).intValue();
        if (type == Integer.TYPE) {
            if (value instanceof Integer || value instanceof Short || value instanceof Byte) return ((Number) value).intValue();
            if (value instanceof Character c) return c.charValue();
        }
        throw wrong(type, value);
    }

    static long toLong(Class<?> type, Object value) {
        if (value instanceof Long l) return l.longValue();
        return toInt(Integer.TYPE, value);
    }

    static float toFloat(Class<?> type, Object value) {
        if (value instanceof Float f) return f.floatValue();
        return toLong(type, value);
    }

    static double toDouble(Class<?> type, Object value) {
        if (value instanceof Double d) return d.doubleValue();
        return toFloat(type, value);
    }
}
