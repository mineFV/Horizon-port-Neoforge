package java.util;

import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * The model of java.util.PriorityQueue: array-backed binary min-heap with fail-fast iterator (preserving
 * visibility of elements moved during iterator removal via a deferred queue).
 */
public class PriorityQueue<E> extends AbstractQueue<E> implements java.io.Serializable {
    private static final int INITIAL_SLOTS = 11;

    private Object[] heap;
    private int count;
    private final Comparator<? super E> order;
    private transient int modVersion;

    public PriorityQueue() {
        this(INITIAL_SLOTS, null);
    }

    public PriorityQueue(int initialCapacity) {
        this(initialCapacity, null);
    }

    public PriorityQueue(Comparator<? super E> comparator) {
        this(INITIAL_SLOTS, comparator);
    }

    public PriorityQueue(int initialCapacity, Comparator<? super E> comparator) {
        if (initialCapacity < 1) throw new IllegalArgumentException();
        this.heap = new Object[initialCapacity];
        this.order = comparator;
    }

    @SuppressWarnings("unchecked")
    public PriorityQueue(Collection<? extends E> c) {
        if (c instanceof SortedSet<?> ss) {
            this.order = (Comparator<? super E>) ss.comparator();
            populateSorted(ss);
        } else if (c instanceof PriorityQueue<?> pq) {
            this.order = (Comparator<? super E>) pq.comparator();
            populateFromHeap(pq);
        } else {
            this.order = null;
            populateUnsorted(c);
        }
    }

    @SuppressWarnings("unchecked")
    public PriorityQueue(PriorityQueue<? extends E> c) {
        this.order = (Comparator<? super E>) c.comparator();
        populateFromHeap(c);
    }

    @SuppressWarnings("unchecked")
    public PriorityQueue(SortedSet<? extends E> c) {
        this.order = (Comparator<? super E>) c.comparator();
        populateSorted(c);
    }

    private void populateSorted(Collection<?> c) {
        Object[] raw = c.toArray();
        for (Object o : raw) {
            if (o == null) throw new NullPointerException();
        }
        this.heap = raw.length == 0 ? new Object[1] : Arrays.copyOfObjects(raw, raw.length);
        this.count = raw.length;
    }

    private void populateFromHeap(PriorityQueue<?> pq) {
        if (pq.getClass() == PriorityQueue.class) {
            this.heap = pq.toArray();
            if (this.heap.length == 0) this.heap = new Object[1];
            this.count = pq.count;
        } else {
            populateUnsorted(pq);
        }
    }

    private void populateUnsorted(Collection<?> c) {
        Object[] raw = c.toArray();
        for (Object o : raw) {
            if (o == null) throw new NullPointerException();
        }
        this.count = raw.length;
        this.heap = raw.length == 0 ? new Object[1] : Arrays.copyOfObjects(raw, raw.length);
        rebuildHeap();
    }

    @SuppressWarnings("unchecked")
    private int compareItems(Object a, Object b) {
        if (order != null) return order.compare((E) a, (E) b);
        return ((Comparable<? super E>) a).compareTo((E) b);
    }

    private void growHeap(int minCap) {
        int oldCap = heap.length;
        int nextCap = oldCap + (oldCap < 64 ? oldCap + 2 : (oldCap >>> 1));
        if (nextCap < minCap) nextCap = minCap;
        heap = Arrays.copyOf(heap, nextCap);
    }

    private void bubbleUp(int pos, E item) {
        while (pos > 0) {
            int parent = (pos - 1) >>> 1;
            Object pVal = heap[parent];
            if (compareItems(item, pVal) >= 0) break;
            heap[pos] = pVal;
            pos = parent;
        }
        heap[pos] = item;
    }

    private void sinkDown(int pos, Object item) {
        int half = count >>> 1;
        while (pos < half) {
            int child = (pos << 1) + 1;
            Object best = heap[child];
            int right = child + 1;
            if (right < count && compareItems(best, heap[right]) > 0) {
                child = right;
                best = heap[right];
            }
            if (compareItems(item, best) <= 0) break;
            heap[pos] = best;
            pos = child;
        }
        heap[pos] = item;
    }

    private void rebuildHeap() {
        for (int i = (count >>> 1) - 1; i >= 0; i--) {
            sinkDown(i, heap[i]);
        }
    }

    @Override
    public boolean add(E e) {
        return offer(e);
    }

    @Override
    public boolean offer(E e) {
        if (e == null) throw new NullPointerException();
        modVersion++;
        int pos = count;
        if (pos >= heap.length) growHeap(pos + 1);
        count = pos + 1;
        bubbleUp(pos, e);
        return true;
    }

    @Override
    @SuppressWarnings("unchecked")
    public E peek() {
        return count == 0 ? null : (E) heap[0];
    }

    @Override
    @SuppressWarnings("unchecked")
    public E poll() {
        if (count == 0) return null;
        modVersion++;
        E root = (E) heap[0];
        int last = --count;
        Object tail = heap[last];
        heap[last] = null;
        if (last > 0) sinkDown(0, tail);
        return root;
    }

    private int findSlot(Object o) {
        if (o != null) {
            for (int i = 0; i < count; i++) {
                if (o.equals(heap[i])) return i;
            }
        }
        return -1;
    }

    /** Removes element at slot; returns the displaced element if it bubbled up ahead of slot, else null. */
    @SuppressWarnings("unchecked")
    private E deleteAt(int slot) {
        modVersion++;
        int last = --count;
        if (last == slot) {
            heap[slot] = null;
            return null;
        }
        E tail = (E) heap[last];
        heap[last] = null;
        sinkDown(slot, tail);
        if (heap[slot] == tail) {
            bubbleUp(slot, tail);
            if (heap[slot] != tail) return tail;
        }
        return null;
    }

    @Override
    public boolean remove(Object o) {
        int slot = findSlot(o);
        if (slot < 0) return false;
        deleteAt(slot);
        return true;
    }

    @Override
    public boolean contains(Object o) {
        return findSlot(o) >= 0;
    }

    @Override
    public Object[] toArray() {
        return Arrays.copyOfObjects(heap, count);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        T[] out = a.length >= count ? a : (T[]) Arrays.newArrayLike(a, count);
        System.arraycopy(heap, 0, out, 0, count);
        if (out.length > count) out[count] = null;
        return out;
    }

    @Override
    public int size() {
        return count;
    }

    @Override
    public void clear() {
        modVersion++;
        for (int i = 0; i < count; i++) heap[i] = null;
        count = 0;
    }

    public Comparator<? super E> comparator() {
        return order;
    }

    @Override
    public Iterator<E> iterator() {
        return new HeapIterator();
    }

    private final class HeapIterator implements Iterator<E> {
        private int cursor;
        private int lastSlot = -1;
        private ArrayDeque<E> displaced;
        private E lastDisplaced;
        private int seenVersion = modVersion;

        @Override
        public boolean hasNext() {
            return cursor < count || (displaced != null && !displaced.isEmpty());
        }

        @Override
        @SuppressWarnings("unchecked")
        public E next() {
            if (modVersion != seenVersion) throw new ConcurrentModificationException();
            if (cursor < count) {
                lastSlot = cursor;
                return (E) heap[cursor++];
            }
            if (displaced != null) {
                lastSlot = -1;
                lastDisplaced = displaced.poll();
                if (lastDisplaced != null) return lastDisplaced;
            }
            throw new NoSuchElementException();
        }

        @Override
        public void remove() {
            if (modVersion != seenVersion) throw new ConcurrentModificationException();
            if (lastSlot != -1) {
                E moved = deleteAt(lastSlot);
                lastSlot = -1;
                if (moved == null) {
                    cursor--;
                } else {
                    if (displaced == null) displaced = new ArrayDeque<>();
                    displaced.add(moved);
                }
            } else if (lastDisplaced != null) {
                // Remove the displaced element by identity to match exact instance visited.
                for (int i = 0; i < count; i++) {
                    if (heap[i] == lastDisplaced) {
                        deleteAt(i);
                        break;
                    }
                }
                lastDisplaced = null;
            } else {
                throw new IllegalStateException();
            }
            seenVersion = modVersion;
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean removeIf(Predicate<? super E> filter) {
        Objects.requireNonNull(filter);
        int write = 0;
        boolean changed = false;
        for (int read = 0; read < count; read++) {
            E item = (E) heap[read];
            if (filter.test(item)) {
                changed = true;
            } else {
                heap[write++] = item;
            }
        }
        if (!changed) return false;
        for (int i = write; i < count; i++) heap[i] = null;
        count = write;
        modVersion++;
        rebuildHeap();
        return true;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        Objects.requireNonNull(c);
        return removeIf(c::contains);
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        Objects.requireNonNull(c);
        return removeIf(e -> !c.contains(e));
    }

    @Override
    @SuppressWarnings("unchecked")
    public void forEach(Consumer<? super E> action) {
        Objects.requireNonNull(action);
        int expected = modVersion;
        int n = count;
        for (int i = 0; i < n && modVersion == expected; i++) {
            action.accept((E) heap[i]);
        }
        if (modVersion != expected) throw new ConcurrentModificationException();
    }

    @Override
    public final Spliterator<E> spliterator() {
        return new HeapSpliterator(0, -1, 0);
    }

    private final class HeapSpliterator implements Spliterator<E> {
        private int pos;
        private int fence;
        private int expectedMod;

        HeapSpliterator(int origin, int fence, int expectedMod) {
            this.pos = origin;
            this.fence = fence;
            this.expectedMod = expectedMod;
        }

        private int end() {
            int hi = fence;
            if (hi < 0) {
                expectedMod = modVersion;
                hi = fence = count;
            }
            return hi;
        }

        @Override
        public Spliterator<E> trySplit() {
            int hi = end(), lo = pos, mid = (lo + hi) >>> 1;
            if (lo >= mid) return null;
            pos = mid;
            return new HeapSpliterator(lo, mid, expectedMod);
        }

        @Override
        @SuppressWarnings("unchecked")
        public boolean tryAdvance(Consumer<? super E> action) {
            Objects.requireNonNull(action);
            if (pos < end()) {
                E item = (E) heap[pos++];
                if (item == null || modVersion != expectedMod) throw new ConcurrentModificationException();
                action.accept(item);
                return true;
            }
            return false;
        }

        @Override
        @SuppressWarnings("unchecked")
        public void forEachRemaining(Consumer<? super E> action) {
            Objects.requireNonNull(action);
            int hi = end();
            int i = pos;
            pos = hi;
            for (; i < hi; i++) {
                E item = (E) heap[i];
                if (item == null) throw new ConcurrentModificationException();
                action.accept(item);
            }
            if (modVersion != expectedMod) throw new ConcurrentModificationException();
        }

        @Override
        public long estimateSize() {
            return end() - pos;
        }

        @Override
        public int characteristics() {
            return Spliterator.SIZED | Spliterator.SUBSIZED | Spliterator.NONNULL;
        }
    }
}
