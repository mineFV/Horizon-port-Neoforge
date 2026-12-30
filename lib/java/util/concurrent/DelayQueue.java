package java.util.concurrent;

import java.util.AbstractQueue;
import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * The model of java.util.concurrent.DelayQueue: unbounded priority queue of Delayed elements that
 * only releases elements whose delay has expired.
 */
public class DelayQueue<E extends Delayed> extends AbstractQueue<E> implements BlockingQueue<E> {
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition ready = lock.newCondition();
    private final PriorityQueue<E> heap = new PriorityQueue<>();

    public DelayQueue() {}

    public DelayQueue(Collection<? extends E> c) {
        addAll(c);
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
            heap.offer(e);
            if (heap.peek() == e) ready.signalAll();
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
            E first = heap.peek();
            return (first == null || first.getDelay(TimeUnit.NANOSECONDS) > 0L) ? null : heap.poll();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public E take() throws InterruptedException {
        lock.lockInterruptibly();
        try {
            while (true) {
                E first = heap.peek();
                if (first == null) {
                    ready.await();
                } else {
                    long delay = first.getDelay(TimeUnit.NANOSECONDS);
                    if (delay <= 0L) {
                        E result = heap.poll();
                        if (!heap.isEmpty()) ready.signal();
                        return result;
                    }
                    ready.awaitNanos(delay);
                }
            }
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
            while (true) {
                E first = heap.peek();
                if (first == null) {
                    if (nanos <= 0L) return null;
                    nanos = ready.awaitNanos(nanos);
                } else {
                    long delay = first.getDelay(TimeUnit.NANOSECONDS);
                    if (delay <= 0L) {
                        E result = heap.poll();
                        if (!heap.isEmpty()) ready.signal();
                        return result;
                    }
                    if (nanos <= 0L) return null;
                    long waited = Math.min(nanos, delay);
                    long rem = ready.awaitNanos(waited);
                    nanos -= (waited - rem);
                }
            }
        } finally {
            lock.unlock();
        }
    }

    @Override
    public E peek() {
        lock.lock();
        try {
            return heap.peek();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public int size() {
        lock.lock();
        try {
            return heap.size();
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
            int moved = 0;
            while (moved < maxElements) {
                E first = heap.peek();
                if (first == null || first.getDelay(TimeUnit.NANOSECONDS) > 0L) break;
                c.add(heap.poll());
                moved++;
            }
            return moved;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void clear() {
        lock.lock();
        try {
            heap.clear();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public int remainingCapacity() {
        return Integer.MAX_VALUE;
    }

    @Override
    public Object[] toArray() {
        lock.lock();
        try {
            return heap.toArray();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public <T> T[] toArray(T[] a) {
        lock.lock();
        try {
            return heap.toArray(a);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean remove(Object o) {
        lock.lock();
        try {
            return heap.remove(o);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public Iterator<E> iterator() {
        return new DelayIter(toArray());
    }

    private void removeExact(Object target) {
        lock.lock();
        try {
            Iterator<E> it = heap.iterator();
            while (it.hasNext()) {
                if (it.next() == target) {
                    it.remove();
                    return;
                }
            }
        } finally {
            lock.unlock();
        }
    }

    private final class DelayIter implements Iterator<E> {
        private final Object[] items;
        private int cursor;
        private Object last;

        DelayIter(Object[] items) {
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
