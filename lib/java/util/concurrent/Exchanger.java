package java.util.concurrent;

import java.util.Objects;
import java.util.concurrent.locks.LockSupport;

/**
 * The model of java.util.concurrent.Exchanger: pairs arriving threads to swap objects (including
 * nulls) at a single rendezvous point.
 */
public class Exchanger<V> {
    private static final class Handoff<T> {
        final Thread waiter;
        final T offered;
        T received;
        boolean completed;

        Handoff(Thread waiter, T offered) {
            this.waiter = waiter;
            this.offered = offered;
        }
    }

    private final Object guard = new Object();
    private Handoff<V> waiting;

    public Exchanger() {}

    public V exchange(V x) throws InterruptedException {
        if (Thread.interrupted()) throw new InterruptedException();
        Handoff<V> mine;
        synchronized (guard) {
            if (waiting != null) {
                Handoff<V> peer = waiting;
                waiting = null;
                peer.received = x;
                peer.completed = true;
                LockSupport.unpark(peer.waiter);
                return peer.offered;
            }
            mine = new Handoff<>(Thread.currentThread(), x);
            waiting = mine;
        }
        while (true) {
            LockSupport.park(this);
            synchronized (guard) {
                if (mine.completed) return mine.received;
                if (Thread.interrupted()) {
                    if (waiting == mine) waiting = null;
                    throw new InterruptedException();
                }
            }
        }
    }

    public V exchange(V x, long timeout, TimeUnit unit) throws InterruptedException, TimeoutException {
        Objects.requireNonNull(unit);
        if (Thread.interrupted()) throw new InterruptedException();
        long deadline = System.nanoTime() + unit.toNanos(timeout);
        Handoff<V> mine;
        synchronized (guard) {
            if (waiting != null) {
                Handoff<V> peer = waiting;
                waiting = null;
                peer.received = x;
                peer.completed = true;
                LockSupport.unpark(peer.waiter);
                return peer.offered;
            }
            if (deadline - System.nanoTime() <= 0L) throw new TimeoutException();
            mine = new Handoff<>(Thread.currentThread(), x);
            waiting = mine;
        }
        while (true) {
            long rem = deadline - System.nanoTime();
            if (rem > 0L) LockSupport.parkNanos(this, rem);
            synchronized (guard) {
                if (mine.completed) return mine.received;
                if (Thread.interrupted()) {
                    if (waiting == mine) waiting = null;
                    throw new InterruptedException();
                }
                if (deadline - System.nanoTime() <= 0L) {
                    if (waiting == mine) waiting = null;
                    throw new TimeoutException();
                }
            }
        }
    }
}
