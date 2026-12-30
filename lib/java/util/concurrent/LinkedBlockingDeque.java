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
 * The model of java.util.concurrent.LinkedBlockingDeque: optionally bounded double-ended blocking
 * queue backed by a growable circular array.
 */
public class LinkedBlockingDeque<E> extends AbstractQueue<E> implements BlockingDeque<E>, Serializable {
    private final int capacity;
    private Object[] ring;
    private int head;
    private int count;
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition notEmpty = lock.newCondition();
    private final Condition notFull = lock.newCondition();

    public LinkedBlockingDeque() {
        this(Integer.MAX_VALUE);
    }

    public LinkedBlockingDeque(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException();
        this.capacity = capacity;
        this.ring = new Object[Math.min(16, capacity)];
    }

    public LinkedBlockingDeque(Collection<? extends E> c) {
        this(Integer.MAX_VALUE);
        Objects.requireNonNull(c);
        lock.lock();
        try {
            for (E e : c) {
                Objects.requireNonNull(e);
                if (count == capacity) throw new IllegalStateException("Deque full");
                linkBack(e);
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

    private void linkFront(E e) {
        ensureRoom();
        head = head == 0 ? ring.length - 1 : head - 1;
        ring[head] = e;
        count++;
        notEmpty.signal();
    }

    private void linkBack(E e) {
        ensureRoom();
        ring[indexAt(count)] = e;
        count++;
        notEmpty.signal();
    }

    @SuppressWarnings("unchecked")
    private E unlinkFront() {
        E e = (E) ring[head];
        ring[head] = null;
        if (++head == ring.length) head = 0;
        count--;
        notFull.signal();
        return e;
    }

    @SuppressWarnings("unchecked")
    private E unlinkBack() {
        int last = indexAt(count - 1);
        E e = (E) ring[last];
        ring[last] = null;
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
    public void addFirst(E e) {
        if (!offerFirst(e)) throw new IllegalStateException("Deque full");
    }

    @Override
    public void addLast(E e) {
        if (!offerLast(e)) throw new IllegalStateException("Deque full");
    }

    @Override
    public boolean offerFirst(E e) {
        Objects.requireNonNull(e);
        lock.lock();
        try {
            if (count == capacity) return false;
            linkFront(e);
            return true;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean offerLast(E e) {
        Objects.requireNonNull(e);
        lock.lock();
        try {
            if (count == capacity) return false;
            linkBack(e);
            return true;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void putFirst(E e) throws InterruptedException {
        Objects.requireNonNull(e);
        lock.lockInterruptibly();
        try {
            while (count == capacity) notFull.await();
            linkFront(e);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void putLast(E e) throws InterruptedException {
        Objects.requireNonNull(e);
        lock.lockInterruptibly();
        try {
            while (count == capacity) notFull.await();
            linkBack(e);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean offerFirst(E e, long timeout, TimeUnit unit) throws InterruptedException {
        Objects.requireNonNull(e);
        Objects.requireNonNull(unit);
        long nanos = unit.toNanos(timeout);
        lock.lockInterruptibly();
        try {
            while (count == capacity) {
                if (nanos <= 0L) return false;
                nanos = notFull.awaitNanos(nanos);
            }
            linkFront(e);
            return true;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean offerLast(E e, long timeout, TimeUnit unit) throws InterruptedException {
        Objects.requireNonNull(e);
        Objects.requireNonNull(unit);
        long nanos = unit.toNanos(timeout);
        lock.lockInterruptibly();
        try {
            while (count == capacity) {
                if (nanos <= 0L) return false;
                nanos = notFull.awaitNanos(nanos);
            }
            linkBack(e);
            return true;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public E removeFirst() {
        E x = pollFirst();
        if (x == null) throw new NoSuchElementException();
        return x;
    }

    @Override
    public E removeLast() {
        E x = pollLast();
        if (x == null) throw new NoSuchElementException();
        return x;
    }

    @Override
    public E pollFirst() {
        lock.lock();
        try {
            return count == 0 ? null : unlinkFront();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public E pollLast() {
        lock.lock();
        try {
            return count == 0 ? null : unlinkBack();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public E takeFirst() throws InterruptedException {
        lock.lockInterruptibly();
        try {
            while (count == 0) notEmpty.await();
            return unlinkFront();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public E takeLast() throws InterruptedException {
        lock.lockInterruptibly();
        try {
            while (count == 0) notEmpty.await();
            return unlinkBack();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public E pollFirst(long timeout, TimeUnit unit) throws InterruptedException {
        Objects.requireNonNull(unit);
        long nanos = unit.toNanos(timeout);
        lock.lockInterruptibly();
        try {
            while (count == 0) {
                if (nanos <= 0L) return null;
                nanos = notEmpty.awaitNanos(nanos);
            }
            return unlinkFront();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public E pollLast(long timeout, TimeUnit unit) throws InterruptedException {
        Objects.requireNonNull(unit);
        long nanos = unit.toNanos(timeout);
        lock.lockInterruptibly();
        try {
            while (count == 0) {
                if (nanos <= 0L) return null;
                nanos = notEmpty.awaitNanos(nanos);
            }
            return unlinkBack();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public E getFirst() {
        E x = peekFirst();
        if (x == null) throw new NoSuchElementException();
        return x;
    }

    @Override
    public E getLast() {
        E x = peekLast();
        if (x == null) throw new NoSuchElementException();
        return x;
    }

    @Override
    @SuppressWarnings("unchecked")
    public E peekFirst() {
        lock.lock();
        try {
            return count == 0 ? null : (E) ring[head];
        } finally {
            lock.unlock();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public E peekLast() {
        lock.lock();
        try {
            return count == 0 ? null : (E) ring[indexAt(count - 1)];
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean removeFirstOccurrence(Object o) {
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
    public boolean removeLastOccurrence(Object o) {
        if (o == null) return false;
        lock.lock();
        try {
            for (int i = count - 1; i >= 0; i--) {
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
    public boolean add(E e) {
        addLast(e);
        return true;
    }

    @Override
    public boolean offer(E e) {
        return offerLast(e);
    }

    @Override
    public void put(E e) throws InterruptedException {
        putLast(e);
    }

    @Override
    public boolean offer(E e, long timeout, TimeUnit unit) throws InterruptedException {
        return offerLast(e, timeout, unit);
    }

    @Override
    public E remove() {
        return removeFirst();
    }

    @Override
    public E poll() {
        return pollFirst();
    }

    @Override
    public E take() throws InterruptedException {
        return takeFirst();
    }

    @Override
    public E poll(long timeout, TimeUnit unit) throws InterruptedException {
        return pollFirst(timeout, unit);
    }

    @Override
    public E element() {
        return getFirst();
    }

    @Override
    public E peek() {
        return peekFirst();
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
    public void push(E e) {
        addFirst(e);
    }

    @Override
    public E pop() {
        return removeFirst();
    }

    @Override
    public boolean remove(Object o) {
        return removeFirstOccurrence(o);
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
    public Iterator<E> iterator() {
        return new SnapshotIter(toArray(), true);
    }

    @Override
    public Iterator<E> descendingIterator() {
        Object[] snap = toArray();
        for (int i = 0, j = snap.length - 1; i < j; i++, j--) {
            Object tmp = snap[i];
            snap[i] = snap[j];
            snap[j] = tmp;
        }
        return new SnapshotIter(snap, false);
    }

    @Override
    public Spliterator<E> spliterator() {
        return Spliterators.spliterator(toArray(), Spliterator.ORDERED | Spliterator.NONNULL | Spliterator.CONCURRENT);
    }

    private boolean removeExact(Object target, boolean forward) {
        lock.lock();
        try {
            if (forward) {
                for (int i = 0; i < count; i++) {
                    if (ring[indexAt(i)] == target) {
                        removeOffset(i);
                        return true;
                    }
                }
            } else {
                for (int i = count - 1; i >= 0; i--) {
                    if (ring[indexAt(i)] == target) {
                        removeOffset(i);
                        return true;
                    }
                }
            }
            return false;
        } finally {
            lock.unlock();
        }
    }

    private final class SnapshotIter implements Iterator<E> {
        private final Object[] items;
        private final boolean forward;
        private int cursor;
        private Object last;

        SnapshotIter(Object[] items, boolean forward) {
            this.items = items;
            this.forward = forward;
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
            removeExact(target, forward);
        }
    }
}
