package java.lang;

/**
 * The model of java.lang.Object. hashCode is the object's identity, as the JVM's is (its value differs from a JVM's,
 * which differs from run to run anyway). clone is declared, so that javac clones the enums' values() as it does
 * against the JDK (without it, it copies them with System.arraycopy).
 */
public class Object {
    public Object() {}

    public native int hashCode();

    /** The object's class: one object for each type, the same as its class constant. */
    public final native Class<?> getClass();

    protected Object clone() throws CloneNotSupportedException {
        if (!(this instanceof Cloneable)) throw new CloneNotSupportedException(getClass().getName());
        return jClone();
    }

    /** Another object of its class, its fields' values the same. */
    private native Object jClone();

    public final void wait() throws InterruptedException {
        if (jWait(0L, 0, Thread.currentThread().threadId())) throw new InterruptedException();
    }

    public final void wait(long timeoutMillis) throws InterruptedException {
        if (timeoutMillis < 0) throw new IllegalArgumentException("timeout value is negative");
        if (jWait(timeoutMillis, 0, Thread.currentThread().threadId())) throw new InterruptedException();
    }

    public final void wait(long timeoutMillis, int nanos) throws InterruptedException {
        if (timeoutMillis < 0) throw new IllegalArgumentException("timeoutMillis value is negative");
        if (nanos < 0 || nanos > 999999) throw new IllegalArgumentException("nanosecond timeout value out of range");
        if (jWait(timeoutMillis, nanos, Thread.currentThread().threadId())) throw new InterruptedException();
    }

    public final void notify() {
        jNotify();
    }

    public final void notifyAll() {
        jNotify();
    }

    private native boolean jWait(long timeoutMillis, int nanos, long tid);

    private native void jNotify();

    public boolean equals(Object obj) {
        return this == obj;
    }

    public String toString() {
        return jClassName().concat("@").concat(Integer.toHexString(hashCode()));
    }

    /** The binary name of the object's class (`com.example.Foo$Bar`): what getClass().getName() gives. */
    final native String jClassName();
}
