package java.util.concurrent;

import java.util.Objects;

/**
 * The model of java.util.concurrent.CountDownLatch: one-shot countdown barrier guarded by an
 * internal monitor.
 */
public class CountDownLatch {
    private final Object guard = new Object();
    private int remaining;

    public CountDownLatch(int count) {
        if (count < 0) throw new IllegalArgumentException("count < 0");
        this.remaining = count;
    }

    public void await() throws InterruptedException {
        if (Thread.interrupted()) throw new InterruptedException();
        synchronized (guard) {
            while (remaining > 0) guard.wait();
        }
    }

    public boolean await(long timeout, TimeUnit unit) throws InterruptedException {
        Objects.requireNonNull(unit);
        if (Thread.interrupted()) throw new InterruptedException();
        long nanos = unit.toNanos(timeout);
        long deadline = System.nanoTime() + nanos;
        synchronized (guard) {
            while (remaining > 0) {
                long left = deadline - System.nanoTime();
                if (left <= 0L) return false;
                long ms = left / 1_000_000L;
                int ns = (int) (left % 1_000_000L);
                guard.wait(ms, ns);
            }
            return true;
        }
    }

    public void countDown() {
        synchronized (guard) {
            if (remaining > 0) {
                remaining--;
                if (remaining == 0) guard.notifyAll();
            }
        }
    }

    public long getCount() {
        synchronized (guard) {
            return remaining;
        }
    }

    @Override
    public String toString() {
        return super.toString().concat("[Count = ").concat(Long.toString(getCount())).concat("]");
    }
}
