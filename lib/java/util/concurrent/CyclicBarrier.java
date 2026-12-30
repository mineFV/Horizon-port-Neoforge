package java.util.concurrent;

import java.util.Objects;

/**
 * The model of java.util.concurrent.CyclicBarrier: reusable multi-party rendezvous with optional
 * barrier action and generation-based break/reset semantics.
 */
public class CyclicBarrier {
    private static final class Cycle {
        boolean broken;
    }

    private final Object guard = new Object();
    private final int parties;
    private final Runnable barrierAction;
    private Cycle current = new Cycle();
    private int pending;

    public CyclicBarrier(int parties, Runnable barrierAction) {
        if (parties <= 0) throw new IllegalArgumentException();
        this.parties = parties;
        this.pending = parties;
        this.barrierAction = barrierAction;
    }

    public CyclicBarrier(int parties) {
        this(parties, null);
    }

    public int getParties() {
        return parties;
    }

    private void breakCurrent() {
        current.broken = true;
        pending = parties;
        guard.notifyAll();
    }

    private void startNextCycle() {
        guard.notifyAll();
        pending = parties;
        current = new Cycle();
    }

    private int enter(boolean timed, long nanos) throws InterruptedException, BrokenBarrierException, TimeoutException {
        synchronized (guard) {
            Cycle cycle = current;
            if (cycle.broken) throw new BrokenBarrierException();
            if (Thread.interrupted()) {
                breakCurrent();
                throw new InterruptedException();
            }
            int index = --pending;
            if (index == 0) {
                boolean ran = false;
                try {
                    Runnable action = barrierAction;
                    if (action != null) action.run();
                    ran = true;
                    startNextCycle();
                    return 0;
                } finally {
                    if (!ran) breakCurrent();
                }
            }
            long deadline = timed ? System.nanoTime() + nanos : 0L;
            while (true) {
                try {
                    if (!timed) {
                        guard.wait();
                    } else {
                        long left = deadline - System.nanoTime();
                        if (left <= 0L) {
                            if (cycle == current && !cycle.broken) {
                                breakCurrent();
                                throw new TimeoutException();
                            }
                            if (cycle.broken) throw new BrokenBarrierException();
                            return index;
                        }
                        long ms = left / 1_000_000L;
                        int ns = (int) (left % 1_000_000L);
                        guard.wait(ms, ns);
                    }
                } catch (InterruptedException ie) {
                    if (cycle == current && !cycle.broken) {
                        breakCurrent();
                        throw ie;
                    }
                    Thread.currentThread().interrupt();
                }
                if (cycle.broken) throw new BrokenBarrierException();
                if (cycle != current) return index;
            }
        }
    }

    public int await() throws InterruptedException, BrokenBarrierException {
        try {
            return enter(false, 0L);
        } catch (TimeoutException impossible) {
            throw new Error(impossible);
        }
    }

    public int await(long timeout, TimeUnit unit) throws InterruptedException, BrokenBarrierException, TimeoutException {
        Objects.requireNonNull(unit);
        return enter(true, unit.toNanos(timeout));
    }

    public boolean isBroken() {
        synchronized (guard) {
            return current.broken;
        }
    }

    public void reset() {
        synchronized (guard) {
            breakCurrent();
            startNextCycle();
        }
    }

    public int getNumberWaiting() {
        synchronized (guard) {
            return parties - pending;
        }
    }
}
