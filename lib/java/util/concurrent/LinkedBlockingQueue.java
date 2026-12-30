package java.util.concurrent;

import java.io.Serializable;
import java.util.AbstractQueue;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * The model of java.util.concurrent.LinkedBlockingQueue: optionally bounded FIFO blocking queue
 * backed by a dynamically growing ring buffer (avoiding node allocations and cycles).
 */
public class LinkedBlockingQueue<E> extends AbstractQueue<E> implements BlockingQueue<E>, Serializable {
    private final int capacity;
    private Object[] ring;
    private int head;
    private int count;
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition notEmpty = lock.newCondition();
    private final Condition notFull = lock.newCondition();

    public LinkedBlockingQueue() {
        this(Integer.MAX_VALUE);
    }

    public LinkedBlockingQueue(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException();
        this.capacity = capacity;
        this.ring = new Object[Math.min(16, capacity)];
    }

    public LinkedBlockingQueue(Collection<? extends E> c) {
        this(Integer.MAX_VALUE);
        Objects.requireNonNull(c);
        lock.lock();
        try {
            for (E e : c) {
                Objects.requireNonNull(e);
                if (count == capacity) throw new IllegalStateException("Queue full");
                pushBack(e);
            }
        } finally {
            lock.unlock();
        }
    }

    private int indexAt(int offset) {
        int idx = head + offset;
        return idx < ring.length ? idx : idx - ring.length;
    }

    private void ensureRoom() {
        if (count < ring.length) return;
        int next = ring.length >= (capacity >> 1) ? capacity : Math.max(16, ring.length * 2);
        Object[] grown = new Object[next];
        for (int i = 0; i < count; i++) grown[i] = ring[indexAt(i)];
        ring = grown;
        head = 0;
    }

    private void pushBack(E e) {
        ensureRoom();
        ring[indexAt(count)] = e;
        count++;
        notEmpty.signal();
    }

    @SuppressWarnings("unchecked")
    private E popFront() {
        E e = (E) ring[head];
        ring[head] = null;
        if (++head == ring.length) head = 0;
        count--;
        notFull.signal();
        return e;
    }

    private void removeOffset(int off) {
        for (int i = off; i < count - 1; i++) {
            ring[indexAt(i)] = ring[indexAt(i + 1)];
        }
        ring[indexAt(count - 1)] = null;
        count--;
        notFull.signal();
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
        lock.lock();
        try {
            return capacity - count;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void put(E e) throws InterruptedException {
        Objects.requireNonNull(e);
        lock.lockInterruptibly();
        try {
            while (count == capacity) notFull.await();
            pushBack(e);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean offer(E e, long timeout, TimeUnit unit) throws InterruptedException {
        Objects.requireNonNull(e);
        Objects.requireNonNull(unit);
        long nanos = unit.toNanos(timeout);
        lock.lockInterruptibly();
        try {
            while (count == capacity) {
                if (nanos <= 0L) return false;
                nanos = notFull.awaitNanos(nanos);
            }
            pushBack(e);
            return true;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean offer(E e) {
        Objects.requireNonNull(e);
        lock.lock();
        try {
            if (count == capacity) return false;
            pushBack(e);
            return true;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public E take() throws InterruptedException {
        lock.lockInterruptibly();
        try {
            while (count == 0) notEmpty.await();
            return popFront();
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
            return popFront();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public E poll() {
        lock.lock();
        try {
            return count == 0 ? null : popFront();
        } finally {
            lock.unlock();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public E peek() {
        lock.lock();
        try {
            return count == 0 ? null : (E) ring[head];
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean remove(Object o) {
        if (o == null) return false;
        lock.lock();
        try {
            for (int i = 0; i < count; i++) {
                if (o.equals(ring[indexAt(i)])) {
                    removeOffset(i);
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
                if (o.equals(ring[indexAt(i)])) return true;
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
            Object[] out = new Object[count];
            for (int i = 0; i < count; i++) out[i] = ring[indexAt(i)];
            return out;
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
            for (int i = 0; i < count; i++) out[i] = (T) ring[indexAt(i)];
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
            for (int i = 0; i < count; i++) ring[indexAt(i)] = null;
            head = 0;
            count = 0;
            notFull.signalAll();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public int drainTo(Collection<? super E> c) {
        return drainTo(c, Integer.MAX_VALUE);
    }

    @Override
    @SuppressWarnings("unchecked")
    public int drainTo(Collection<? super E> c, int maxElements) {
        Objects.requireNonNull(c);
        if (c == this) throw new IllegalArgumentException();
        if (maxElements <= 0) return 0;
        lock.lock();
        try {
            int n = Math.min(maxElements, count);
            int moved = 0;
            try {
                while (moved < n) {
                    E e = (E) ring[head];
                    c.add(e);
                    ring[head] = null;
                    if (++head == ring.length) head = 0;
                    count--;
                    moved++;
                }
            } finally {
                if (moved > 0) notFull.signalAll();
            }
            return moved;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public Iterator<E> iterator() {
        return new SnapshotIter(toArray());
    }

    @Override
    public Spliterator<E> spliterator() {
        return Spliterators.spliterator(toArray(), Spliterator.ORDERED | Spliterator.NONNULL | Spliterator.CONCURRENT);
    }

    private boolean removeExact(Object target) {
        lock.lock();
        try {
            for (int i = 0; i < count; i++) {
                if (ring[indexAt(i)] == target) {
                    removeOffset(i);
                    return true;
                }
            }
            return false;
        } finally {
            lock.unlock();
        }
    }

    private final class SnapshotIter implements Iterator<E> {
        private final Object[] items;
        private int cursor;
        private Object last;

        SnapshotIter(Object[] items) {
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
