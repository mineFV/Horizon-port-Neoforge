package java.util.concurrent.locks;

import java.io.Serializable;
import java.util.ArrayDeque;
import java.util.concurrent.TimeUnit;

/**
 * The model of java.util.concurrent.locks.StampedLock: non-reentrant read/write/optimistic lock
 * encoding reader count, write bit, and a monotonic version epoch in a 64-bit stamp word.
 */
public class StampedLock implements Serializable {
    private static final long READ_MASK = 0xFFFFFL;
    private static final long WRITE_FLAG = 0x100000L;
    private static final long MODE_MASK = READ_MASK | WRITE_FLAG;
    private static final long VERSION_STEP = 0x200000L;
    private static final long INITIAL_EPOCH = VERSION_STEP;

    private static final class WaitSlot {
        final Thread thread;
        final boolean exclusive;

        WaitSlot(Thread thread, boolean exclusive) {
            this.thread = thread;
            this.exclusive = exclusive;
        }
    }

    private final Object guard = new Object();
    private volatile long word = INITIAL_EPOCH;
    private final ArrayDeque<WaitSlot> waiters = new ArrayDeque<>();

    private ReadLockView readView;
    private WriteLockView writeView;
    private ReadWriteLockView rwView;

    public StampedLock() {}

    private long advanceEpoch(long current) {
        long next = (current & ~MODE_MASK) + VERSION_STEP;
        return next == 0L ? INITIAL_EPOCH : next;
    }

    private void wakeWaiting() {
        WaitSlot first = waiters.peekFirst();
        if (first == null) return;
        if (first.exclusive) {
            if ((word & MODE_MASK) == 0L) LockSupport.unpark(first.thread);
        } else if ((word & WRITE_FLAG) == 0L) {
            for (WaitSlot s : waiters) {
                if (s.exclusive) break;
                LockSupport.unpark(s.thread);
            }
        }
    }

    public long writeLock() {
        Thread me = Thread.currentThread();
        WaitSlot slot = null;
        boolean sawInt = false;
        long stamp;
        while (true) {
            synchronized (guard) {
                if ((word & MODE_MASK) == 0L) {
                    if (slot != null) waiters.remove(slot);
                    word |= WRITE_FLAG;
                    stamp = word;
                    break;
                }
                if (slot == null) {
                    slot = new WaitSlot(me, true);
                    waiters.addLast(slot);
                }
            }
            LockSupport.park(this);
            if (Thread.interrupted()) sawInt = true;
        }
        if (sawInt) me.interrupt();
        return stamp;
    }

    public long tryWriteLock() {
        synchronized (guard) {
            if ((word & MODE_MASK) == 0L) {
                word |= WRITE_FLAG;
                return word;
            }
            return 0L;
        }
    }

    public long tryWriteLock(long time, TimeUnit unit) throws InterruptedException {
        if (unit == null) throw new NullPointerException();
        if (Thread.interrupted()) throw new InterruptedException();
        long deadline = System.nanoTime() + unit.toNanos(time);
        Thread me = Thread.currentThread();
        WaitSlot slot = null;
        while (true) {
            synchronized (guard) {
                if ((word & MODE_MASK) == 0L) {
                    if (slot != null) waiters.remove(slot);
                    word |= WRITE_FLAG;
                    return word;
                }
                long rem = deadline - System.nanoTime();
                if (rem <= 0L) {
                    if (slot != null) {
                        waiters.remove(slot);
                        wakeWaiting();
                    }
                    return 0L;
                }
                if (slot == null) {
                    slot = new WaitSlot(me, true);
                    waiters.addLast(slot);
                }
            }
            long rem = deadline - System.nanoTime();
            if (rem > 0L) LockSupport.parkNanos(this, rem);
            if (Thread.interrupted()) {
                synchronized (guard) {
                    if (slot != null) {
                        waiters.remove(slot);
                        wakeWaiting();
                    }
                }
                throw new InterruptedException();
            }
        }
    }

    public long writeLockInterruptibly() throws InterruptedException {
        if (Thread.interrupted()) throw new InterruptedException();
        Thread me = Thread.currentThread();
        WaitSlot slot = null;
        while (true) {
            synchronized (guard) {
                if ((word & MODE_MASK) == 0L) {
                    if (slot != null) waiters.remove(slot);
                    word |= WRITE_FLAG;
                    return word;
                }
                if (slot == null) {
                    slot = new WaitSlot(me, true);
                    waiters.addLast(slot);
                }
            }
            LockSupport.park(this);
            if (Thread.interrupted()) {
                synchronized (guard) {
                    if (slot != null) {
                        waiters.remove(slot);
                        wakeWaiting();
                    }
                }
                throw new InterruptedException();
            }
        }
    }

    public long readLock() {
        Thread me = Thread.currentThread();
        WaitSlot slot = null;
        boolean sawInt = false;
        long stamp;
        while (true) {
            synchronized (guard) {
                if ((word & WRITE_FLAG) == 0L && (word & READ_MASK) < READ_MASK) {
                    if (slot != null) waiters.remove(slot);
                    word++;
                    stamp = word;
                    wakeWaiting();
                    break;
                }
                if (slot == null) {
                    slot = new WaitSlot(me, false);
                    waiters.addLast(slot);
                }
            }
            LockSupport.park(this);
            if (Thread.interrupted()) sawInt = true;
        }
        if (sawInt) me.interrupt();
        return stamp;
    }

    public long tryReadLock() {
        synchronized (guard) {
            if ((word & WRITE_FLAG) == 0L && (word & READ_MASK) < READ_MASK) {
                word++;
                return word;
            }
            return 0L;
        }
    }

    public long tryReadLock(long time, TimeUnit unit) throws InterruptedException {
        if (unit == null) throw new NullPointerException();
        if (Thread.interrupted()) throw new InterruptedException();
        long deadline = System.nanoTime() + unit.toNanos(time);
        Thread me = Thread.currentThread();
        WaitSlot slot = null;
        while (true) {
            synchronized (guard) {
                if ((word & WRITE_FLAG) == 0L && (word & READ_MASK) < READ_MASK) {
                    if (slot != null) waiters.remove(slot);
                    word++;
                    wakeWaiting();
                    return word;
                }
                long rem = deadline - System.nanoTime();
                if (rem <= 0L) {
                    if (slot != null) {
                        waiters.remove(slot);
                        wakeWaiting();
                    }
                    return 0L;
                }
                if (slot == null) {
                    slot = new WaitSlot(me, false);
                    waiters.addLast(slot);
                }
            }
            long rem = deadline - System.nanoTime();
            if (rem > 0L) LockSupport.parkNanos(this, rem);
            if (Thread.interrupted()) {
                synchronized (guard) {
                    if (slot != null) {
                        waiters.remove(slot);
                        wakeWaiting();
                    }
                }
                throw new InterruptedException();
            }
        }
    }

    public long readLockInterruptibly() throws InterruptedException {
        if (Thread.interrupted()) throw new InterruptedException();
        Thread me = Thread.currentThread();
        WaitSlot slot = null;
        while (true) {
            synchronized (guard) {
                if ((word & WRITE_FLAG) == 0L && (word & READ_MASK) < READ_MASK) {
                    if (slot != null) waiters.remove(slot);
                    word++;
                    wakeWaiting();
                    return word;
                }
                if (slot == null) {
                    slot = new WaitSlot(me, false);
                    waiters.addLast(slot);
                }
            }
            LockSupport.park(this);
            if (Thread.interrupted()) {
                synchronized (guard) {
                    if (slot != null) {
                        waiters.remove(slot);
                        wakeWaiting();
                    }
                }
                throw new InterruptedException();
            }
        }
    }

    public long tryOptimisticRead() {
        long w = word;
        return (w & WRITE_FLAG) == 0L ? (w & ~READ_MASK) : 0L;
    }

    public boolean validate(long stamp) {
        return (stamp & ~READ_MASK) != 0L && (stamp & MODE_MASK) == 0L && (word & ~READ_MASK) == (stamp & ~READ_MASK);
    }

    public void unlockWrite(long stamp) {
        synchronized (guard) {
            if (word != stamp || (stamp & WRITE_FLAG) == 0L) throw new IllegalMonitorStateException();
            word = advanceEpoch(word);
            wakeWaiting();
        }
    }

    public void unlockRead(long stamp) {
        synchronized (guard) {
            if ((stamp & WRITE_FLAG) != 0L || (stamp & READ_MASK) == 0L
                    || (word & ~READ_MASK) != (stamp & ~READ_MASK)
                    || (word & READ_MASK) == 0L) {
                throw new IllegalMonitorStateException();
            }
            word--;
            if ((word & READ_MASK) == 0L) wakeWaiting();
        }
    }

    public void unlock(long stamp) {
        if ((stamp & WRITE_FLAG) != 0L) unlockWrite(stamp);
        else unlockRead(stamp);
    }

    public long tryConvertToWriteLock(long stamp) {
        if (stamp == 0L) return 0L;
        synchronized (guard) {
            if ((stamp & WRITE_FLAG) != 0L) {
                return word == stamp ? stamp : 0L;
            }
            if ((word & ~READ_MASK) != (stamp & ~READ_MASK)) return 0L;
            long readers = word & READ_MASK;
            if ((stamp & READ_MASK) == 0L) {
                if (readers == 0L) {
                    word |= WRITE_FLAG;
                    return word;
                }
                return 0L;
            }
            if (readers == 1L) {
                word = (word & ~MODE_MASK) | WRITE_FLAG;
                return word;
            }
            return 0L;
        }
    }

    public long tryConvertToReadLock(long stamp) {
        if (stamp == 0L) return 0L;
        synchronized (guard) {
            if ((stamp & WRITE_FLAG) != 0L) {
                if (word != stamp) return 0L;
                word = advanceEpoch(word) + 1L;
                wakeWaiting();
                return word;
            }
            if ((word & ~READ_MASK) != (stamp & ~READ_MASK)) return 0L;
            if ((stamp & READ_MASK) != 0L) {
                return (word & READ_MASK) > 0L ? stamp : 0L;
            }
            if ((word & READ_MASK) < READ_MASK) {
                word++;
                return word;
            }
            return 0L;
        }
    }

    public long tryConvertToOptimisticRead(long stamp) {
        if (stamp == 0L) return 0L;
        synchronized (guard) {
            if ((stamp & WRITE_FLAG) != 0L) {
                if (word != stamp) return 0L;
                word = advanceEpoch(word);
                wakeWaiting();
                return word;
            }
            if ((word & ~READ_MASK) != (stamp & ~READ_MASK)) return 0L;
            if ((stamp & READ_MASK) == 0L) return stamp;
            if ((word & READ_MASK) == 0L) return 0L;
            word--;
            if ((word & READ_MASK) == 0L) wakeWaiting();
            return word & ~READ_MASK;
        }
    }

    public boolean tryUnlockWrite() {
        synchronized (guard) {
            if ((word & WRITE_FLAG) == 0L) return false;
            word = advanceEpoch(word);
            wakeWaiting();
            return true;
        }
    }

    public boolean tryUnlockRead() {
        synchronized (guard) {
            if ((word & WRITE_FLAG) != 0L || (word & READ_MASK) == 0L) return false;
            word--;
            if ((word & READ_MASK) == 0L) wakeWaiting();
            return true;
        }
    }

    public boolean isWriteLocked() {
        return (word & WRITE_FLAG) != 0L;
    }

    public boolean isReadLocked() {
        long w = word;
        return (w & WRITE_FLAG) == 0L && (w & READ_MASK) != 0L;
    }

    public static boolean isWriteLockStamp(long stamp) {
        return (stamp & MODE_MASK) == WRITE_FLAG;
    }

    public static boolean isReadLockStamp(long stamp) {
        return (stamp & WRITE_FLAG) == 0L && (stamp & READ_MASK) != 0L;
    }

    public static boolean isLockStamp(long stamp) {
        return (stamp & MODE_MASK) != 0L;
    }

    public static boolean isOptimisticReadStamp(long stamp) {
        return stamp != 0L && (stamp & MODE_MASK) == 0L;
    }

    public int getReadLockCount() {
        long w = word;
        return (w & WRITE_FLAG) != 0L ? 0 : (int) (w & READ_MASK);
    }

    @Override
    public String toString() {
        long w = word;
        String suffix = (w & WRITE_FLAG) != 0L ? "[Write-locked]"
                : (w & READ_MASK) != 0L ? "[Read-locks:".concat(Long.toString(w & READ_MASK)).concat("]")
                : "[Unlocked]";
        return super.toString().concat(suffix);
    }

    public Lock asReadLock() {
        ReadLockView v = readView;
        return v != null ? v : (readView = new ReadLockView());
    }

    public Lock asWriteLock() {
        WriteLockView v = writeView;
        return v != null ? v : (writeView = new WriteLockView());
    }

    public ReadWriteLock asReadWriteLock() {
        ReadWriteLockView v = rwView;
        return v != null ? v : (rwView = new ReadWriteLockView());
    }

    private final class ReadLockView implements Lock {
        @Override
        public void lock() { readLock(); }

        @Override
        public void lockInterruptibly() throws InterruptedException { readLockInterruptibly(); }

        @Override
        public boolean tryLock() { return tryReadLock() != 0L; }

        @Override
        public boolean tryLock(long time, TimeUnit unit) throws InterruptedException { return tryReadLock(time, unit) != 0L; }

        @Override
        public void unlock() {
            if (!tryUnlockRead()) throw new IllegalMonitorStateException();
        }

        @Override
        public Condition newCondition() { throw new UnsupportedOperationException(); }
    }

    private final class WriteLockView implements Lock {
        @Override
        public void lock() { writeLock(); }

        @Override
        public void lockInterruptibly() throws InterruptedException { writeLockInterruptibly(); }

        @Override
        public boolean tryLock() { return tryWriteLock() != 0L; }

        @Override
        public boolean tryLock(long time, TimeUnit unit) throws InterruptedException { return tryWriteLock(time, unit) != 0L; }

        @Override
        public void unlock() {
            if (!tryUnlockWrite()) throw new IllegalMonitorStateException();
        }

        @Override
        public Condition newCondition() { throw new UnsupportedOperationException(); }
    }

    private final class ReadWriteLockView implements ReadWriteLock {
        @Override
        public Lock readLock() { return asReadLock(); }

        @Override
        public Lock writeLock() { return asWriteLock(); }
    }
}
