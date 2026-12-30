package java.util.concurrent;

/**
 * The model of java.util.concurrent.Phaser: reusable multi-phase synchronization barrier
 * supporting dynamic party registration, deregistration, and optional parent hierarchy.
 */
public class Phaser {
    private static final int MAX_PARTIES = 65535;
    private static final int MAX_PHASE = Integer.MAX_VALUE;

    private final Phaser parent;
    private final Phaser root;
    private final Object gate = new Object();
    private int phase;
    private int registered;
    private int unarrived;
    private boolean terminated;

    public Phaser() {
        this(null, 0);
    }

    public Phaser(int parties) {
        this(null, parties);
    }

    public Phaser(Phaser parent) {
        this(parent, 0);
    }

    public Phaser(Phaser parent, int parties) {
        if (parties < 0 || parties > MAX_PARTIES) {
            throw new IllegalArgumentException("Illegal number of parties");
        }
        this.parent = parent;
        this.root = parent == null ? this : parent.root;
        this.registered = parties;
        this.unarrived = parties;
        if (parent != null) {
            this.phase = parent.getPhase();
            if (this.phase < 0) {
                this.terminated = true;
            } else if (parties > 0) {
                parent.register();
            }
        }
    }

    public int register() {
        return bulkRegister(1);
    }

    public int bulkRegister(int parties) {
        if (parties < 0) throw new IllegalArgumentException();
        if (parties == 0) return getPhase();
        synchronized (gate) {
            if (terminated) return phase;
            if (registered + parties > MAX_PARTIES) {
                throw new IllegalStateException("Attempt to register more than " + MAX_PARTIES + " parties");
            }
            boolean wasEmpty = (registered == 0);
            registered += parties;
            unarrived += parties;
            if (wasEmpty && parent != null) {
                parent.register();
            }
            return phase;
        }
    }

    public int arrive() {
        return doArrive(false);
    }

    public int arriveAndDeregister() {
        return doArrive(true);
    }

    private int doArrive(boolean deregister) {
        boolean notifyParent = false;
        int curPhase;
        synchronized (gate) {
            if (terminated) return phase;
            curPhase = phase;
            if (unarrived <= 0) {
                throw new IllegalStateException("Attempted arrival of unregistered party for " + this);
            }
            unarrived--;
            if (deregister) registered--;
            if (unarrived == 0) {
                if (parent == null) {
                    advancePhaseLocked();
                } else {
                    notifyParent = true;
                }
            }
        }
        if (notifyParent) {
            int pPhase = deregister && registered == 0 ? parent.arriveAndDeregister() : parent.arrive();
            synchronized (gate) {
                if (pPhase < 0) {
                    terminateLocked();
                } else {
                    phase = (curPhase + 1) & MAX_PHASE;
                    unarrived = registered;
                    gate.notifyAll();
                }
            }
        }
        return curPhase;
    }

    private void advancePhaseLocked() {
        if (onAdvance(phase, registered)) {
            terminateLocked();
        } else {
            phase = (phase + 1) & MAX_PHASE;
            unarrived = registered;
            gate.notifyAll();
        }
    }

    private void terminateLocked() {
        if (!terminated) {
            terminated = true;
            phase = phase | Integer.MIN_VALUE;
            gate.notifyAll();
        }
    }

    public int arriveAndAwaitAdvance() {
        int p = arrive();
        if (p < 0) return p;
        return awaitAdvance(p);
    }

    public int awaitAdvance(int phase) {
        if (phase < 0) return phase;
        if (parent != null) return root.awaitAdvance(phase);
        synchronized (gate) {
            boolean interrupted = false;
            while (!terminated && this.phase == phase) {
                try {
                    gate.wait();
                } catch (InterruptedException ex) {
                    interrupted = true;
                }
            }
            if (interrupted) Thread.currentThread().interrupt();
            return this.phase;
        }
    }

    public int awaitAdvanceInterruptibly(int phase) throws InterruptedException {
        if (Thread.interrupted()) throw new InterruptedException();
        if (phase < 0) return phase;
        if (parent != null) return root.awaitAdvanceInterruptibly(phase);
        synchronized (gate) {
            while (!terminated && this.phase == phase) {
                gate.wait();
            }
            return this.phase;
        }
    }

    public int awaitAdvanceInterruptibly(int phase, long timeout, TimeUnit unit)
            throws InterruptedException, TimeoutException {
        if (Thread.interrupted()) throw new InterruptedException();
        if (phase < 0) return phase;
        if (parent != null) return root.awaitAdvanceInterruptibly(phase, timeout, unit);
        long deadline = System.nanoTime() + Math.max(0L, unit.toNanos(timeout));
        synchronized (gate) {
            while (!terminated && this.phase == phase) {
                long rem = deadline - System.nanoTime();
                if (rem <= 0L) throw new TimeoutException();
                gate.wait(rem / 1_000_000L, (int) (rem % 1_000_000L));
            }
            return this.phase;
        }
    }

    public void forceTermination() {
        synchronized (root.gate) {
            root.terminateLocked();
        }
    }

    public final int getPhase() {
        synchronized (root.gate) {
            return root.phase;
        }
    }

    public int getRegisteredParties() {
        synchronized (gate) { return registered; }
    }

    public int getArrivedParties() {
        synchronized (gate) { return registered - unarrived; }
    }

    public int getUnarrivedParties() {
        synchronized (gate) { return unarrived; }
    }

    public Phaser getParent() { return parent; }

    public Phaser getRoot() { return root; }

    public boolean isTerminated() { return getPhase() < 0; }

    protected boolean onAdvance(int phase, int registeredParties) {
        return registeredParties == 0;
    }

    @Override
    public String toString() {
        synchronized (gate) {
            return super.toString() + "[phase = " + getPhase()
                    + " parties = " + registered
                    + " arrived = " + (registered - unarrived) + "]";
        }
    }
}
