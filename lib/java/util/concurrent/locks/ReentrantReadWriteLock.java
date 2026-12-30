package java.util.concurrent.locks;

import java.io.Serializable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.concurrent.TimeUnit;

/**
 * The model of java.util.concurrent.locks.ReentrantReadWriteLock: shared readers and exclusive writer
 * with downgrade support, fair or nonfair scheduling, and write-lock Conditions.
 */
public class ReentrantReadWriteLock implements ReadWriteLock, Serializable {
    private static final class RwTicket {
        final Thread thread;
        final boolean exclusive;

        RwTicket(Thread thread, boolean exclusive) {
            this.thread = thread;
            this.exclusive = exclusive;
        }
    }

    private static final class CondTicket {
        final Thread thread;
        boolean signalled;

        CondTicket(Thread thread) {
            this.thread = thread;
        }
    }

    private final Object guard = new Object();
    private final boolean fair;
    private Thread writer;
    private int writeDepth;
    private int totalReads;
    private final HashMap<Long, Integer> threadReads = new HashMap<>();
    private final ArrayDeque<RwTicket> waiters = new ArrayDeque<>();

    private final ReadLock readerLock;
    private final WriteLock writerLock;

    public ReentrantReadWriteLock() {
        this(false);
    }

    public ReentrantReadWriteLock(boolean fair) {
        this.fair = fair;
        this.readerLock = new ReadLock(this);
        this.writerLock = new WriteLock(this);
    }

    @Override
    public ReadLock readLock() {
        return readerLock;
    }

    @Override
    public WriteLock writeLock() {
        return writerLock;
    }

    private int heldReads(Thread t) {
        Integer n = threadReads.get(t.threadId());
        return n == null ? 0 : n;
    }

    private void incReads(Thread t) {
        long id = t.threadId();
        Integer n = threadReads.get(id);
        threadReads.put(id, n == null ? 1 : n + 1);
        totalReads++;
    }

    private void decReads(Thread t) {
        long id = t.threadId();
        Integer n = threadReads.get(id);
        if (n == null || n <= 0) throw new IllegalMonitorStateException("attempt to unlock read lock, not locked by current thread");
        if (n == 1) threadReads.remove(id);
        else threadReads.put(id, n - 1);
        totalReads--;
    }

    private boolean canAcquireRead(Thread me, RwTicket mine, boolean barge) {
        if (writer != null && writer != me) return false;
        if (barge) return true;
        if (writer == me || heldReads(me) > 0) return true;
        if (fair) {
            return waiters.isEmpty() || (mine != null && waiters.peekFirst() == mine);
        }
        RwTicket first = waiters.peekFirst();
        return first == null || !first.exclusive || first == mine;
    }

    private boolean canAcquireWrite(Thread me, RwTicket mine, boolean barge) {
        if (writer == me) return true;
        if (writer != null || totalReads > 0) return false;
        if (barge || !fair) return true;
        return waiters.isEmpty() || (mine != null && waiters.peekFirst() == mine);
    }

    private void wakeEligible() {
        RwTicket first = waiters.peekFirst();
        if (first == null) return;
        if (first.exclusive) {
            if (writer == null && totalReads == 0) LockSupport.unpark(first.thread);
        } else if (writer == null) {
            for (RwTicket t : waiters) {
                if (t.exclusive) break;
                LockSupport.unpark(t.thread);
            }
        }
    }

    private void reclaimWriteUninterruptibly(Thread me, int savedDepth) {
        boolean sawInterrupt = false;
        RwTicket ticket = null;
        while (true) {
            synchronized (guard) {
                if (canAcquireWrite(me, ticket, false)) {
                    if (ticket != null) waiters.remove(ticket);
                    writer = me;
                    writeDepth = savedDepth;
                    break;
                }
                if (ticket == null) {
                    ticket = new RwTicket(me, true);
                    waiters.addLast(ticket);
                }
            }
            LockSupport.park(this);
            if (Thread.interrupted()) sawInterrupt = true;
        }
        if (sawInterrupt) me.interrupt();
    }

    public static class ReadLock implements Lock, Serializable {
        private final ReentrantReadWriteLock owner;

        protected ReadLock(ReentrantReadWriteLock lock) {
            if (lock == null) throw new NullPointerException();
            this.owner = lock;
        }

        @Override
        public void lock() {
            Thread me = Thread.currentThread();
            RwTicket ticket = null;
            boolean sawInterrupt = false;
            while (true) {
                synchronized (owner.guard) {
                    if (owner.canAcquireRead(me, ticket, false)) {
                        if (ticket != null) owner.waiters.remove(ticket);
                        owner.incReads(me);
                        owner.wakeEligible();
                        break;
                    }
                    if (ticket == null) {
                        ticket = new RwTicket(me, false);
                        owner.waiters.addLast(ticket);
                    }
                }
                LockSupport.park(owner);
                if (Thread.interrupted()) sawInterrupt = true;
            }
            if (sawInterrupt) me.interrupt();
        }

        @Override
        public void lockInterruptibly() throws InterruptedException {
            if (Thread.interrupted()) throw new InterruptedException();
            Thread me = Thread.currentThread();
            RwTicket ticket = null;
            while (true) {
                synchronized (owner.guard) {
                    if (owner.canAcquireRead(me, ticket, false)) {
                        if (ticket != null) owner.waiters.remove(ticket);
                        owner.incReads(me);
                        owner.wakeEligible();
                        return;
                    }
                    if (ticket == null) {
                        ticket = new RwTicket(me, false);
                        owner.waiters.addLast(ticket);
                    }
                }
                LockSupport.park(owner);
                if (Thread.interrupted()) {
                    synchronized (owner.guard) {
                        if (ticket != null) {
                            owner.waiters.remove(ticket);
                            owner.wakeEligible();
                        }
                    }
                    throw new InterruptedException();
                }
            }
        }

        @Override
        public boolean tryLock() {
            Thread me = Thread.currentThread();
            synchronized (owner.guard) {
                if (owner.canAcquireRead(me, null, true)) {
                    owner.incReads(me);
                    return true;
                }
                return false;
            }
        }

        @Override
        public boolean tryLock(long timeout, TimeUnit unit) throws InterruptedException {
            if (unit == null) throw new NullPointerException();
            if (Thread.interrupted()) throw new InterruptedException();
            long deadline = System.nanoTime() + unit.toNanos(timeout);
            Thread me = Thread.currentThread();
            RwTicket ticket = null;
            while (true) {
                synchronized (owner.guard) {
                    if (owner.canAcquireRead(me, ticket, false)) {
                        if (ticket != null) owner.waiters.remove(ticket);
                        owner.incReads(me);
                        owner.wakeEligible();
                        return true;
                    }
                    long remaining = deadline - System.nanoTime();
                    if (remaining <= 0L) {
                        if (ticket != null) {
                            owner.waiters.remove(ticket);
                            owner.wakeEligible();
                        }
                        return false;
                    }
                    if (ticket == null) {
                        ticket = new RwTicket(me, false);
                        owner.waiters.addLast(ticket);
                    }
                }
                long remaining = deadline - System.nanoTime();
                if (remaining > 0L) LockSupport.parkNanos(owner, remaining);
                if (Thread.interrupted()) {
                    synchronized (owner.guard) {
                        if (ticket != null) {
                            owner.waiters.remove(ticket);
                            owner.wakeEligible();
                        }
                    }
                    throw new InterruptedException();
                }
            }
        }

        @Override
        public void unlock() {
            Thread me = Thread.currentThread();
            synchronized (owner.guard) {
                owner.decReads(me);
                if (owner.totalReads == 0) owner.wakeEligible();
            }
        }

        @Override
        public Condition newCondition() {
            throw new UnsupportedOperationException();
        }

        @Override
        public String toString() {
            return super.toString().concat("[Read locks = ").concat(Integer.toString(owner.getReadLockCount())).concat("]");
        }
    }

    public static class WriteLock implements Lock, Serializable {
        private final ReentrantReadWriteLock owner;

        protected WriteLock(ReentrantReadWriteLock lock) {
            if (lock == null) throw new NullPointerException();
            this.owner = lock;
        }

        @Override
        public void lock() {
            Thread me = Thread.currentThread();
            RwTicket ticket = null;
            boolean sawInterrupt = false;
            while (true) {
                synchronized (owner.guard) {
                    if (owner.canAcquireWrite(me, ticket, false)) {
                        if (ticket != null) owner.waiters.remove(ticket);
                        owner.writer = me;
                        owner.writeDepth++;
                        break;
                    }
                    if (ticket == null) {
                        ticket = new RwTicket(me, true);
                        owner.waiters.addLast(ticket);
                    }
                }
                LockSupport.park(owner);
                if (Thread.interrupted()) sawInterrupt = true;
            }
            if (sawInterrupt) me.interrupt();
        }

        @Override
        public void lockInterruptibly() throws InterruptedException {
            if (Thread.interrupted()) throw new InterruptedException();
            Thread me = Thread.currentThread();
            RwTicket ticket = null;
            while (true) {
                synchronized (owner.guard) {
                    if (owner.canAcquireWrite(me, ticket, false)) {
                        if (ticket != null) owner.waiters.remove(ticket);
                        owner.writer = me;
                        owner.writeDepth++;
                        return;
                    }
                    if (ticket == null) {
                        ticket = new RwTicket(me, true);
                        owner.waiters.addLast(ticket);
                    }
                }
                LockSupport.park(owner);
                if (Thread.interrupted()) {
                    synchronized (owner.guard) {
                        if (ticket != null) {
                            owner.waiters.remove(ticket);
                            owner.wakeEligible();
                        }
                    }
                    throw new InterruptedException();
                }
            }
        }

        @Override
        public boolean tryLock() {
            Thread me = Thread.currentThread();
            synchronized (owner.guard) {
                if (owner.canAcquireWrite(me, null, true)) {
                    owner.writer = me;
                    owner.writeDepth++;
                    return true;
                }
                return false;
            }
        }

        @Override
        public boolean tryLock(long timeout, TimeUnit unit) throws InterruptedException {
            if (unit == null) throw new NullPointerException();
            if (Thread.interrupted()) throw new InterruptedException();
            long deadline = System.nanoTime() + unit.toNanos(timeout);
            Thread me = Thread.currentThread();
            RwTicket ticket = null;
            while (true) {
                synchronized (owner.guard) {
                    if (owner.canAcquireWrite(me, ticket, false)) {
                        if (ticket != null) owner.waiters.remove(ticket);
                        owner.writer = me;
                        owner.writeDepth++;
                        return true;
                    }
                    long remaining = deadline - System.nanoTime();
                    if (remaining <= 0L) {
                        if (ticket != null) {
                            owner.waiters.remove(ticket);
                            owner.wakeEligible();
                        }
                        return false;
                    }
                    if (ticket == null) {
                        ticket = new RwTicket(me, true);
                        owner.waiters.addLast(ticket);
                    }
                }
                long remaining = deadline - System.nanoTime();
                if (remaining > 0L) LockSupport.parkNanos(owner, remaining);
                if (Thread.interrupted()) {
                    synchronized (owner.guard) {
                        if (ticket != null) {
                            owner.waiters.remove(ticket);
                            owner.wakeEligible();
                        }
                    }
                    throw new InterruptedException();
                }
            }
        }

        @Override
        public void unlock() {
            Thread me = Thread.currentThread();
            synchronized (owner.guard) {
                if (owner.writer != me) throw new IllegalMonitorStateException();
                owner.writeDepth--;
                if (owner.writeDepth == 0) {
                    owner.writer = null;
                    owner.wakeEligible();
                }
            }
        }

        @Override
        public Condition newCondition() {
            return owner.new WriteCondition();
        }

        public boolean isHeldByCurrentThread() {
            return owner.isWriteLockedByCurrentThread();
        }

        public int getHoldCount() {
            return owner.getWriteHoldCount();
        }

        @Override
        public String toString() {
            Thread o = owner.getOwner();
            return super.toString().concat(o == null ? "[Unlocked]" : "[Locked by thread ".concat(o.getName()).concat("]"));
        }
    }

    public final boolean isFair() {
        return fair;
    }

    protected Thread getOwner() {
        synchronized (guard) {
            return writer;
        }
    }

    public int getReadLockCount() {
        synchronized (guard) {
            return totalReads;
        }
    }

    public boolean isWriteLocked() {
        synchronized (guard) {
            return writer != null;
        }
    }

    public boolean isWriteLockedByCurrentThread() {
        synchronized (guard) {
            return writer == Thread.currentThread();
        }
    }

    public int getWriteHoldCount() {
        synchronized (guard) {
            return writer == Thread.currentThread() ? writeDepth : 0;
        }
    }

    public int getReadHoldCount() {
        synchronized (guard) {
            return heldReads(Thread.currentThread());
        }
    }

    protected Collection<Thread> getQueuedWriterThreads() {
        synchronized (guard) {
            ArrayList<Thread> list = new ArrayList<>();
            for (RwTicket t : waiters) {
                if (t.exclusive) list.add(t.thread);
            }
            return list;
        }
    }

    protected Collection<Thread> getQueuedReaderThreads() {
        synchronized (guard) {
            ArrayList<Thread> list = new ArrayList<>();
            for (RwTicket t : waiters) {
                if (!t.exclusive) list.add(t.thread);
            }
            return list;
        }
    }

    public final boolean hasQueuedThreads() {
        synchronized (guard) {
            return !waiters.isEmpty();
        }
    }

    public final boolean hasQueuedThread(Thread thread) {
        if (thread == null) throw new NullPointerException();
        synchronized (guard) {
            for (RwTicket t : waiters) {
                if (t.thread == thread) return true;
            }
            return false;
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
            for (RwTicket t : waiters) list.add(t.thread);
            return list;
        }
    }

    private WriteCondition ownCondition(Condition condition) {
        if (condition == null) throw new NullPointerException();
        if (!(condition instanceof WriteCondition wc) || wc.owner() != this) {
            throw new IllegalArgumentException("not owner");
        }
        return wc;
    }

    public boolean hasWaiters(Condition condition) {
        WriteCondition wc = ownCondition(condition);
        synchronized (guard) {
            if (writer != Thread.currentThread()) throw new IllegalMonitorStateException();
            return !wc.condWaiters.isEmpty();
        }
    }

    public int getWaitQueueLength(Condition condition) {
        WriteCondition wc = ownCondition(condition);
        synchronized (guard) {
            if (writer != Thread.currentThread()) throw new IllegalMonitorStateException();
            return wc.condWaiters.size();
        }
    }

    protected Collection<Thread> getWaitingThreads(Condition condition) {
        WriteCondition wc = ownCondition(condition);
        synchronized (guard) {
            if (writer != Thread.currentThread()) throw new IllegalMonitorStateException();
            ArrayList<Thread> list = new ArrayList<>(wc.condWaiters.size());
            for (CondTicket t : wc.condWaiters) list.add(t.thread);
            return list;
        }
    }

    @Override
    public String toString() {
        int w, r;
        synchronized (guard) {
            w = writeDepth;
            r = totalReads;
        }
        return super.toString().concat("[Write locks = ").concat(Integer.toString(w))
                .concat(", Read locks = ").concat(Integer.toString(r)).concat("]");
    }

    private final class WriteCondition implements Condition, Serializable {
        final ArrayDeque<CondTicket> condWaiters = new ArrayDeque<>();

        ReentrantReadWriteLock owner() {
            return ReentrantReadWriteLock.this;
        }

        @Override
        public void await() throws InterruptedException {
            Thread me = Thread.currentThread();
            int savedDepth;
            CondTicket ticket;
            synchronized (guard) {
                if (writer != me) throw new IllegalMonitorStateException();
                if (Thread.interrupted()) throw new InterruptedException();
                savedDepth = writeDepth;
                writer = null;
                writeDepth = 0;
                ticket = new CondTicket(me);
                condWaiters.addLast(ticket);
                wakeEligible();
            }
            boolean intBefore = false;
            boolean intAfter = false;
            while (true) {
                synchronized (guard) {
                    if (ticket.signalled) {
                        if (me.isInterrupted()) intAfter = true;
                        break;
                    }
                    if (me.isInterrupted()) {
                        condWaiters.remove(ticket);
                        intBefore = true;
                        break;
                    }
                }
                LockSupport.park(this);
            }
            reclaimWriteUninterruptibly(me, savedDepth);
            if (intBefore) {
                Thread.interrupted();
                throw new InterruptedException();
            }
            if (intAfter) me.interrupt();
        }

        @Override
        public void awaitUninterruptibly() {
            Thread me = Thread.currentThread();
            int savedDepth;
            CondTicket ticket;
            synchronized (guard) {
                if (writer != me) throw new IllegalMonitorStateException();
                savedDepth = writeDepth;
                writer = null;
                writeDepth = 0;
                ticket = new CondTicket(me);
                condWaiters.addLast(ticket);
                wakeEligible();
            }
            boolean sawInt = false;
            while (true) {
                synchronized (guard) {
                    if (ticket.signalled) break;
                }
                LockSupport.park(this);
                if (Thread.interrupted()) sawInt = true;
            }
            reclaimWriteUninterruptibly(me, savedDepth);
            if (sawInt) me.interrupt();
        }

        @Override
        public long awaitNanos(long nanosTimeout) throws InterruptedException {
            Thread me = Thread.currentThread();
            int savedDepth;
            CondTicket ticket;
            long deadline = System.nanoTime() + nanosTimeout;
            synchronized (guard) {
                if (writer != me) throw new IllegalMonitorStateException();
                if (Thread.interrupted()) throw new InterruptedException();
                savedDepth = writeDepth;
                writer = null;
                writeDepth = 0;
                ticket = new CondTicket(me);
                condWaiters.addLast(ticket);
                wakeEligible();
            }
            boolean intBefore = false;
            boolean intAfter = false;
            while (true) {
                long remaining = deadline - System.nanoTime();
                synchronized (guard) {
                    if (ticket.signalled) {
                        if (me.isInterrupted()) intAfter = true;
                        break;
                    }
                    if (me.isInterrupted()) {
                        condWaiters.remove(ticket);
                        intBefore = true;
                        break;
                    }
                    if (remaining <= 0L) {
                        condWaiters.remove(ticket);
                        break;
                    }
                }
                LockSupport.parkNanos(this, remaining);
            }
            reclaimWriteUninterruptibly(me, savedDepth);
            if (intBefore) {
                Thread.interrupted();
                throw new InterruptedException();
            }
            if (intAfter) me.interrupt();
            return deadline - System.nanoTime();
        }

        @Override
        public boolean await(long time, TimeUnit unit) throws InterruptedException {
            if (unit == null) throw new NullPointerException();
            Thread me = Thread.currentThread();
            int savedDepth;
            CondTicket ticket;
            long deadline = System.nanoTime() + unit.toNanos(time);
            synchronized (guard) {
                if (writer != me) throw new IllegalMonitorStateException();
                if (Thread.interrupted()) throw new InterruptedException();
                savedDepth = writeDepth;
                writer = null;
                writeDepth = 0;
                ticket = new CondTicket(me);
                condWaiters.addLast(ticket);
                wakeEligible();
            }
            boolean intBefore = false;
            boolean intAfter = false;
            boolean signalled = false;
            while (true) {
                long remaining = deadline - System.nanoTime();
                synchronized (guard) {
                    if (ticket.signalled) {
                        signalled = true;
                        if (me.isInterrupted()) intAfter = true;
                        break;
                    }
                    if (me.isInterrupted()) {
                        condWaiters.remove(ticket);
                        intBefore = true;
                        break;
                    }
                    if (remaining <= 0L) {
                        condWaiters.remove(ticket);
                        break;
                    }
                }
                LockSupport.parkNanos(this, remaining);
            }
            reclaimWriteUninterruptibly(me, savedDepth);
            if (intBefore) {
                Thread.interrupted();
                throw new InterruptedException();
            }
            if (intAfter) me.interrupt();
            return signalled;
        }

        @Override
        public boolean awaitUntil(Date deadline) throws InterruptedException {
            if (deadline == null) throw new NullPointerException();
            long abstime = deadline.getTime();
            Thread me = Thread.currentThread();
            int savedDepth;
            CondTicket ticket;
            synchronized (guard) {
                if (writer != me) throw new IllegalMonitorStateException();
                if (Thread.interrupted()) throw new InterruptedException();
                savedDepth = writeDepth;
                writer = null;
                writeDepth = 0;
                ticket = new CondTicket(me);
                condWaiters.addLast(ticket);
                wakeEligible();
            }
            boolean intBefore = false;
            boolean intAfter = false;
            boolean signalled = false;
            while (true) {
                long millis = abstime - System.currentTimeMillis();
                synchronized (guard) {
                    if (ticket.signalled) {
                        signalled = true;
                        if (me.isInterrupted()) intAfter = true;
                        break;
                    }
                    if (me.isInterrupted()) {
                        condWaiters.remove(ticket);
                        intBefore = true;
                        break;
                    }
                    if (millis <= 0L) {
                        condWaiters.remove(ticket);
                        break;
                    }
                }
                LockSupport.parkUntil(this, abstime);
            }
            reclaimWriteUninterruptibly(me, savedDepth);
            if (intBefore) {
                Thread.interrupted();
                throw new InterruptedException();
            }
            if (intAfter) me.interrupt();
            return signalled;
        }

        @Override
        public void signal() {
            synchronized (guard) {
                if (writer != Thread.currentThread()) throw new IllegalMonitorStateException();
                CondTicket next = condWaiters.pollFirst();
                if (next != null) {
                    next.signalled = true;
                    LockSupport.unpark(next.thread);
                }
            }
        }

        @Override
        public void signalAll() {
            synchronized (guard) {
                if (writer != Thread.currentThread()) throw new IllegalMonitorStateException();
                CondTicket next;
                while ((next = condWaiters.pollFirst()) != null) {
                    next.signalled = true;
                    LockSupport.unpark(next.thread);
                }
            }
        }
    }
}
