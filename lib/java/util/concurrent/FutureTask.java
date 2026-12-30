package java.util.concurrent;

/**
 * The model of java.util.concurrent.FutureTask: run computes once (runAndReset again and again);
 * get waits for the result, throws what the task threw in an ExecutionException, or a
 * CancellationException once cancelled. cancel(true) interrupts the executing thread.
 */
public class FutureTask<V> implements RunnableFuture<V> {
    /** 0: new, 1: running, 2: done, 3: failed, 4: cancelled. */
    private int state;
    private Callable<V> callable;
    private Object outcome;
    private Thread runner;

    public FutureTask(Callable<V> callable) {
        if (callable == null) throw new NullPointerException();
        this.callable = callable;
    }

    public FutureTask(Runnable runnable, V result) {
        this(Executors.callable(runnable, result));
    }

    @Override
    public void run() {
        Callable<V> c;
        synchronized (this) {
            if (state != 0) return;
            state = 1;
            runner = Thread.currentThread();
            c = callable;
        }
        try {
            V result = c.call();
            set(result);
        } catch (Throwable ex) {
            setException(ex);
        } finally {
            synchronized (this) {
                runner = null;
            }
        }
    }

    /** Runs it without keeping what it gives, new again after; false once it failed or was cancelled. */
    protected boolean runAndReset() {
        Callable<V> c;
        synchronized (this) {
            if (state != 0) return false;
            state = 1;
            runner = Thread.currentThread();
            c = callable;
        }
        try {
            c.call();
        } catch (Throwable ex) {
            setException(ex);
            return false;
        } finally {
            synchronized (this) {
                runner = null;
            }
        }
        synchronized (this) {
            if (state != 1) return false;
            state = 0;
            return true;
        }
    }

    protected void set(V v) {
        boolean finished;
        synchronized (this) {
            finished = state <= 1;
            if (finished) {
                state = 2;
                outcome = v;
                callable = null;
                notifyAll();
            }
        }
        if (finished) done();
    }

    protected void setException(Throwable t) {
        boolean finished;
        synchronized (this) {
            finished = state <= 1;
            if (finished) {
                state = 3;
                outcome = t;
                callable = null;
                notifyAll();
            }
        }
        if (finished) done();
    }

    protected void done() {}

    @Override
    public boolean cancel(boolean mayInterruptIfRunning) {
        Thread toInterrupt = null;
        synchronized (this) {
            if (state >= 2) return false;
            if (mayInterruptIfRunning) toInterrupt = runner;
            state = 4;
            callable = null;
            notifyAll();
        }
        if (toInterrupt != null) toInterrupt.interrupt();
        done();
        return true;
    }

    @Override
    public synchronized boolean isCancelled() {
        return state == 4;
    }

    @Override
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

    @Override
    public synchronized V get() throws InterruptedException, ExecutionException {
        if (Thread.interrupted()) throw new InterruptedException();
        while (state < 2) wait();
        return report();
    }

    @Override
    public synchronized V get(long timeout, TimeUnit unit) throws InterruptedException, ExecutionException, TimeoutException {
        if (unit == null) throw new NullPointerException();
        if (Thread.interrupted()) throw new InterruptedException();
        long end = System.nanoTime() + unit.toNanos(timeout);
        while (state < 2) {
            long left = end - System.nanoTime();
            if (left <= 0L) throw new TimeoutException();
            long ms = left / 1_000_000L;
            int ns = (int) (left % 1_000_000L);
            wait(ms, ns);
        }
        return report();
    }

    @SuppressWarnings("unchecked")
    private V report() throws ExecutionException {
        if (state == 2) return (V) outcome;
        if (state == 4) throw new CancellationException();
        throw new ExecutionException((Throwable) outcome);
    }

    @Override
    public String toString() {
        String status;
        synchronized (this) {
            status = state == 2 ? "[Completed normally]"
                    : state == 3 ? "[Completed exceptionally: ".concat(String.valueOf(outcome)).concat("]")
                    : state == 4 ? "[Cancelled]"
                    : "[Not completed]";
        }
        return super.toString().concat(status);
    }
}
