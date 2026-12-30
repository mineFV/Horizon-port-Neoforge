package java.util.concurrent.atomic;

/**
 * The model of java.util.concurrent.atomic.AtomicMarkableReference: wraps an immutable (ref, mark)
 * holder inside an AtomicReference so updates to both fields are atomic.
 */
public class AtomicMarkableReference<V> {
    private static final class Marked<T> {
        final T ref;
        final boolean mark;

        Marked(T ref, boolean mark) {
            this.ref = ref;
            this.mark = mark;
        }
    }

    private final AtomicReference<Marked<V>> state;

    public AtomicMarkableReference(V initialRef, boolean initialMark) {
        this.state = new AtomicReference<>(new Marked<>(initialRef, initialMark));
    }

    public V getReference() {
        return state.get().ref;
    }

    public boolean isMarked() {
        return state.get().mark;
    }

    public V get(boolean[] markHolder) {
        Marked<V> cur = state.get();
        markHolder[0] = cur.mark;
        return cur.ref;
    }

    public boolean weakCompareAndSet(V expectedReference, V newReference, boolean expectedMark, boolean newMark) {
        return compareAndSet(expectedReference, newReference, expectedMark, newMark);
    }

    public boolean compareAndSet(V expectedReference, V newReference, boolean expectedMark, boolean newMark) {
        Marked<V> cur = state.get();
        return expectedReference == cur.ref
                && expectedMark == cur.mark
                && ((newReference == cur.ref && newMark == cur.mark)
                || state.compareAndSet(cur, new Marked<>(newReference, newMark)));
    }

    public void set(V newReference, boolean newMark) {
        Marked<V> cur = state.get();
        if (newReference != cur.ref || newMark != cur.mark) {
            state.set(new Marked<>(newReference, newMark));
        }
    }

    public boolean attemptMark(V expectedReference, boolean newMark) {
        Marked<V> cur = state.get();
        return expectedReference == cur.ref
                && (newMark == cur.mark || state.compareAndSet(cur, new Marked<>(expectedReference, newMark)));
    }
}
