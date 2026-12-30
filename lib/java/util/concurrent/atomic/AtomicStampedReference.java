package java.util.concurrent.atomic;

/**
 * The model of java.util.concurrent.atomic.AtomicStampedReference: wraps an immutable (ref, stamp)
 * holder inside an AtomicReference so updates to both fields are atomic.
 */
public class AtomicStampedReference<V> {
    private static final class Stamped<T> {
        final T ref;
        final int stamp;

        Stamped(T ref, int stamp) {
            this.ref = ref;
            this.stamp = stamp;
        }
    }

    private final AtomicReference<Stamped<V>> state;

    public AtomicStampedReference(V initialRef, int initialStamp) {
        this.state = new AtomicReference<>(new Stamped<>(initialRef, initialStamp));
    }

    public V getReference() {
        return state.get().ref;
    }

    public int getStamp() {
        return state.get().stamp;
    }

    public V get(int[] stampHolder) {
        Stamped<V> cur = state.get();
        stampHolder[0] = cur.stamp;
        return cur.ref;
    }

    public boolean weakCompareAndSet(V expectedReference, V newReference, int expectedStamp, int newStamp) {
        return compareAndSet(expectedReference, newReference, expectedStamp, newStamp);
    }

    public boolean compareAndSet(V expectedReference, V newReference, int expectedStamp, int newStamp) {
        Stamped<V> cur = state.get();
        return expectedReference == cur.ref
                && expectedStamp == cur.stamp
                && ((newReference == cur.ref && newStamp == cur.stamp)
                || state.compareAndSet(cur, new Stamped<>(newReference, newStamp)));
    }

    public void set(V newReference, int newStamp) {
        Stamped<V> cur = state.get();
        if (newReference != cur.ref || newStamp != cur.stamp) {
            state.set(new Stamped<>(newReference, newStamp));
        }
    }

    public boolean attemptStamp(V expectedReference, int newStamp) {
        Stamped<V> cur = state.get();
        return expectedReference == cur.ref
                && (newStamp == cur.stamp || state.compareAndSet(cur, new Stamped<>(expectedReference, newStamp)));
    }
}
