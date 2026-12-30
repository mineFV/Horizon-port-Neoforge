package java.util.concurrent.locks;

import java.util.HashMap;

/**
 * The model of java.util.concurrent.locks.LockSupport: per-thread binary park permits backed by the
 * runtime's thread parker, and per-thread blocker objects keyed by monotonic thread id so no cycle is
 * formed with Thread objects.
 */
public class LockSupport {
    private static final HashMap<Long, Object> BLOCKERS = new HashMap<>();

    private LockSupport() {}

    public static void setCurrentBlocker(Object blocker) {
        setBlocker(Thread.currentThread().threadId(), blocker);
    }

    private static void setBlocker(long tid, Object blocker) {
        synchronized (BLOCKERS) {
            if (blocker == null) BLOCKERS.remove(tid);
            else BLOCKERS.put(tid, blocker);
        }
    }

    public static Object getBlocker(Thread t) {
        if (t == null) throw new NullPointerException();
        synchronized (BLOCKERS) {
            return BLOCKERS.get(t.threadId());
        }
    }

    public static void unpark(Thread thread) {
        if (thread != null && thread.isAlive()) {
            jUnpark(thread.threadId());
        }
    }

    public static void park() {
        jPark(Thread.currentThread().threadId(), false, 0L);
    }

    public static void park(Object blocker) {
        long tid = Thread.currentThread().threadId();
        setBlocker(tid, blocker);
        try {
            jPark(tid, false, 0L);
        } finally {
            setBlocker(tid, null);
        }
    }

    public static void parkNanos(long nanos) {
        if (nanos > 0L) {
            jPark(Thread.currentThread().threadId(), true, nanos);
        }
    }

    public static void parkNanos(Object blocker, long nanos) {
        if (nanos > 0L) {
            long tid = Thread.currentThread().threadId();
            setBlocker(tid, blocker);
            try {
                jPark(tid, true, nanos);
            } finally {
                setBlocker(tid, null);
            }
        }
    }

    public static void parkUntil(long deadline) {
        long millis = deadline - System.currentTimeMillis();
        if (millis <= 0L) return;
        long nanos = millis > Long.MAX_VALUE / 1_000_000L ? Long.MAX_VALUE : millis * 1_000_000L;
        jPark(Thread.currentThread().threadId(), true, nanos);
    }

    public static void parkUntil(Object blocker, long deadline) {
        long millis = deadline - System.currentTimeMillis();
        if (millis <= 0L) return;
        long nanos = millis > Long.MAX_VALUE / 1_000_000L ? Long.MAX_VALUE : millis * 1_000_000L;
        long tid = Thread.currentThread().threadId();
        setBlocker(tid, blocker);
        try {
            jPark(tid, true, nanos);
        } finally {
            setBlocker(tid, null);
        }
    }

    private static native void jPark(long tid, boolean timed, long nanos);

    private static native void jUnpark(long tid);
}
