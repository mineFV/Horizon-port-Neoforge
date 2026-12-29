package java.util.concurrent;

/**
 * The model of java.util.concurrent.FutureTask: run computes once (runAndReset again and again); get waits for the
 * result, throws what the task threw in an ExecutionException, or a CancellationException once cancelled, a task that
 * runs too: it goes on, its result lost. Interrupting it then (cancel(true)) isn't modelled. Its state is guarded by its
 * monitor.
 */
public class FutureTask<V> implements RunnableFuture<V> {
    /** 0: new, 1: running, 2: done, 3: failed, 4: cancelled. */
    private int state;
    private Callable<V> callable;
    private Object outcome;

    public FutureTask(Callable<V> callable) {
        if (callable == null) throw new NullPointerException();
        this.callable = callable;
    }

    public FutureTask(Runnable runnable, V result) {
        this(Executors.callable(runnable, result));
    }

    public void run() {
        Callable<V> c;
        synchronized (this) {
            if (state != 0) return;
            state = 1;
            c = callable;
        }
        try {
            V result = c.call();
            set(2, result);
        } catch (Throwable ex) {
            set(3, ex);
        }
    }

    /** Runs it without keeping what it gives, new again after; false once it failed or was cancelled. */
    protected boolean runAndReset() {
        Callable<V> c;
        synchronized (this) {
            if (state != 0) return false;
            state = 1;
            c = callable;
        }
        try {
            c.call();
        } catch (Throwable ex) {
            set(3, ex);
            return false;
        }
        synchronized (this) {
            if (state != 1) return false;
            state = 0;
            return true;
        }
    }

    protected synchronized void set(V v) {
        if (state <= 1) {
            state = 2;
            outcome = v;
            callable = null;
            notifyAll();
            done();
        }
    }

    protected synchronized void setException(Throwable t) {
        if (state <= 1) {
            state = 3;
            outcome = t;
            callable = null;
            notifyAll();
            done();
        }
    }

    private synchronized void set(int s, Object value) {
        if (state != 1) return;
        state = s;
        outcome = value;
        callable = null;
        notifyAll();
        done();
    }

    protected void done() {}

    public synchronized boolean cancel(boolean mayInterruptIfRunning) {
        if (state >= 2) return false;
        if (state == 1 && mayInterruptIfRunning) throw new UnsupportedOperationException("interrupting a task that runs isn't modelled (horizon-port-neoforge)");
        state = 4;
        callable = null;
        notifyAll();
        done();
        return true;
    }

    public synchronized boolean isCancelled() {
        return state == 4;
    }

    public synchronized boolean isDone() {
        return state >= 2;
    }

    @Override
    public synchronized State state() {
        return switch (state) {
            case 2 -> State.SUCCESS;
            case 3 -> State.FAILED;
            case 4 -> State.CANCELLED;
            default -> State.RUNNING;
        };
    }

    @Override
    @SuppressWarnings("unchecked")
    public synchronized V resultNow() {
        if (state == 2) return (V) outcome;
        if (state == 3) throw new IllegalStateException("Task completed with exception");
        if (state == 4) throw new IllegalStateException("Task was cancelled");
        throw new IllegalStateException("Task has not completed");
    }

    @Override
    public synchronized Throwable exceptionNow() {
        if (state == 3) return (Throwable) outcome;
        if (state == 2) throw new IllegalStateException("Task completed with a result");
        if (state == 4) throw new IllegalStateException("Task was cancelled");
        throw new IllegalStateException("Task has not completed");
    }

    public synchronized V get() throws InterruptedException, ExecutionException {
        while (state < 2) wait();
        return report();
    }

    public synchronized V get(long timeout, TimeUnit unit) throws InterruptedException, ExecutionException, TimeoutException {
        if (unit == null) throw new NullPointerException();
        long end = System.nanoTime() + unit.toNanos(timeout);
        while (state < 2) {
            long left = (end - System.nanoTime()) / 1_000_000L;
            if (left <= 0) throw new TimeoutException();
            wait(left);
        }
        return report();
    }

    @SuppressWarnings("unchecked")
    private V report() throws ExecutionException {
        if (state == 2) return (V) outcome;
        if (state == 4) throw new CancellationException();
        throw new ExecutionException((Throwable) outcome);
    }

    public String toString() {
        String status;
        synchronized (this) {
            status = state == 2 ? "[Completed normally]" : state == 3 ? "[Completed exceptionally: ".concat(String.valueOf(outcome)).concat("]")
                    : state == 4 ? "[Cancelled]" : "[Not completed]";
        }
        return super.toString().concat(status);
    }
}
