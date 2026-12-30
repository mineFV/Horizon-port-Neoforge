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
 * The model of java.util.concurrent.ArrayBlockingQueue: fixed-capacity circular buffer guarded by
 * a ReentrantLock with notEmpty and notFull Conditions.
 */
public class ArrayBlockingQueue<E> extends AbstractQueue<E> implements BlockingQueue<E>, Serializable {
    private final Object[] ring;
    private int head;
    private int tail;
    private int count;
    private final ReentrantLock lock;
    private final Condition notEmpty;
    private final Condition notFull;

    public ArrayBlockingQueue(int capacity) {
        this(capacity, false);
    }

    public ArrayBlockingQueue(int capacity, boolean fair) {
        if (capacity <= 0) throw new IllegalArgumentException();
        this.ring = new Object[capacity];
        this.lock = new ReentrantLock(fair);
        this.notEmpty = lock.newCondition();
        this.notFull = lock.newCondition();
    }

    public ArrayBlockingQueue(int capacity, boolean fair, Collection<? extends E> c) {
        this(capacity, fair);
        Objects.requireNonNull(c);
        lock.lock();
        try {
            int i = 0;
            for (E e : c) {
                Objects.requireNonNull(e);
                if (i == capacity) throw new IllegalArgumentException();
                ring[i++] = e;
            }
            count = i;
            tail = i == capacity ? 0 : i;
        } finally {
            lock.unlock();
        }
    }

    private void appendItem(E e) {
        ring[tail] = e;
        if (++tail == ring.length) tail = 0;
        count++;
        notEmpty.signal();
    }

    @SuppressWarnings("unchecked")
    private E extractHead() {
        E e = (E) ring[head];
        ring[head] = null;
        if (++head == ring.length) head = 0;
        count--;
        notFull.signal();
        return e;
    }

    private void deleteAt(int pos) {
        if (pos == head) {
            ring[head] = null;
            if (++head == ring.length) head = 0;
            count--;
            notFull.signal();
            return;
        }
        int cur = pos;
        while (true) {
            int next = cur + 1 == ring.length ? 0 : cur + 1;
            if (next == tail) {
                ring[cur] = null;
                tail = cur;
                break;
            }
            ring[cur] = ring[next];
            cur = next;
        }
        count--;
        notFull.signal();
    }

    @Override
    public boolean add(E e) {
        return super.add(e);
    }

    @Override
    public boolean offer(E e) {
        Objects.requireNonNull(e);
        lock.lock();
        try {
            if (count == ring.length) return false;
            appendItem(e);
            return true;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void put(E e) throws InterruptedException {
        Objects.requireNonNull(e);
        lock.lockInterruptibly();
        try {
            while (count == ring.length) notFull.await();
            appendItem(e);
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
            while (count == ring.length) {
                if (nanos <= 0L) return false;
                nanos = notFull.awaitNanos(nanos);
            }
            appendItem(e);
            return true;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public E poll() {
        lock.lock();
        try {
            return count == 0 ? null : extractHead();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public E take() throws InterruptedException {
        lock.lockInterruptibly();
        try {
            while (count == 0) notEmpty.await();
            return extractHead();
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
            return extractHead();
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
            return ring.length - count;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean remove(Object o) {
        if (o == null) return false;
        lock.lock();
        try {
            int idx = head;
            for (int n = 0; n < count; n++) {
                if (o.equals(ring[idx])) {
                    deleteAt(idx);
                    return true;
                }
                if (++idx == ring.length) idx = 0;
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
            int idx = head;
            for (int n = 0; n < count; n++) {
                if (o.equals(ring[idx])) return true;
                if (++idx == ring.length) idx = 0;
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
            int idx = head;
            for (int i = 0; i < count; i++) {
                out[i] = ring[idx];
                if (++idx == ring.length) idx = 0;
            }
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
            int idx = head;
            for (int i = 0; i < count; i++) {
                out[i] = (T) ring[idx];
                if (++idx == ring.length) idx = 0;
            }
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
            int idx = head;
            for (int i = 0; i < count; i++) {
                ring[idx] = null;
                if (++idx == ring.length) idx = 0;
            }
            head = 0;
            tail = 0;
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
            int idx = head;
            for (int i = 0; i < count; i++) {
                if (ring[idx] == target) {
                    deleteAt(idx);
                    return true;
                }
                if (++idx == ring.length) idx = 0;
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
