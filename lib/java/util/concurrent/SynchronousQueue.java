package java.util.concurrent;

import java.io.Serializable;
import java.util.AbstractQueue;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.Objects;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.concurrent.locks.LockSupport;

/**
 * The model of java.util.concurrent.SynchronousQueue: zero-capacity handoff channel matching
 * waiting producers and consumers in FIFO (fair) or LIFO (nonfair) order.
 */
public class SynchronousQueue<E> extends AbstractQueue<E> implements BlockingQueue<E>, Serializable {
    private static final class Slot<T> {
        final boolean producer;
        final Thread waiter;
        T value;
        boolean matched;

        Slot(boolean producer, Thread waiter, T value) {
            this.producer = producer;
            this.waiter = waiter;
            this.value = value;
        }
    }

    private final boolean fair;
    private final Object guard = new Object();
    private final ArrayDeque<Slot<E>> waiting = new ArrayDeque<>();

    public SynchronousQueue() {
        this(false);
    }

    public SynchronousQueue(boolean fair) {
        this.fair = fair;
    }

    private Slot<E> pollOpposite(boolean producer) {
        if (waiting.isEmpty() || waiting.peekFirst().producer == producer) return null;
        return waiting.pollFirst();
    }

    private void enqueue(Slot<E> slot) {
        if (fair) waiting.addLast(slot);
        else waiting.addFirst(slot);
    }

    @Override
    public void put(E e) throws InterruptedException {
        Objects.requireNonNull(e);
        if (Thread.interrupted()) throw new InterruptedException();
        Slot<E> mine;
        synchronized (guard) {
            Slot<E> peer = pollOpposite(true);
            if (peer != null) {
                peer.value = e;
                peer.matched = true;
                LockSupport.unpark(peer.waiter);
                return;
            }
            mine = new Slot<>(true, Thread.currentThread(), e);
            enqueue(mine);
        }
        while (true) {
            LockSupport.park(this);
            synchronized (guard) {
                if (mine.matched) return;
                if (Thread.interrupted()) {
                    waiting.remove(mine);
                    throw new InterruptedException();
                }
            }
        }
    }

    @Override
    public boolean offer(E e, long timeout, TimeUnit unit) throws InterruptedException {
        Objects.requireNonNull(e);
        Objects.requireNonNull(unit);
        if (Thread.interrupted()) throw new InterruptedException();
        long deadline = System.nanoTime() + unit.toNanos(timeout);
        Slot<E> mine;
        synchronized (guard) {
            Slot<E> peer = pollOpposite(true);
            if (peer != null) {
                peer.value = e;
                peer.matched = true;
                LockSupport.unpark(peer.waiter);
                return true;
            }
            if (deadline - System.nanoTime() <= 0L) return false;
            mine = new Slot<>(true, Thread.currentThread(), e);
            enqueue(mine);
        }
        while (true) {
            long rem = deadline - System.nanoTime();
            if (rem > 0L) LockSupport.parkNanos(this, rem);
            synchronized (guard) {
                if (mine.matched) return true;
                if (Thread.interrupted()) {
                    waiting.remove(mine);
                    throw new InterruptedException();
                }
                if (deadline - System.nanoTime() <= 0L) {
                    waiting.remove(mine);
                    return false;
                }
            }
        }
    }

    @Override
    public boolean offer(E e) {
        Objects.requireNonNull(e);
        synchronized (guard) {
            Slot<E> peer = pollOpposite(true);
            if (peer == null) return false;
            peer.value = e;
            peer.matched = true;
            LockSupport.unpark(peer.waiter);
            return true;
        }
    }

    @Override
    public E take() throws InterruptedException {
        if (Thread.interrupted()) throw new InterruptedException();
        Slot<E> mine;
        synchronized (guard) {
            Slot<E> peer = pollOpposite(false);
            if (peer != null) {
                E val = peer.value;
                peer.matched = true;
                LockSupport.unpark(peer.waiter);
                return val;
            }
            mine = new Slot<>(false, Thread.currentThread(), null);
            enqueue(mine);
        }
        while (true) {
            LockSupport.park(this);
            synchronized (guard) {
                if (mine.matched) return mine.value;
                if (Thread.interrupted()) {
                    waiting.remove(mine);
                    throw new InterruptedException();
                }
            }
        }
    }

    @Override
    public E poll(long timeout, TimeUnit unit) throws InterruptedException {
        Objects.requireNonNull(unit);
        if (Thread.interrupted()) throw new InterruptedException();
        long deadline = System.nanoTime() + unit.toNanos(timeout);
        Slot<E> mine;
        synchronized (guard) {
            Slot<E> peer = pollOpposite(false);
            if (peer != null) {
                E val = peer.value;
                peer.matched = true;
                LockSupport.unpark(peer.waiter);
                return val;
            }
            if (deadline - System.nanoTime() <= 0L) return null;
            mine = new Slot<>(false, Thread.currentThread(), null);
            enqueue(mine);
        }
        while (true) {
            long rem = deadline - System.nanoTime();
            if (rem > 0L) LockSupport.parkNanos(this, rem);
            synchronized (guard) {
                if (mine.matched) return mine.value;
                if (Thread.interrupted()) {
                    waiting.remove(mine);
                    throw new InterruptedException();
                }
                if (deadline - System.nanoTime() <= 0L) {
                    waiting.remove(mine);
                    return null;
                }
            }
        }
    }

    @Override
    public E poll() {
        synchronized (guard) {
            Slot<E> peer = pollOpposite(false);
            if (peer == null) return null;
            E val = peer.value;
            peer.matched = true;
            LockSupport.unpark(peer.waiter);
            return val;
        }
    }

    @Override
    public boolean isEmpty() {
        return true;
    }

    @Override
    public int size() {
        return 0;
    }

    @Override
    public int remainingCapacity() {
        return 0;
    }

    @Override
    public void clear() {}

    @Override
    public boolean contains(Object o) {
        return false;
    }

    @Override
    public boolean remove(Object o) {
        return false;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        return c.isEmpty();
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        return false;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        return false;
    }

    @Override
    public E peek() {
        return null;
    }

    @Override
    public Iterator<E> iterator() {
        return Collections.emptyIterator();
    }

    @Override
    public Spliterator<E> spliterator() {
        return Spliterators.emptySpliterator();
    }

    @Override
    public Object[] toArray() {
        return new Object[0];
    }

    @Override
    public <T> T[] toArray(T[] a) {
        if (a.length > 0) a[0] = null;
        return a;
    }

    @Override
    public String toString() {
        return "[]";
    }

    @Override
    public int drainTo(Collection<? super E> c) {
        return drainTo(c, Integer.MAX_VALUE);
    }

    @Override
    public int drainTo(Collection<? super E> c, int maxElements) {
        Objects.requireNonNull(c);
        if (c == this) throw new IllegalArgumentException();
        int moved = 0;
        E e;
        while (moved < maxElements && (e = poll()) != null) {
            c.add(e);
            moved++;
        }
        return moved;
    }
}
