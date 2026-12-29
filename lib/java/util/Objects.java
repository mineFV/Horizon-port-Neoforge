package java.util;

import java.util.function.Supplier;

/** The model of java.util.Objects, with the JDK's messages. */
public final class Objects {
    private Objects() {}

    public static boolean equals(Object a, Object b) {
        return (a == b) || (a != null && a.equals(b));
    }

    public static boolean deepEquals(Object a, Object b) {
        if (a == b) return true;
        if (a == null || b == null) return false;
        return Arrays.deepEquals0(a, b);
    }

    public static int hashCode(Object o) {
        return o != null ? o.hashCode() : 0;
    }

    /** Arrays.hashCode of the values: 31 times the hash so far, plus each one's. */
    public static int hash(Object... values) {
        if (values == null) return 0;
        int result = 1;
        for (Object element : values) result = 31 * result + (element == null ? 0 : element.hashCode());
        return result;
    }

    public static String toString(Object o) {
        return String.valueOf(o);
    }

    public static String toString(Object o, String nullDefault) {
        return (o != null) ? o.toString() : nullDefault;
    }

    public static String toIdentityString(Object o) {
        requireNonNull(o);
        return o.getClass().getName().concat("@").concat(Integer.toHexString(System.identityHashCode(o)));
    }

    public static <T> int compare(T a, T b, Comparator<? super T> c) {
        return (a == b) ? 0 : c.compare(a, b);
    }

    public static boolean isNull(Object obj) {
        return obj == null;
    }

    public static boolean nonNull(Object obj) {
        return obj != null;
    }

    public static <T> T requireNonNull(T obj) {
        if (obj == null) throw new NullPointerException();
        return obj;
    }

    public static <T> T requireNonNull(T obj, String message) {
        if (obj == null) throw new NullPointerException(message);
        return obj;
    }

    public static <T> T requireNonNull(T obj, Supplier<String> messageSupplier) {
        if (obj == null) throw new NullPointerException(messageSupplier == null ? null : messageSupplier.get());
        return obj;
    }

    public static <T> T requireNonNullElse(T obj, T defaultObj) {
        return (obj != null) ? obj : requireNonNull(defaultObj, "defaultObj");
    }

    public static <T> T requireNonNullElseGet(T obj, Supplier<? extends T> supplier) {
        return (obj != null) ? obj : requireNonNull(requireNonNull(supplier, "supplier").get(), "supplier.get()");
    }

    /** The JDK's message: "Range [" from ", " from " + " size ") out of bounds for length " length. */
    public static int checkFromIndexSize(int fromIndex, int size, int length) {
        if ((length | fromIndex | size) < 0 || size > length - fromIndex) {
            throw new IndexOutOfBoundsException("Range [".concat(Integer.toString(fromIndex)).concat(", ").concat(Integer.toString(fromIndex)).concat(" + ")
                    .concat(Integer.toString(size)).concat(") out of bounds for length ").concat(Integer.toString(length)));
        }
        return fromIndex;
    }

    public static int checkFromToIndex(int fromIndex, int toIndex, int length) {
        if (fromIndex < 0 || fromIndex > toIndex || toIndex > length) {
            throw new IndexOutOfBoundsException("Range [".concat(Integer.toString(fromIndex)).concat(", ").concat(Integer.toString(toIndex))
                    .concat(") out of bounds for length ").concat(Integer.toString(length)));
        }
        return fromIndex;
    }

    public static int checkIndex(int index, int length) {
        if (index < 0 || index >= length) {
            throw new IndexOutOfBoundsException("Index ".concat(Integer.toString(index)).concat(" out of bounds for length ").concat(Integer.toString(length)));
        }
        return index;
    }

    public static long checkIndex(long index, long length) {
        if (index < 0 || index >= length) {
            throw new IndexOutOfBoundsException("Index ".concat(Long.toString(index)).concat(" out of bounds for length ").concat(Long.toString(length)));
        }
        return index;
    }

    public static long checkFromToIndex(long fromIndex, long toIndex, long length) {
        if (fromIndex < 0 || fromIndex > toIndex || toIndex > length) {
            throw new IndexOutOfBoundsException("Range [".concat(Long.toString(fromIndex)).concat(", ").concat(Long.toString(toIndex))
                    .concat(") out of bounds for length ").concat(Long.toString(length)));
        }
        return fromIndex;
    }

    public static long checkFromIndexSize(long fromIndex, long size, long length) {
        if ((length | fromIndex | size) < 0 || size > length - fromIndex) {
            throw new IndexOutOfBoundsException("Range [".concat(Long.toString(fromIndex)).concat(", ").concat(Long.toString(fromIndex)).concat(" + ")
                    .concat(Long.toString(size)).concat(") out of bounds for length ").concat(Long.toString(length)));
        }
        return fromIndex;
    }
}
