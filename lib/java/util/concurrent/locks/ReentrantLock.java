package java.util.concurrent.locks;

import java.io.Serializable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * The model of java.util.concurrent.locks.ReentrantLock: fair or nonfair mutual exclusion backed by
 * an ArrayDeque of waiter tickets and LockSupport parking.
 */
public class ReentrantLock implements Lock, Serializable {
    private static final class WaitTicket {
        final Thread thread;

        WaitTicket(Thread thread) {
            this.thread = thread;
        }
    }

    private static final class SignalTicket {
        final Thread thread;
        boolean signalled;

        SignalTicket(Thread thread) {
            this.thread = thread;
        }
    }

    private final Object guard = new Object();
    private final boolean fair;
    private Thread holder;
    private int depth;
    private final ArrayDeque<WaitTicket> queue = new ArrayDeque<>();

    public ReentrantLock() {
        this(false);
    }

    public ReentrantLock(boolean fair) {
        this.fair = fair;
    }

    private boolean canClaim(Thread me, WaitTicket mine) {
        if (holder != null) return false;
        if (!fair) return true;
        return queue.isEmpty() || (mine != null && queue.peekFirst() == mine);
    }

    private void wakeFront() {
        WaitTicket front = queue.peekFirst();
        if (front != null) LockSupport.unpark(front.thread);
    }

    /** Re-acquires the lock with a saved hold count after returning from a Condition wait. */
    private void reclaimUninterruptibly(Thread me, int savedDepth) {
        boolean sawInterrupt = false;
        WaitTicket ticket = null;
        while (true) {
            synchronized (guard) {
                if (canClaim(me, ticket)) {
                    if (ticket != null) queue.remove(ticket);
                    holder = me;
                    depth = savedDepth;
                    break;
                }
                if (ticket == null) {
                    ticket = new WaitTicket(me);
                    queue.addLast(ticket);
                }
            }
            LockSupport.park(this);
            if (Thread.interrupted()) sawInterrupt = true;
        }
        if (sawInterrupt) me.interrupt();
    }

    @Override
    public void lock() {
        Thread me = Thread.currentThread();
        WaitTicket ticket = null;
        boolean sawInterrupt = false;
        while (true) {
            synchronized (guard) {
                if (holder == me) {
                    depth++;
                    if (depth < 0) throw new Error("Maximum lock count exceeded");
                    break;
                }
                if (canClaim(me, ticket)) {
                    if (ticket != null) queue.remove(ticket);
                    holder = me;
                    depth = 1;
                    break;
                }
                if (ticket == null) {
                    ticket = new WaitTicket(me);
                    queue.addLast(ticket);
                }
            }
            LockSupport.park(this);
            if (Thread.interrupted()) sawInterrupt = true;
        }
        if (sawInterrupt) me.interrupt();
    }

    @Override
    public void lockInterruptibly() throws InterruptedException {
        if (Thread.interrupted()) throw new InterruptedException();
        Thread me = Thread.currentThread();
        WaitTicket ticket = null;
        while (true) {
            synchronized (guard) {
                if (holder == me) {
                    depth++;
                    if (depth < 0) throw new Error("Maximum lock count exceeded");
                    return;
                }
                if (canClaim(me, ticket)) {
                    if (ticket != null) queue.remove(ticket);
                    holder = me;
                    depth = 1;
                    return;
                }
                if (ticket == null) {
                    ticket = new WaitTicket(me);
                    queue.addLast(ticket);
                }
            }
            LockSupport.park(this);
            if (Thread.interrupted()) {
                synchronized (guard) {
                    if (ticket != null) {
                        queue.remove(ticket);
                        wakeFront();
                    }
                }
                throw new InterruptedException();
            }
        }
    }

    @Override
    public boolean tryLock() {
        Thread me = Thread.currentThread();
        synchronized (guard) {
            if (holder == me) {
                depth++;
                if (depth < 0) throw new Error("Maximum lock count exceeded");
                return true;
            }
            if (holder == null) {
                holder = me;
                depth = 1;
                return true;
            }
            return false;
        }
    }

    @Override
    public boolean tryLock(long timeout, TimeUnit unit) throws InterruptedException {
        if (unit == null) throw new NullPointerException();
        if (Thread.interrupted()) throw new InterruptedException();
        long nanos = unit.toNanos(timeout);
        Thread me = Thread.currentThread();
        long deadline = System.nanoTime() + nanos;
        WaitTicket ticket = null;
        while (true) {
            synchronized (guard) {
                if (holder == me) {
                    depth++;
                    if (depth < 0) throw new Error("Maximum lock count exceeded");
                    return true;
                }
                if (canClaim(me, ticket)) {
                    if (ticket != null) queue.remove(ticket);
                    holder = me;
                    depth = 1;
                    return true;
                }
                long remaining = deadline - System.nanoTime();
                if (remaining <= 0L) {
                    if (ticket != null) {
                        queue.remove(ticket);
                        wakeFront();
                    }
                    return false;
                }
                if (ticket == null) {
                    ticket = new WaitTicket(me);
                    queue.addLast(ticket);
                }
            }
            long remaining = deadline - System.nanoTime();
            if (remaining > 0L) LockSupport.parkNanos(this, remaining);
            if (Thread.interrupted()) {
                synchronized (guard) {
                    if (ticket != null) {
                        queue.remove(ticket);
                        wakeFront();
                    }
                }
                throw new InterruptedException();
            }
        }
    }

    @Override
    public void unlock() {
        Thread me = Thread.currentThread();
        synchronized (guard) {
            if (holder != me) throw new IllegalMonitorStateException();
            depth--;
            if (depth == 0) {
                holder = null;
                wakeFront();
            }
        }
    }

    @Override
    public Condition newCondition() {
        return new ConditionGate();
    }

    public int getHoldCount() {
        Thread me = Thread.currentThread();
        synchronized (guard) {
            return holder == me ? depth : 0;
        }
    }

    public boolean isHeldByCurrentThread() {
        Thread me = Thread.currentThread();
        synchronized (guard) {
            return holder == me;
        }
    }

    public boolean isLocked() {
        synchronized (guard) {
            return holder != null;
        }
    }

    public final boolean isFair() {
        return fair;
    }

    protected Thread getOwner() {
        synchronized (guard) {
            return holder;
        }
    }

    public final boolean hasQueuedThreads() {
        synchronized (guard) {
            return !queue.isEmpty();
        }
    }

    public final boolean hasQueuedThread(Thread thread) {
        if (thread == null) throw new NullPointerException();
        synchronized (guard) {
            for (WaitTicket t : queue) {
                if (t.thread == thread) return true;
            }
            return false;
        }
    }

    public final int getQueueLength() {
        synchronized (guard) {
            return queue.size();
        }
    }

    protected Collection<Thread> getQueuedThreads() {
        synchronized (guard) {
            ArrayList<Thread> list = new ArrayList<>(queue.size());
            for (WaitTicket t : queue) list.add(t.thread);
            return list;
        }
    }

    private ConditionGate ownCondition(Condition condition) {
        if (condition == null) throw new NullPointerException();
        if (!(condition instanceof ConditionGate cg) || cg.owner() != this) {
            throw new IllegalArgumentException("not owner");
        }
        return cg;
    }

    public boolean hasWaiters(Condition condition) {
        ConditionGate cg = ownCondition(condition);
        synchronized (guard) {
            if (holder != Thread.currentThread()) throw new IllegalMonitorStateException();
            return !cg.waiters.isEmpty();
        }
    }

    public int getWaitQueueLength(Condition condition) {
        ConditionGate cg = ownCondition(condition);
        synchronized (guard) {
            if (holder != Thread.currentThread()) throw new IllegalMonitorStateException();
            return cg.waiters.size();
        }
    }

    protected Collection<Thread> getWaitingThreads(Condition condition) {
        ConditionGate cg = ownCondition(condition);
        synchronized (guard) {
            if (holder != Thread.currentThread()) throw new IllegalMonitorStateException();
            ArrayList<Thread> list = new ArrayList<>(cg.waiters.size());
            for (SignalTicket t : cg.waiters) list.add(t.thread);
            return list;
        }
    }

    @Override
    public String toString() {
        Thread o = getOwner();
        return super.toString().concat(o == null ? "[Unlocked]" : "[Locked by thread ".concat(o.getName()).concat("]"));
    }

    private final class ConditionGate implements Condition, Serializable {
        final ArrayDeque<SignalTicket> waiters = new ArrayDeque<>();

        ReentrantLock owner() {
            return ReentrantLock.this;
        }

        @Override
        public void await() throws InterruptedException {
            Thread me = Thread.currentThread();
            int savedDepth;
            SignalTicket ticket;
            synchronized (guard) {
                if (holder != me) throw new IllegalMonitorStateException();
                if (Thread.interrupted()) throw new InterruptedException();
                savedDepth = depth;
                holder = null;
                depth = 0;
                ticket = new SignalTicket(me);
                waiters.addLast(ticket);
                wakeFront();
            }
            boolean interruptedBeforeSignal = false;
            boolean interruptedAfterSignal = false;
            while (true) {
                synchronized (guard) {
                    if (ticket.signalled) {
                        if (me.isInterrupted()) interruptedAfterSignal = true;
                        break;
                    }
                    if (me.isInterrupted()) {
                        waiters.remove(ticket);
                        interruptedBeforeSignal = true;
                        break;
                    }
                }
                LockSupport.park(this);
            }
            reclaimUninterruptibly(me, savedDepth);
            if (interruptedBeforeSignal) {
                Thread.interrupted();
                throw new InterruptedException();
            }
            if (interruptedAfterSignal) me.interrupt();
        }

        @Override
        public void awaitUninterruptibly() {
            Thread me = Thread.currentThread();
            int savedDepth;
            SignalTicket ticket;
            synchronized (guard) {
                if (holder != me) throw new IllegalMonitorStateException();
                savedDepth = depth;
                holder = null;
                depth = 0;
                ticket = new SignalTicket(me);
                waiters.addLast(ticket);
                wakeFront();
            }
            boolean sawInterrupt = false;
            while (true) {
                synchronized (guard) {
                    if (ticket.signalled) break;
                }
                LockSupport.park(this);
                if (Thread.interrupted()) sawInterrupt = true;
            }
            reclaimUninterruptibly(me, savedDepth);
            if (sawInterrupt) me.interrupt();
        }

        @Override
        public long awaitNanos(long nanosTimeout) throws InterruptedException {
            Thread me = Thread.currentThread();
            int savedDepth;
            SignalTicket ticket;
            long deadline = System.nanoTime() + nanosTimeout;
            synchronized (guard) {
                if (holder != me) throw new IllegalMonitorStateException();
                if (Thread.interrupted()) throw new InterruptedException();
                savedDepth = depth;
                holder = null;
                depth = 0;
                ticket = new SignalTicket(me);
                waiters.addLast(ticket);
                wakeFront();
            }
            boolean interruptedBeforeSignal = false;
            boolean interruptedAfterSignal = false;
            while (true) {
                long remaining = deadline - System.nanoTime();
                synchronized (guard) {
                    if (ticket.signalled) {
                        if (me.isInterrupted()) interruptedAfterSignal = true;
                        break;
                    }
                    if (me.isInterrupted()) {
                        waiters.remove(ticket);
                        interruptedBeforeSignal = true;
                        break;
                    }
                    if (remaining <= 0L) {
                        waiters.remove(ticket);
                        break;
                    }
                }
                LockSupport.parkNanos(this, remaining);
            }
            reclaimUninterruptibly(me, savedDepth);
            if (interruptedBeforeSignal) {
                Thread.interrupted();
                throw new InterruptedException();
            }
            if (interruptedAfterSignal) me.interrupt();
            return deadline - System.nanoTime();
        }

        @Override
        public boolean await(long time, TimeUnit unit) throws InterruptedException {
            if (unit == null) throw new NullPointerException();
            Thread me = Thread.currentThread();
            int savedDepth;
            SignalTicket ticket;
            long deadline = System.nanoTime() + unit.toNanos(time);
            synchronized (guard) {
                if (holder != me) throw new IllegalMonitorStateException();
                if (Thread.interrupted()) throw new InterruptedException();
                savedDepth = depth;
                holder = null;
                depth = 0;
                ticket = new SignalTicket(me);
                waiters.addLast(ticket);
                wakeFront();
            }
            boolean interruptedBeforeSignal = false;
            boolean interruptedAfterSignal = false;
            boolean signalled = false;
            while (true) {
                long remaining = deadline - System.nanoTime();
                synchronized (guard) {
                    if (ticket.signalled) {
                        signalled = true;
                        if (me.isInterrupted()) interruptedAfterSignal = true;
                        break;
                    }
                    if (me.isInterrupted()) {
                        waiters.remove(ticket);
                        interruptedBeforeSignal = true;
                        break;
                    }
                    if (remaining <= 0L) {
                        waiters.remove(ticket);
                        break;
                    }
                }
                LockSupport.parkNanos(this, remaining);
            }
            reclaimUninterruptibly(me, savedDepth);
            if (interruptedBeforeSignal) {
                Thread.interrupted();
                throw new InterruptedException();
            }
            if (interruptedAfterSignal) me.interrupt();
            return signalled;
        }

        @Override
        public boolean awaitUntil(Date deadline) throws InterruptedException {
            if (deadline == null) throw new NullPointerException();
            long abstime = deadline.getTime();
            Thread me = Thread.currentThread();
            int savedDepth;
            SignalTicket ticket;
            synchronized (guard) {
                if (holder != me) throw new IllegalMonitorStateException();
                if (Thread.interrupted()) throw new InterruptedException();
                savedDepth = depth;
                holder = null;
                depth = 0;
                ticket = new SignalTicket(me);
                waiters.addLast(ticket);
                wakeFront();
            }
            boolean interruptedBeforeSignal = false;
            boolean interruptedAfterSignal = false;
            boolean signalled = false;
            while (true) {
                long millis = abstime - System.currentTimeMillis();
                synchronized (guard) {
                    if (ticket.signalled) {
                        signalled = true;
                        if (me.isInterrupted()) interruptedAfterSignal = true;
                        break;
                    }
                    if (me.isInterrupted()) {
                        waiters.remove(ticket);
                        interruptedBeforeSignal = true;
                        break;
                    }
                    if (millis <= 0L) {
                        waiters.remove(ticket);
                        break;
                    }
                }
                LockSupport.parkUntil(this, abstime);
            }
            reclaimUninterruptibly(me, savedDepth);
            if (interruptedBeforeSignal) {
                Thread.interrupted();
                throw new InterruptedException();
            }
            if (interruptedAfterSignal) me.interrupt();
            return signalled;
        }

        @Override
        public void signal() {
            synchronized (guard) {
                if (holder != Thread.currentThread()) throw new IllegalMonitorStateException();
                SignalTicket next = waiters.pollFirst();
                if (next != null) {
                    next.signalled = true;
                    LockSupport.unpark(next.thread);
                }
            }
        }

        @Override
        public void signalAll() {
            synchronized (guard) {
                if (holder != Thread.currentThread()) throw new IllegalMonitorStateException();
                SignalTicket next;
                while ((next = waiters.pollFirst()) != null) {
                    next.signalled = true;
                    LockSupport.unpark(next.thread);
                }
            }
        }
    }
}
