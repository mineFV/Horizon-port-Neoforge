package java.util.concurrent;

import java.io.Serializable;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

/**
 * The model of java.util.concurrent.CopyOnWriteArrayList: lock-free reads and snapshot iterators over a
 * volatile backing array, with copy-on-write mutations guarded by an internal monitor.
 */
public class CopyOnWriteArrayList<E> implements List<E>, RandomAccess, Cloneable, Serializable {
    private static final Object[] EMPTY = new Object[0];

    private final transient Object mutationLock = new Object();
    private volatile transient Object[] snapshot;

    public CopyOnWriteArrayList() {
        this.snapshot = EMPTY;
    }

    public CopyOnWriteArrayList(Collection<? extends E> c) {
        if (c.getClass() == CopyOnWriteArrayList.class) {
            this.snapshot = ((CopyOnWriteArrayList<?>) c).snapshot;
        } else {
            Object[] raw = c.toArray();
            this.snapshot = raw.length == 0 ? EMPTY : Arrays.copyOf(raw, raw.length, Object[].class);
        }
    }

    public CopyOnWriteArrayList(E[] toCopyIn) {
        this.snapshot = Arrays.copyOf(toCopyIn, toCopyIn.length, Object[].class);
    }

    @Override
    public int size() {
        return snapshot.length;
    }

    @Override
    public boolean isEmpty() {
        return snapshot.length == 0;
    }

    private static int scanForward(Object target, Object[] arr, int from, int to) {
        if (target == null) {
            for (int i = from; i < to; i++) if (arr[i] == null) return i;
        } else {
            for (int i = from; i < to; i++) if (target.equals(arr[i])) return i;
        }
        return -1;
    }

    private static int scanBackward(Object target, Object[] arr, int from) {
        if (target == null) {
            for (int i = from; i >= 0; i--) if (arr[i] == null) return i;
        } else {
            for (int i = from; i >= 0; i--) if (target.equals(arr[i])) return i;
        }
        return -1;
    }

    @Override
    public boolean contains(Object o) {
        Object[] cur = snapshot;
        return scanForward(o, cur, 0, cur.length) >= 0;
    }

    @Override
    public int indexOf(Object o) {
        Object[] cur = snapshot;
        return scanForward(o, cur, 0, cur.length);
    }

    public int indexOf(E e, int index) {
        Object[] cur = snapshot;
        if (index < 0) {
            throw new ArrayIndexOutOfBoundsException("Index ".concat(Integer.toString(index))
                    .concat(" out of bounds for length ").concat(Integer.toString(cur.length)));
        }
        return scanForward(e, cur, index, cur.length);
    }

    @Override
    public int lastIndexOf(Object o) {
        Object[] cur = snapshot;
        return scanBackward(o, cur, cur.length - 1);
    }

    public int lastIndexOf(E e, int index) {
        Object[] cur = snapshot;
        if (index >= cur.length) {
            throw new ArrayIndexOutOfBoundsException("Index ".concat(Integer.toString(index))
                    .concat(" out of bounds for length ").concat(Integer.toString(cur.length)));
        }
        return scanBackward(e, cur, index);
    }

    @Override
    public Object clone() {
        try {
            @SuppressWarnings("unchecked")
            CopyOnWriteArrayList<E> copy = (CopyOnWriteArrayList<E>) super.clone();
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new InternalError(e);
        }
    }

    @Override
    public Object[] toArray() {
        Object[] cur = snapshot;
        return Arrays.copyOf(cur, cur.length);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        Object[] cur = snapshot;
        int n = cur.length;
        if (a.length < n) {
            T[] out = (T[]) Arrays.copyOf(cur, n, a.getClass());
            return out;
        }
        System.arraycopy(cur, 0, a, 0, n);
        if (a.length > n) a[n] = null;
        return a;
    }

    @Override
    @SuppressWarnings("unchecked")
    public E get(int index) {
        return (E) snapshot[index];
    }

    @Override
    @SuppressWarnings("unchecked")
    public E getFirst() {
        Object[] cur = snapshot;
        if (cur.length == 0) throw new NoSuchElementException();
        return (E) cur[0];
    }

    @Override
    @SuppressWarnings("unchecked")
    public E getLast() {
        Object[] cur = snapshot;
        if (cur.length == 0) throw new NoSuchElementException();
        return (E) cur[cur.length - 1];
    }

    @Override
    @SuppressWarnings("unchecked")
    public E set(int index, E element) {
        synchronized (mutationLock) {
            Object[] cur = snapshot;
            E old = (E) cur[index];
            if (old != element) {
                Object[] next = Arrays.copyOf(cur, cur.length);
                next[index] = element;
                snapshot = next;
            }
            return old;
        }
    }

    @Override
    public boolean add(E e) {
        synchronized (mutationLock) {
            Object[] cur = snapshot;
            Object[] next = Arrays.copyOf(cur, cur.length + 1);
            next[cur.length] = e;
            snapshot = next;
            return true;
        }
    }

    @Override
    public void add(int index, E element) {
        synchronized (mutationLock) {
            Object[] cur = snapshot;
            int n = cur.length;
            if (index < 0 || index > n) {
                throw new IndexOutOfBoundsException("Index: ".concat(Integer.toString(index))
                        .concat(", Size: ").concat(Integer.toString(n)));
            }
            Object[] next = new Object[n + 1];
            System.arraycopy(cur, 0, next, 0, index);
            next[index] = element;
            System.arraycopy(cur, index, next, index + 1, n - index);
            snapshot = next;
        }
    }

    @Override
    public void addFirst(E e) {
        add(0, e);
    }

    @Override
    public void addLast(E e) {
        add(e);
    }

    @Override
    @SuppressWarnings("unchecked")
    public E remove(int index) {
        synchronized (mutationLock) {
            Object[] cur = snapshot;
            int n = cur.length;
            E old = (E) cur[index];
            Object[] next = new Object[n - 1];
            System.arraycopy(cur, 0, next, 0, index);
            System.arraycopy(cur, index + 1, next, index, n - index - 1);
            snapshot = next;
            return old;
        }
    }

    @Override
    public E removeFirst() {
        synchronized (mutationLock) {
            if (snapshot.length == 0) throw new NoSuchElementException();
            return remove(0);
        }
    }

    @Override
    public E removeLast() {
        synchronized (mutationLock) {
            int n = snapshot.length;
            if (n == 0) throw new NoSuchElementException();
            return remove(n - 1);
        }
    }

    @Override
    public boolean remove(Object o) {
        synchronized (mutationLock) {
            Object[] cur = snapshot;
            int idx = scanForward(o, cur, 0, cur.length);
            if (idx < 0) return false;
            remove(idx);
            return true;
        }
    }

    public boolean addIfAbsent(E e) {
        Object[] cur = snapshot;
        if (scanForward(e, cur, 0, cur.length) >= 0) return false;
        synchronized (mutationLock) {
            cur = snapshot;
            if (scanForward(e, cur, 0, cur.length) >= 0) return false;
            Object[] next = Arrays.copyOf(cur, cur.length + 1);
            next[cur.length] = e;
            snapshot = next;
            return true;
        }
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        Object[] cur = snapshot;
        for (Object item : c) {
            if (scanForward(item, cur, 0, cur.length) < 0) return false;
        }
        return true;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        Objects.requireNonNull(c);
        synchronized (mutationLock) {
            return retainFiltered(e -> !c.contains(e));
        }
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        Objects.requireNonNull(c);
        synchronized (mutationLock) {
            return retainFiltered(c::contains);
        }
    }

    @SuppressWarnings("unchecked")
    private boolean retainFiltered(Predicate<Object> keep) {
        Object[] cur = snapshot;
        int n = cur.length;
        if (n == 0) return false;
        Object[] kept = new Object[n];
        int w = 0;
        for (int i = 0; i < n; i++) {
            if (keep.test(cur[i])) kept[w++] = cur[i];
        }
        if (w == n) return false;
        snapshot = Arrays.copyOf(kept, w);
        return true;
    }

    public int addAllAbsent(Collection<? extends E> c) {
        Object[] incoming = c.toArray();
        if (incoming.length == 0) return 0;
        synchronized (mutationLock) {
            Object[] cur = snapshot;
            Object[] extras = new Object[incoming.length];
            int added = 0;
            for (Object item : incoming) {
                if (scanForward(item, cur, 0, cur.length) < 0 && scanForward(item, extras, 0, added) < 0) {
                    extras[added++] = item;
                }
            }
            if (added > 0) {
                Object[] next = Arrays.copyOf(cur, cur.length + added);
                System.arraycopy(extras, 0, next, cur.length, added);
                snapshot = next;
            }
            return added;
        }
    }

    @Override
    public void clear() {
        synchronized (mutationLock) {
            snapshot = EMPTY;
        }
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        Object[] incoming = c.toArray();
        if (incoming.length == 0) return false;
        synchronized (mutationLock) {
            Object[] cur = snapshot;
            Object[] next = Arrays.copyOf(cur, cur.length + incoming.length);
            System.arraycopy(incoming, 0, next, cur.length, incoming.length);
            snapshot = next;
            return true;
        }
    }

    @Override
    public boolean addAll(int index, Collection<? extends E> c) {
        Object[] incoming = c.toArray();
        synchronized (mutationLock) {
            Object[] cur = snapshot;
            int n = cur.length;
            if (index < 0 || index > n) {
                throw new IndexOutOfBoundsException("Index: ".concat(Integer.toString(index))
                        .concat(", Size: ").concat(Integer.toString(n)));
            }
            if (incoming.length == 0) return false;
            Object[] next = new Object[n + incoming.length];
            System.arraycopy(cur, 0, next, 0, index);
            System.arraycopy(incoming, 0, next, index, incoming.length);
            System.arraycopy(cur, index, next, index + incoming.length, n - index);
            snapshot = next;
            return true;
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public void forEach(Consumer<? super E> action) {
        Objects.requireNonNull(action);
        for (Object item : snapshot) action.accept((E) item);
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean removeIf(Predicate<? super E> filter) {
        Objects.requireNonNull(filter);
        synchronized (mutationLock) {
            return retainFiltered(e -> !filter.test((E) e));
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public void replaceAll(UnaryOperator<E> operator) {
        Objects.requireNonNull(operator);
        synchronized (mutationLock) {
            Object[] cur = snapshot;
            Object[] next = new Object[cur.length];
            for (int i = 0; i < cur.length; i++) next[i] = operator.apply((E) cur[i]);
            snapshot = next;
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public void sort(Comparator<? super E> c) {
        synchronized (mutationLock) {
            Object[] cur = snapshot;
            Object[] next = Arrays.copyOf(cur, cur.length);
            Arrays.sort((E[]) next, c);
            snapshot = next;
        }
    }

    @Override
    public String toString() {
        return Arrays.toString(snapshot);
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof List<?> other)) return false;
        Object[] cur = snapshot;
        Iterator<?> it = other.iterator();
        for (Object item : cur) {
            if (!it.hasNext() || !Objects.equals(item, it.next())) return false;
        }
        return !it.hasNext();
    }

    @Override
    public int hashCode() {
        int h = 1;
        for (Object item : snapshot) h = 31 * h + (item == null ? 0 : item.hashCode());
        return h;
    }

    @Override
    public Iterator<E> iterator() {
        return new SnapshotCursor<>(snapshot, 0);
    }

    @Override
    public ListIterator<E> listIterator() {
        return new SnapshotCursor<>(snapshot, 0);
    }

    @Override
    public ListIterator<E> listIterator(int index) {
        Object[] cur = snapshot;
        if (index < 0 || index > cur.length) {
            throw new IndexOutOfBoundsException("Index: ".concat(Integer.toString(index))
                    .concat(", Size: ").concat(Integer.toString(cur.length)));
        }
        return new SnapshotCursor<>(cur, index);
    }

    private static final class SnapshotCursor<E> implements ListIterator<E> {
        private final Object[] snap;
        private int pos;

        SnapshotCursor(Object[] snap, int pos) {
            this.snap = snap;
            this.pos = pos;
        }

        @Override public boolean hasNext() { return pos < snap.length; }
        @Override public boolean hasPrevious() { return pos > 0; }
        @Override public int nextIndex() { return pos; }
        @Override public int previousIndex() { return pos - 1; }

        @Override
        @SuppressWarnings("unchecked")
        public E next() {
            if (pos >= snap.length) throw new NoSuchElementException();
            return (E) snap[pos++];
        }

        @Override
        @SuppressWarnings("unchecked")
        public E previous() {
            if (pos <= 0) throw new NoSuchElementException();
            return (E) snap[--pos];
        }

        @Override public void remove() { throw new UnsupportedOperationException(); }
        @Override public void set(E e) { throw new UnsupportedOperationException(); }
        @Override public void add(E e) { throw new UnsupportedOperationException(); }

        @Override
        @SuppressWarnings("unchecked")
        public void forEachRemaining(Consumer<? super E> action) {
            Objects.requireNonNull(action);
            while (pos < snap.length) action.accept((E) snap[pos++]);
        }
    }

    @Override
    public Spliterator<E> spliterator() {
        return Spliterators.spliterator(snapshot, Spliterator.IMMUTABLE | Spliterator.ORDERED);
    }

    @Override
    public List<E> subList(int fromIndex, int toIndex) {
        synchronized (mutationLock) {
            Object[] cur = snapshot;
            if (fromIndex < 0 || toIndex > cur.length || fromIndex > toIndex) {
                throw new IndexOutOfBoundsException();
            }
            return new CowSlice(cur, fromIndex, toIndex - fromIndex);
        }
    }

    @Override
    public List<E> reversed() {
        return List.super.reversed();
    }

    private final class CowSlice extends AbstractList<E> implements RandomAccess {
        private Object[] expectedSnap;
        private final int offset;
        private int length;

        CowSlice(Object[] expectedSnap, int offset, int length) {
            this.expectedSnap = expectedSnap;
            this.offset = offset;
            this.length = length;
        }

        private void verifySnapshot() {
            if (snapshot != expectedSnap) throw new ConcurrentModificationException();
        }

        @Override
        public int size() {
            synchronized (mutationLock) {
                verifySnapshot();
                return length;
            }
        }

        @Override
        @SuppressWarnings("unchecked")
        public E get(int index) {
            synchronized (mutationLock) {
                verifySnapshot();
                Objects.checkIndex(index, length);
                return (E) expectedSnap[offset + index];
            }
        }

        @Override
        public E set(int index, E element) {
            synchronized (mutationLock) {
                verifySnapshot();
                Objects.checkIndex(index, length);
                E old = CopyOnWriteArrayList.this.set(offset + index, element);
                expectedSnap = snapshot;
                return old;
            }
        }

        @Override
        public void add(int index, E element) {
            synchronized (mutationLock) {
                verifySnapshot();
                if (index < 0 || index > length) throw new IndexOutOfBoundsException();
                CopyOnWriteArrayList.this.add(offset + index, element);
                expectedSnap = snapshot;
                length++;
            }
        }

        @Override
        public E remove(int index) {
            synchronized (mutationLock) {
                verifySnapshot();
                Objects.checkIndex(index, length);
                E old = CopyOnWriteArrayList.this.remove(offset + index);
                expectedSnap = snapshot;
                length--;
                return old;
            }
        }

        @Override
        public void clear() {
            synchronized (mutationLock) {
                verifySnapshot();
                if (length == 0) return;
                Object[] cur = snapshot;
                Object[] next = new Object[cur.length - length];
                System.arraycopy(cur, 0, next, 0, offset);
                System.arraycopy(cur, offset + length, next, offset, cur.length - offset - length);
                snapshot = expectedSnap = next;
                length = 0;
            }
        }

        @Override
        public List<E> subList(int fromIndex, int toIndex) {
            synchronized (mutationLock) {
                verifySnapshot();
                if (fromIndex < 0 || toIndex > length || fromIndex > toIndex) {
                    throw new IndexOutOfBoundsException();
                }
                return new CowSlice(expectedSnap, offset + fromIndex, toIndex - fromIndex);
            }
        }
    }
}
