package java.lang.reflect;

/** The model of java.lang.reflect.Array: an array's length and elements, whatever its type; arrays aren't made by it. */
public final class Array {
    private Array() {}

    private static RuntimeException none(Object array) {
        return array == null ? new NullPointerException() : new IllegalArgumentException("Argument is not an array");
    }

    public static int getLength(Object array) {
        if (array instanceof Object[] a) return a.length;
        if (array instanceof int[] a) return a.length;
        if (array instanceof long[] a) return a.length;
        if (array instanceof double[] a) return a.length;
        if (array instanceof float[] a) return a.length;
        if (array instanceof boolean[] a) return a.length;
        if (array instanceof byte[] a) return a.length;
        if (array instanceof char[] a) return a.length;
        if (array instanceof short[] a) return a.length;
        throw none(array);
    }

    /** As the JVM's own, whose exception says nothing. */
    private static void within(Object array, int index) {
        if (index < 0 || index >= getLength(array)) throw new ArrayIndexOutOfBoundsException();
    }

    public static Object get(Object array, int index) {
        within(array, index);
        if (array instanceof Object[] a) return a[index];
        if (array instanceof int[] a) return Integer.valueOf(a[index]);
        if (array instanceof long[] a) return Long.valueOf(a[index]);
        if (array instanceof double[] a) return Double.valueOf(a[index]);
        if (array instanceof float[] a) return Float.valueOf(a[index]);
        if (array instanceof boolean[] a) return Boolean.valueOf(a[index]);
        if (array instanceof byte[] a) return Byte.valueOf(a[index]);
        if (array instanceof char[] a) return Character.valueOf(a[index]);
        if (array instanceof short[] a) return Short.valueOf(a[index]);
        throw none(array);
    }

    private static IllegalArgumentException mismatch() {
        return new IllegalArgumentException("argument type mismatch");
    }

    public static void set(Object array, int index, Object value) {
        within(array, index);
        if (array instanceof Object[] a) {
            if (value != null && !array.getClass().getComponentType().isInstance(value)) throw new IllegalArgumentException("array element type mismatch");
            a[index] = value;
            return;
        }
        if (array == null || !array.getClass().isArray()) throw none(array);
        Class<?> type = array.getClass().getComponentType();
        try {
            if (array instanceof int[] a) a[index] = JarMembers.toInt(type, value);
            else if (array instanceof long[] a) a[index] = JarMembers.toLong(type, value);
            else if (array instanceof double[] a) a[index] = JarMembers.toDouble(type, value);
            else if (array instanceof float[] a) a[index] = JarMembers.toFloat(type, value);
            else if (array instanceof boolean[] a) a[index] = JarMembers.toInt(type, value) != 0;
            else if (array instanceof byte[] a) a[index] = (byte) JarMembers.toInt(type, value);
            else if (array instanceof char[] a) a[index] = (char) JarMembers.toInt(type, value);
            else if (array instanceof short[] a) a[index] = (short) JarMembers.toInt(type, value);
        } catch (IllegalArgumentException e) {
            throw mismatch();
        }
    }
}
