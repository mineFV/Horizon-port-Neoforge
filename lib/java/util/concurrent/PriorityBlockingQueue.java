package java.util.concurrent;

import java.io.Serializable;
import java.util.AbstractQueue;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.SortedSet;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * The model of java.util.concurrent.PriorityBlockingQueue: unbounded thread-safe binary min-heap
 * guarded by a ReentrantLock and notEmpty Condition.
 */
public class PriorityBlockingQueue<E> extends AbstractQueue<E> implements BlockingQueue<E>, Serializable {
    private static final int DEFAULT_CAPACITY = 11;

    private Object[] heap;
    private int count;
    private final Comparator<? super E> comparator;
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition notEmpty = lock.newCondition();

    public PriorityBlockingQueue() {
        this(DEFAULT_CAPACITY, null);
    }

    public PriorityBlockingQueue(int initialCapacity) {
        this(initialCapacity, null);
    }

    public PriorityBlockingQueue(int initialCapacity, Comparator<? super E> comparator) {
        if (initialCapacity < 1) throw new IllegalArgumentException();
        this.comparator = comparator;
        this.heap = new Object[initialCapacity];
    }

    @SuppressWarnings("unchecked")
    public PriorityBlockingQueue(Collection<? extends E> c) {
        Objects.requireNonNull(c);
        if (c instanceof SortedSet<?> ss) {
            this.comparator = (Comparator<? super E>) ss.comparator();
        } else if (c instanceof PriorityBlockingQueue<?> pbq) {
            this.comparator = (Comparator<? super E>) pbq.comparator();
        } else if (c instanceof PriorityQueue<?> pq) {
            this.comparator = (Comparator<? super E>) pq.comparator();
        } else {
            this.comparator = null;
        }
        Object[] src = c.toArray();
        for (Object x : src) Objects.requireNonNull(x);
        this.heap = src.length == 0 ? new Object[DEFAULT_CAPACITY] : Arrays.copyOf(src, src.length, Object[].class);
        this.count = src.length;
        for (int i = (count >>> 1) - 1; i >= 0; i--) sink(i, (E) heap[i]);
    }

    @SuppressWarnings("unchecked")
    private int compareItems(E a, E b) {
        return comparator != null ? comparator.compare(a, b) : ((Comparable<? super E>) a).compareTo(b);
    }

    private void grow() {
        int oldCap = heap.length;
        int nextCap = oldCap + (oldCap < 64 ? oldCap + 2 : oldCap >> 1);
        if (nextCap < 0) nextCap = Integer.MAX_VALUE - 8;
        heap = Arrays.copyOf(heap, nextCap);
    }

    @SuppressWarnings("unchecked")
    private void bubbleUp(int k, E item) {
        while (k > 0) {
            int parent = (k - 1) >>> 1;
            E p = (E) heap[parent];
            if (compareItems(item, p) >= 0) break;
            heap[k] = p;
            k = parent;
        }
        heap[k] = item;
    }

    @SuppressWarnings("unchecked")
    private void sink(int k, E item) {
        int half = count >>> 1;
        while (k < half) {
            int child = (k << 1) + 1;
            E best = (E) heap[child];
            int right = child + 1;
            if (right < count && compareItems(best, (E) heap[right]) > 0) {
                child = right;
                best = (E) heap[right];
            }
            if (compareItems(item, best) <= 0) break;
            heap[k] = best;
            k = child;
        }
        heap[k] = item;
    }

    @SuppressWarnings("unchecked")
    private E popMin() {
        if (count == 0) return null;
        int last = --count;
        E result = (E) heap[0];
        E moved = (E) heap[last];
        heap[last] = null;
        if (last > 0) sink(0, moved);
        return result;
    }

    @SuppressWarnings("unchecked")
    private void removeAt(int idx) {
        int last = --count;
        if (idx == last) {
            heap[idx] = null;
            return;
        }
        E moved = (E) heap[last];
        heap[last] = null;
        sink(idx, moved);
        if (heap[idx] == moved) bubbleUp(idx, moved);
    }

    @Override
    public boolean add(E e) {
        return offer(e);
    }

    @Override
    public boolean offer(E e) {
        Objects.requireNonNull(e);
        lock.lock();
        try {
            if (count == heap.length) grow();
            bubbleUp(count, e);
            count++;
            notEmpty.signal();
            return true;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void put(E e) {
        offer(e);
    }

    @Override
    public boolean offer(E e, long timeout, TimeUnit unit) {
        return offer(e);
    }

    @Override
    public E poll() {
        lock.lock();
        try {
            return popMin();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public E take() throws InterruptedException {
        lock.lockInterruptibly();
        try {
            while (count == 0) notEmpty.await();
            return popMin();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public E poll(long timeout, TimeUnit unit) throws InterruptedException {
        Objects.requireNonNull(unit);
        long nanos = unit.toNanos(timeout);
        lock.lockInterruptibly();
        try {
            while (count == 0) {
                if (nanos <= 0L) return null;
                nanos = notEmpty.awaitNanos(nanos);
            }
            return popMin();
        } finally {
            lock.unlock();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public E peek() {
        lock.lock();
        try {
            return count == 0 ? null : (E) heap[0];
        } finally {
            lock.unlock();
        }
    }

    public Comparator<? super E> comparator() {
        return comparator;
    }

    @Override
    public int size() {
        lock.lock();
        try {
            return count;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public int remainingCapacity() {
        return Integer.MAX_VALUE;
    }

    @Override
    public boolean remove(Object o) {
        if (o == null) return false;
        lock.lock();
        try {
            for (int i = 0; i < count; i++) {
                if (o.equals(heap[i])) {
                    removeAt(i);
                    return true;
                }
            }
            return false;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean contains(Object o) {
        if (o == null) return false;
        lock.lock();
        try {
            for (int i = 0; i < count; i++) {
                if (o.equals(heap[i])) return true;
            }
            return false;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public Object[] toArray() {
        lock.lock();
        try {
            return Arrays.copyOf(heap, count);
        } finally {
            lock.unlock();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        lock.lock();
        try {
            T[] out = a.length >= count ? a : Arrays.copyOf(a, count);
            System.arraycopy(heap, 0, out, 0, count);
            if (out.length > count) out[count] = null;
            return out;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void clear() {
        lock.lock();
        try {
            for (int i = 0; i < count; i++) heap[i] = null;
            count = 0;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public int drainTo(Collection<? super E> c) {
        return drainTo(c, Integer.MAX_VALUE);
    }

    @Override
    public int drainTo(Collection<? super E> c, int maxElements) {
        Objects.requireNonNull(c);
        if (c == this) throw new IllegalArgumentException();
        if (maxElements <= 0) return 0;
        lock.lock();
        try {
            int n = Math.min(count, maxElements);
            for (int i = 0; i < n; i++) {
                c.add(popMin());
            }
            return n;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public Iterator<E> iterator() {
        return new HeapIter(toArray());
    }

    @Override
    public Spliterator<E> spliterator() {
        return Spliterators.spliterator(toArray(), Spliterator.NONNULL);
    }

    private void removeExact(Object target) {
        lock.lock();
        try {
            for (int i = 0; i < count; i++) {
                if (heap[i] == target) {
                    removeAt(i);
                    return;
                }
            }
        } finally {
            lock.unlock();
        }
    }

    private final class HeapIter implements Iterator<E> {
        private final Object[] items;
        private int cursor;
        private Object last;

        HeapIter(Object[] items) {
            this.items = items;
        }

        @Override
        public boolean hasNext() {
            return cursor < items.length;
        }

        @Override
        @SuppressWarnings("unchecked")
        public E next() {
            if (cursor >= items.length) throw new NoSuchElementException();
            last = items[cursor++];
            return (E) last;
        }

        @Override
        public void remove() {
            if (last == null) throw new IllegalStateException();
            Object target = last;
            last = null;
            removeExact(target);
        }
    }
}
