package java.util.concurrent;

import java.io.Serializable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;
import java.util.concurrent.locks.LockSupport;

/**
 * The model of java.util.concurrent.Semaphore: counting permit pool with fair or nonfair waiter
 * queueing backed by LockSupport.
 */
public class Semaphore implements Serializable {
    private static final class PermitWaiter {
        final Thread thread;
        final int needed;

        PermitWaiter(Thread thread, int needed) {
            this.thread = thread;
            this.needed = needed;
        }
    }

    private final Object guard = new Object();
    private final boolean fair;
    private int permits;
    private final ArrayDeque<PermitWaiter> waiters = new ArrayDeque<>();

    public Semaphore(int permits) {
        this(permits, false);
    }

    public Semaphore(int permits, boolean fair) {
        this.permits = permits;
        this.fair = fair;
    }

    private boolean canTake(int n, PermitWaiter mine) {
        if (permits < n) return false;
        if (!fair) return true;
        return waiters.isEmpty() || (mine != null && waiters.peekFirst() == mine);
    }

    private void wakeWaiters() {
        if (fair) {
            PermitWaiter first = waiters.peekFirst();
            if (first != null && permits >= first.needed) LockSupport.unpark(first.thread);
        } else {
            for (PermitWaiter w : waiters) {
                if (permits >= w.needed) LockSupport.unpark(w.thread);
            }
        }
    }

    public void acquire() throws InterruptedException {
        acquire(1);
    }

    public void acquireUninterruptibly() {
        acquireUninterruptibly(1);
    }

    public boolean tryAcquire() {
        return tryAcquire(1);
    }

    public boolean tryAcquire(long timeout, TimeUnit unit) throws InterruptedException {
        return tryAcquire(1, timeout, unit);
    }

    public void release() {
        release(1);
    }

    public void acquire(int permits) throws InterruptedException {
        if (permits < 0) throw new IllegalArgumentException();
        if (Thread.interrupted()) throw new InterruptedException();
        Thread me = Thread.currentThread();
        PermitWaiter ticket = null;
        while (true) {
            synchronized (guard) {
                if (canTake(permits, ticket)) {
                    if (ticket != null) waiters.remove(ticket);
                    this.permits -= permits;
                    wakeWaiters();
                    return;
                }
                if (ticket == null) {
                    ticket = new PermitWaiter(me, permits);
                    waiters.addLast(ticket);
                }
            }
            LockSupport.park(this);
            if (Thread.interrupted()) {
                synchronized (guard) {
                    if (ticket != null) {
                        waiters.remove(ticket);
                        wakeWaiters();
                    }
                }
                throw new InterruptedException();
            }
        }
    }

    public void acquireUninterruptibly(int permits) {
        if (permits < 0) throw new IllegalArgumentException();
        Thread me = Thread.currentThread();
        PermitWaiter ticket = null;
        boolean sawInt = false;
        while (true) {
            synchronized (guard) {
                if (canTake(permits, ticket)) {
                    if (ticket != null) waiters.remove(ticket);
                    this.permits -= permits;
                    wakeWaiters();
                    break;
                }
                if (ticket == null) {
                    ticket = new PermitWaiter(me, permits);
                    waiters.addLast(ticket);
                }
            }
            LockSupport.park(this);
            if (Thread.interrupted()) sawInt = true;
        }
        if (sawInt) me.interrupt();
    }

    public boolean tryAcquire(int permits) {
        if (permits < 0) throw new IllegalArgumentException();
        synchronized (guard) {
            if (this.permits >= permits) {
                this.permits -= permits;
                return true;
            }
            return false;
        }
    }

    public boolean tryAcquire(int permits, long timeout, TimeUnit unit) throws InterruptedException {
        if (permits < 0) throw new IllegalArgumentException();
        Objects.requireNonNull(unit);
        if (Thread.interrupted()) throw new InterruptedException();
        long deadline = System.nanoTime() + unit.toNanos(timeout);
        Thread me = Thread.currentThread();
        PermitWaiter ticket = null;
        while (true) {
            synchronized (guard) {
                if (canTake(permits, ticket)) {
                    if (ticket != null) waiters.remove(ticket);
                    this.permits -= permits;
                    wakeWaiters();
                    return true;
                }
                long rem = deadline - System.nanoTime();
                if (rem <= 0L) {
                    if (ticket != null) {
                        waiters.remove(ticket);
                        wakeWaiters();
                    }
                    return false;
                }
                if (ticket == null) {
                    ticket = new PermitWaiter(me, permits);
                    waiters.addLast(ticket);
                }
            }
            long rem = deadline - System.nanoTime();
            if (rem > 0L) LockSupport.parkNanos(this, rem);
            if (Thread.interrupted()) {
                synchronized (guard) {
                    if (ticket != null) {
                        waiters.remove(ticket);
                        wakeWaiters();
                    }
                }
                throw new InterruptedException();
            }
        }
    }

    public void release(int permits) {
        if (permits < 0) throw new IllegalArgumentException();
        synchronized (guard) {
            int next = this.permits + permits;
            if (next < this.permits) throw new Error("Maximum permit count exceeded");
            this.permits = next;
            wakeWaiters();
        }
    }

    public int availablePermits() {
        synchronized (guard) {
            return permits;
        }
    }

    public int drainPermits() {
        synchronized (guard) {
            int cur = permits;
            permits = 0;
            return cur;
        }
    }

    protected void reducePermits(int reduction) {
        if (reduction < 0) throw new IllegalArgumentException();
        synchronized (guard) {
            int next = permits - reduction;
            if (next > permits) throw new Error("Permit count underflow");
            permits = next;
        }
    }

    public boolean isFair() {
        return fair;
    }

    public final boolean hasQueuedThreads() {
        synchronized (guard) {
            return !waiters.isEmpty();
        }
    }

    public final int getQueueLength() {
        synchronized (guard) {
            return waiters.size();
        }
    }

    protected Collection<Thread> getQueuedThreads() {
        synchronized (guard) {
            ArrayList<Thread> list = new ArrayList<>(waiters.size());
            for (PermitWaiter w : waiters) list.add(w.thread);
            return list;
        }
    }

    @Override
    public String toString() {
        return super.toString().concat("[Permits = ").concat(Integer.toString(availablePermits())).concat("]");
    }
}
