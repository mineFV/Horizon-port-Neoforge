package java.util.concurrent;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.RandomAccess;

/**
 * The model of java.util.concurrent.ForkJoinTask: lightweight fork/join computation supporting
 * recursive work-helping on ForkJoinWorkerThreads so nested joins never deadlock.
 */
public abstract class ForkJoinTask<V> implements Future<V>, Serializable {
    private static final int PENDING = 0;
    private static final int RUNNING = 1;
    private static final int NORMAL = 2;
    private static final int CANCELLED = 3;
    private static final int EXCEPTIONAL = 4;

    private int status = PENDING;
    private Throwable thrown;
    private short tag;

    public ForkJoinTask() {}

    @SuppressWarnings("unchecked")
    private static <E extends Throwable> void rethrowUnchecked(Throwable t) throws E {
        throw (E) t;
    }

    /** Executes this task if still pending. Returns final status. */
    final int runOnce() {
        synchronized (this) {
            if (status != PENDING) return status;
            status = RUNNING;
        }
        boolean done = false;
        Throwable ex = null;
        try {
            done = exec();
        } catch (Throwable t) {
            ex = t;
        }
        synchronized (this) {
            if (status == RUNNING) {
                if (ex != null) {
                    thrown = ex;
                    status = EXCEPTIONAL;
                    notifyAll();
                } else if (done) {
                    status = NORMAL;
                    notifyAll();
                } else {
                    status = PENDING;
                }
            }
            return status;
        }
    }

    private int awaitCompletion(boolean interruptible, boolean timed, long deadline) throws InterruptedException {
        Thread cur = Thread.currentThread();
        ForkJoinWorkerThread wt = (cur instanceof ForkJoinWorkerThread w) ? w : null;
        while (true) {
            int s;
            synchronized (this) {
                s = status;
                if (s >= NORMAL) return s;
            }
            if (interruptible && Thread.interrupted()) throw new InterruptedException();
            if (s == PENDING) {
                int after = runOnce();
                if (after >= NORMAL) return after;
                continue;
            }
            if (wt != null && wt.helpOneTask()) continue;
            synchronized (this) {
                if (status >= NORMAL) return status;
                if (timed) {
                    long left = deadline - System.nanoTime();
                    if (left <= 0L) return status;
                    long ms = left / 1_000_000L;
                    int ns = (int) (left % 1_000_000L);
                    try {
                        wait(ms, ns);
                    } catch (InterruptedException ie) {
                        if (interruptible) throw ie;
                        cur.interrupt();
                    }
                } else {
                    try {
                        wait();
                    } catch (InterruptedException ie) {
                        if (interruptible) throw ie;
                        cur.interrupt();
                    }
                }
            }
        }
    }

    public final ForkJoinTask<V> fork() {
        Thread cur = Thread.currentThread();
        if (cur instanceof ForkJoinWorkerThread wt) {
            wt.pushLocal(this);
        } else {
            ForkJoinPool.commonPool().externalPush(this);
        }
        return this;
    }

    public final V join() {
        int s;
        try {
            s = awaitCompletion(false, false, 0L);
        } catch (InterruptedException impossible) {
            throw new Error(impossible);
        }
        if (s == CANCELLED) throw new CancellationException();
        if (s == EXCEPTIONAL) rethrowUnchecked(getException());
        return getRawResult();
    }

    public final V invoke() {
        int s = runOnce();
        if (s < NORMAL) return join();
        if (s == CANCELLED) throw new CancellationException();
        if (s == EXCEPTIONAL) rethrowUnchecked(getException());
        return getRawResult();
    }

    public static void invokeAll(ForkJoinTask<?> t1, ForkJoinTask<?> t2) {
        t2.fork();
        t1.invoke();
        t2.join();
    }

    public static void invokeAll(ForkJoinTask<?>... tasks) {
        Throwable ex = null;
        int last = tasks.length - 1;
        for (int i = last; i >= 0; i--) {
            ForkJoinTask<?> t = tasks[i];
            if (t == null) {
                if (ex == null) ex = new NullPointerException();
            } else if (i != 0) {
                t.fork();
            } else {
                try {
                    t.invoke();
                } catch (Throwable e) {
                    if (ex == null) ex = e;
                }
            }
        }
        for (int i = 1; i <= last; i++) {
            ForkJoinTask<?> t = tasks[i];
            if (t != null) {
                if (ex != null) {
                    t.cancel(false);
                } else {
                    try {
                        t.join();
                    } catch (Throwable e) {
                        ex = e;
                    }
                }
            }
        }
        if (ex != null) rethrowUnchecked(ex);
    }

    public static <T extends ForkJoinTask<?>> Collection<T> invokeAll(Collection<T> tasks) {
        if (!(tasks instanceof RandomAccess) || !(tasks instanceof List<?>)) {
            invokeAll(tasks.toArray(new ForkJoinTask<?>[0]));
            return tasks;
        }
        @SuppressWarnings("unchecked")
        List<? extends ForkJoinTask<?>> list = (List<? extends ForkJoinTask<?>>) tasks;
        Throwable ex = null;
        int last = list.size() - 1;
        for (int i = last; i >= 0; i--) {
            ForkJoinTask<?> t = list.get(i);
            if (t == null) {
                if (ex == null) ex = new NullPointerException();
            } else if (i != 0) {
                t.fork();
            } else {
                try {
                    t.invoke();
                } catch (Throwable e) {
                    if (ex == null) ex = e;
                }
            }
        }
        for (int i = 1; i <= last; i++) {
            ForkJoinTask<?> t = list.get(i);
            if (t != null) {
                if (ex != null) {
                    t.cancel(false);
                } else {
                    try {
                        t.join();
                    } catch (Throwable e) {
                        ex = e;
                    }
                }
            }
        }
        if (ex != null) rethrowUnchecked(ex);
        return tasks;
    }

    @Override
    public boolean cancel(boolean mayInterruptIfRunning) {
        synchronized (this) {
            if (status >= NORMAL) return status == CANCELLED;
            status = CANCELLED;
            notifyAll();
            return true;
        }
    }

    @Override
    public final synchronized boolean isDone() {
        return status >= NORMAL;
    }

    @Override
    public final synchronized boolean isCancelled() {
        return status == CANCELLED;
    }

    public final synchronized boolean isCompletedAbnormally() {
        return status == CANCELLED || status == EXCEPTIONAL;
    }

    public final synchronized boolean isCompletedNormally() {
        return status == NORMAL;
    }

    @Override
    public synchronized State state() {
        return switch (status) {
            case NORMAL -> State.SUCCESS;
            case EXCEPTIONAL -> State.FAILED;
            case CANCELLED -> State.CANCELLED;
            default -> State.RUNNING;
        };
    }

    @Override
    public synchronized V resultNow() {
        if (status == NORMAL) return getRawResult();
        if (status == EXCEPTIONAL) throw new IllegalStateException("Task completed with exception");
        if (status == CANCELLED) throw new IllegalStateException("Task was cancelled");
        throw new IllegalStateException("Task has not completed");
    }

    @Override
    public synchronized Throwable exceptionNow() {
        if (status == EXCEPTIONAL) return thrown;
        if (status == NORMAL) throw new IllegalStateException("Task completed with a result");
        if (status == CANCELLED) throw new IllegalStateException("Task was cancelled");
        throw new IllegalStateException("Task has not completed");
    }

    public final synchronized Throwable getException() {
        if (status == CANCELLED) return new CancellationException();
        if (status == EXCEPTIONAL) return thrown;
        return null;
    }

    public void completeExceptionally(Throwable ex) {
        Objects.requireNonNull(ex);
        synchronized (this) {
            if (status < NORMAL) {
                thrown = (ex instanceof RuntimeException || ex instanceof Error) ? ex : new RuntimeException(ex);
                status = EXCEPTIONAL;
                notifyAll();
            }
        }
    }

    public void complete(V value) {
        try {
            setRawResult(value);
        } catch (Throwable ex) {
            completeExceptionally(ex);
            return;
        }
        synchronized (this) {
            if (status < NORMAL) {
                status = NORMAL;
                notifyAll();
            }
        }
    }

    public final void quietlyComplete() {
        synchronized (this) {
            if (status < NORMAL) {
                status = NORMAL;
                notifyAll();
            }
        }
    }

    @Override
    public final V get() throws InterruptedException, ExecutionException {
        int s = awaitCompletion(true, false, 0L);
        if (s == CANCELLED) throw new CancellationException();
        if (s == EXCEPTIONAL) throw new ExecutionException(getException());
        return getRawResult();
    }

    @Override
    public final V get(long timeout, TimeUnit unit) throws InterruptedException, ExecutionException, TimeoutException {
        Objects.requireNonNull(unit);
        long deadline = System.nanoTime() + unit.toNanos(timeout);
        int s = awaitCompletion(true, true, deadline);
        if (s < NORMAL) throw new TimeoutException();
        if (s == CANCELLED) throw new CancellationException();
        if (s == EXCEPTIONAL) throw new ExecutionException(getException());
        return getRawResult();
    }

    public final void quietlyJoin() {
        try {
            awaitCompletion(false, false, 0L);
        } catch (InterruptedException ignored) {
        }
    }

    public final void quietlyInvoke() {
        int s = runOnce();
        if (s < NORMAL) quietlyJoin();
    }

    public final boolean quietlyJoin(long timeout, TimeUnit unit) throws InterruptedException {
        Objects.requireNonNull(unit);
        long deadline = System.nanoTime() + unit.toNanos(timeout);
        return awaitCompletion(true, true, deadline) >= NORMAL;
    }

    public final boolean quietlyJoinUninterruptibly(long timeout, TimeUnit unit) {
        Objects.requireNonNull(unit);
        long deadline = System.nanoTime() + unit.toNanos(timeout);
        try {
            return awaitCompletion(false, true, deadline) >= NORMAL;
        } catch (InterruptedException impossible) {
            return isDone();
        }
    }

    public void reinitialize() {
        synchronized (this) {
            thrown = null;
            status = PENDING;
        }
    }

    public static ForkJoinPool getPool() {
        Thread cur = Thread.currentThread();
        return (cur instanceof ForkJoinWorkerThread wt) ? wt.getPool() : null;
    }

    public static boolean inForkJoinPool() {
        return Thread.currentThread() instanceof ForkJoinWorkerThread;
    }

    public boolean tryUnfork() {
        Thread cur = Thread.currentThread();
        return (cur instanceof ForkJoinWorkerThread wt) && wt.unpushLocal(this);
    }

    public static int getQueuedTaskCount() {
        Thread cur = Thread.currentThread();
        return (cur instanceof ForkJoinWorkerThread wt) ? wt.localSize() : 0;
    }

    public static int getSurplusQueuedTaskCount() {
        return getQueuedTaskCount();
    }

    public abstract V getRawResult();

    protected abstract void setRawResult(V value);

    protected abstract boolean exec();

    protected static ForkJoinTask<?> peekNextLocalTask() {
        Thread cur = Thread.currentThread();
        return (cur instanceof ForkJoinWorkerThread wt) ? wt.peekLocal() : null;
    }

    protected static ForkJoinTask<?> pollNextLocalTask() {
        Thread cur = Thread.currentThread();
        return (cur instanceof ForkJoinWorkerThread wt) ? wt.pollLocal() : null;
    }

    protected static ForkJoinTask<?> pollTask() {
        Thread cur = Thread.currentThread();
        return (cur instanceof ForkJoinWorkerThread wt) ? wt.pollAnyTask() : null;
    }

    protected static ForkJoinTask<?> pollSubmission() {
        Thread cur = Thread.currentThread();
        return (cur instanceof ForkJoinWorkerThread wt) ? wt.getPool().pollSubmission() : null;
    }

    public final synchronized short getForkJoinTaskTag() {
        return tag;
    }

    public final synchronized short setForkJoinTaskTag(short newValue) {
        short old = tag;
        tag = newValue;
        return old;
    }

    public final synchronized boolean compareAndSetForkJoinTaskTag(short expect, short update) {
        if (tag != expect) return false;
        tag = update;
        return true;
    }

    public static ForkJoinTask<?> adapt(Runnable runnable) {
        return new AdaptedRunnableAction(runnable);
    }

    public static <T> ForkJoinTask<T> adapt(Runnable runnable, T result) {
        return new AdaptedRunnable<>(runnable, result);
    }

    public static <T> ForkJoinTask<T> adapt(Callable<? extends T> callable) {
        return new AdaptedCallable<>(callable);
    }

    public static <T> ForkJoinTask<T> adaptInterruptible(Callable<? extends T> callable) {
        return new AdaptedCallable<>(callable);
    }

    private static final class AdaptedRunnableAction extends ForkJoinTask<Void> implements RunnableFuture<Void> {
        private final Runnable runnable;

        AdaptedRunnableAction(Runnable runnable) {
            this.runnable = Objects.requireNonNull(runnable);
        }

        @Override
        public Void getRawResult() { return null; }

        @Override
        protected void setRawResult(Void v) {}

        @Override
        protected boolean exec() {
            runnable.run();
            return true;
        }

        @Override
        public void run() { invoke(); }
    }

    private static final class AdaptedRunnable<T> extends ForkJoinTask<T> implements RunnableFuture<T> {
        private final Runnable runnable;
        private T result;

        AdaptedRunnable(Runnable runnable, T result) {
            this.runnable = Objects.requireNonNull(runnable);
            this.result = result;
        }

        @Override
        public T getRawResult() { return result; }

        @Override
        protected void setRawResult(T v) { result = v; }

        @Override
        protected boolean exec() {
            runnable.run();
            return true;
        }

        @Override
        public void run() { invoke(); }
    }

    private static final class AdaptedCallable<T> extends ForkJoinTask<T> implements RunnableFuture<T> {
        private final Callable<? extends T> callable;
        private T result;

        AdaptedCallable(Callable<? extends T> callable) {
            this.callable = Objects.requireNonNull(callable);
        }

        @Override
        public T getRawResult() { return result; }

        @Override
        protected void setRawResult(T v) { result = v; }

        @Override
        protected boolean exec() {
            try {
                result = callable.call();
                return true;
            } catch (RuntimeException | Error ex) {
                throw ex;
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        }

        @Override
        public void run() { invoke(); }
    }
}
