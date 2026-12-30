package java.util.concurrent;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * The model of java.util.concurrent.ForkJoinPool: work-stealing pool of ForkJoinWorkerThreads with
 * a shared submission queue, per-worker deques, quiescence tracking, and a lazy common pool.
 */
public class ForkJoinPool extends AbstractExecutorService {
    public interface ForkJoinWorkerThreadFactory {
        ForkJoinWorkerThread newThread(ForkJoinPool pool);
    }

    public interface ManagedBlocker {
        boolean block() throws InterruptedException;

        boolean isReleasable();
    }

    public static final ForkJoinWorkerThreadFactory defaultForkJoinWorkerThreadFactory = ForkJoinWorkerThread::new;

    private static int poolCounter;
    private static ForkJoinPool common;

    private static synchronized int nextPoolNumber() {
        return ++poolCounter;
    }

    public static synchronized ForkJoinPool commonPool() {
        if (common == null) {
            int p = Math.max(1, jAvailableProcessors() - 1);
            common = new ForkJoinPool(p, defaultForkJoinWorkerThreadFactory, null, false, true);
        }
        return common;
    }

    public static int getCommonPoolParallelism() {
        return commonPool().parallelism;
    }

    private final Object guard = new Object();
    private final int parallelism;
    private final ForkJoinWorkerThreadFactory factory;
    private final Thread.UncaughtExceptionHandler ueh;
    private final boolean asyncMode;
    private final boolean isCommon;
    private final String namePrefix;

    private final ArrayDeque<ForkJoinTask<?>> submissions = new ArrayDeque<>();
    private final ArrayList<ForkJoinWorkerThread> workers = new ArrayList<>();
    private int workerSeq;
    private int activeCount;
    private long stealCount;
    private boolean shutdown;
    private boolean stopped;
    private boolean terminated;

    public ForkJoinPool() {
        this(Math.max(1, jAvailableProcessors()), defaultForkJoinWorkerThreadFactory, null, false, false);
    }

    public ForkJoinPool(int parallelism) {
        this(parallelism, defaultForkJoinWorkerThreadFactory, null, false, false);
    }

    public ForkJoinPool(int parallelism, ForkJoinWorkerThreadFactory factory,
                        Thread.UncaughtExceptionHandler handler, boolean asyncMode) {
        this(parallelism, factory, handler, asyncMode, false);
    }

    public ForkJoinPool(int parallelism, ForkJoinWorkerThreadFactory factory,
                        Thread.UncaughtExceptionHandler handler, boolean asyncMode,
                        int corePoolSize, int maximumPoolSize, int minimumRunnable,
                        Predicate<? super ForkJoinPool> saturate,
                        long keepAliveTime, TimeUnit unit) {
        this(parallelism, factory, handler, asyncMode, false);
        if (corePoolSize < 0 || maximumPoolSize < parallelism || minimumRunnable < 0 || keepAliveTime <= 0L) {
            throw new IllegalArgumentException();
        }
        Objects.requireNonNull(unit);
    }

    private ForkJoinPool(int parallelism, ForkJoinWorkerThreadFactory factory,
                         Thread.UncaughtExceptionHandler handler, boolean asyncMode, boolean isCommon) {
        if (parallelism <= 0 || parallelism > 32767) throw new IllegalArgumentException();
        Objects.requireNonNull(factory);
        this.parallelism = parallelism;
        this.factory = factory;
        this.ueh = handler;
        this.asyncMode = asyncMode;
        this.isCommon = isCommon;
        this.namePrefix = isCommon
                ? "ForkJoinPool.commonPool-worker-"
                : "ForkJoinPool-".concat(Integer.toString(nextPoolNumber())).concat("-worker-");
    }

    final int registerWorker(ForkJoinWorkerThread wt) {
        synchronized (guard) {
            int idx = ++workerSeq;
            workers.add(wt);
            return idx;
        }
    }

    final String workerName(int index) {
        return namePrefix.concat(Integer.toString(index));
    }

    final void deregisterWorker(ForkJoinWorkerThread wt, Throwable ex) {
        synchronized (guard) {
            workers.remove(wt);
            if (shutdown && workers.isEmpty() && (stopped || submissions.isEmpty())) {
                terminated = true;
            }
            guard.notifyAll();
        }
        if (ex != null && ueh != null) {
            ueh.uncaughtException(wt, ex);
        }
    }

    final void signalWork() {
        ForkJoinWorkerThread toStart = null;
        synchronized (guard) {
            if (!stopped && workers.size() < parallelism) {
                toStart = factory.newThread(this);
            }
            guard.notifyAll();
        }
        if (toStart != null) toStart.start();
    }

    final void externalPush(ForkJoinTask<?> task) {
        Objects.requireNonNull(task);
        ForkJoinWorkerThread toStart = null;
        synchronized (guard) {
            if (shutdown) throw new RejectedExecutionException();
            submissions.addLast(task);
            if (workers.size() < parallelism) {
                toStart = factory.newThread(this);
            }
            guard.notifyAll();
        }
        if (toStart != null) toStart.start();
    }

    final ForkJoinTask<?> pollSubmission() {
        synchronized (guard) {
            return submissions.pollFirst();
        }
    }

    final ForkJoinTask<?> stealOrSubmit(ForkJoinWorkerThread self) {
        ForkJoinTask<?> sub = pollSubmission();
        if (sub != null) return sub;
        ArrayList<ForkJoinWorkerThread> snapshot;
        synchronized (guard) {
            snapshot = new ArrayList<>(workers);
        }
        for (ForkJoinWorkerThread peer : snapshot) {
            if (peer == self) continue;
            ForkJoinTask<?> stolen = peer.stealTask();
            if (stolen != null) {
                synchronized (guard) {
                    stealCount++;
                }
                return stolen;
            }
        }
        return null;
    }

    final void runWorkerLoop(ForkJoinWorkerThread self) {
        while (true) {
            ForkJoinTask<?> task = self.pollAnyTask();
            if (task != null) {
                synchronized (guard) {
                    activeCount++;
                }
                try {
                    task.runOnce();
                } finally {
                    synchronized (guard) {
                        activeCount--;
                        if (activeCount == 0 && submissions.isEmpty()) guard.notifyAll();
                    }
                }
                continue;
            }
            synchronized (guard) {
                if (stopped) return;
                if (shutdown && submissions.isEmpty() && allLocalDequesEmpty()) return;
                if (!submissions.isEmpty() || !allLocalDequesEmpty()) continue;
                try {
                    guard.wait();
                } catch (InterruptedException ie) {
                    if (stopped) return;
                }
            }
        }
    }

    private boolean allLocalDequesEmpty() {
        for (ForkJoinWorkerThread wt : workers) {
            if (wt.localSize() > 0) return false;
        }
        return true;
    }

    public <T> T invoke(ForkJoinTask<T> task) {
        Objects.requireNonNull(task);
        externalPush(task);
        return task.join();
    }

    public void execute(ForkJoinTask<?> task) {
        externalPush(task);
    }

    @Override
    public void execute(Runnable task) {
        Objects.requireNonNull(task);
        ForkJoinTask<?> fjt = (task instanceof ForkJoinTask<?> t) ? t : ForkJoinTask.adapt(task);
        externalPush(fjt);
    }

    public <T> ForkJoinTask<T> submit(ForkJoinTask<T> task) {
        externalPush(task);
        return task;
    }

    public <T> ForkJoinTask<T> externalSubmit(ForkJoinTask<T> task) {
        externalPush(task);
        return task;
    }

    public <T> ForkJoinTask<T> lazySubmit(ForkJoinTask<T> task) {
        externalPush(task);
        return task;
    }

    @Override
    public <T> ForkJoinTask<T> submit(Callable<T> task) {
        ForkJoinTask<T> f = ForkJoinTask.adapt(task);
        externalPush(f);
        return f;
    }

    @Override
    public <T> ForkJoinTask<T> submit(Runnable task, T result) {
        ForkJoinTask<T> f = ForkJoinTask.adapt(task, result);
        externalPush(f);
        return f;
    }

    @Override
    @SuppressWarnings("unchecked")
    public ForkJoinTask<?> submit(Runnable task) {
        Objects.requireNonNull(task);
        ForkJoinTask<?> f = (task instanceof ForkJoinTask<?> t) ? t : ForkJoinTask.adapt(task);
        externalPush(f);
        return f;
    }

    @Override
    public <T> List<Future<T>> invokeAll(Collection<? extends Callable<T>> tasks) {
        Objects.requireNonNull(tasks);
        ArrayList<Future<T>> futures = new ArrayList<>(tasks.size());
        try {
            for (Callable<T> c : tasks) {
                ForkJoinTask<T> f = ForkJoinTask.adapt(c);
                futures.add(f);
                externalPush(f);
            }
            for (Future<T> f : futures) {
                ((ForkJoinTask<T>) f).quietlyJoin();
            }
            return futures;
        } catch (Throwable ex) {
            for (Future<T> f : futures) f.cancel(false);
            throw ex;
        }
    }

    public ForkJoinWorkerThreadFactory getFactory() {
        return factory;
    }

    public Thread.UncaughtExceptionHandler getUncaughtExceptionHandler() {
        return ueh;
    }

    public int getParallelism() {
        return parallelism;
    }

    public int getPoolSize() {
        synchronized (guard) {
            return workers.size();
        }
    }

    public boolean getAsyncMode() {
        return asyncMode;
    }

    public int getRunningThreadCount() {
        synchronized (guard) {
            return activeCount;
        }
    }

    public int getActiveThreadCount() {
        synchronized (guard) {
            return activeCount;
        }
    }

    public boolean isQuiescent() {
        synchronized (guard) {
            return activeCount == 0 && submissions.isEmpty() && allLocalDequesEmpty();
        }
    }

    public long getStealCount() {
        synchronized (guard) {
            return stealCount;
        }
    }

    public long getQueuedTaskCount() {
        synchronized (guard) {
            long total = 0L;
            for (ForkJoinWorkerThread wt : workers) total += wt.localSize();
            return total;
        }
    }

    public int getQueuedSubmissionCount() {
        synchronized (guard) {
            return submissions.size();
        }
    }

    public boolean hasQueuedSubmissions() {
        synchronized (guard) {
            return !submissions.isEmpty();
        }
    }

    @Override
    public String toString() {
        int size, active, subs;
        long steals, tasks;
        boolean term, stop, shut;
        synchronized (guard) {
            size = workers.size();
            active = activeCount;
            subs = submissions.size();
            steals = stealCount;
            long t = 0L;
            for (ForkJoinWorkerThread wt : workers) t += wt.localSize();
            tasks = t;
            term = terminated;
            stop = stopped;
            shut = shutdown;
        }
        String label = term ? "Terminated"
                : stop ? "Terminating"
                : shut ? "Shutting down"
                : "Running";
        return super.toString().concat("[").concat(label)
                .concat(", parallelism = ").concat(Integer.toString(parallelism))
                .concat(", size = ").concat(Integer.toString(size))
                .concat(", active = ").concat(Integer.toString(active))
                .concat(", running = ").concat(Integer.toString(active))
                .concat(", steals = ").concat(Long.toString(steals))
                .concat(", tasks = ").concat(Long.toString(tasks))
                .concat(", submissions = ").concat(Integer.toString(subs))
                .concat("]");
    }

    @Override
    public void shutdown() {
        if (isCommon) return;
        synchronized (guard) {
            shutdown = true;
            if (workers.isEmpty() && submissions.isEmpty()) terminated = true;
            guard.notifyAll();
        }
    }

    @Override
    public List<Runnable> shutdownNow() {
        if (isCommon) return List.of();
        ArrayList<Runnable> drained = new ArrayList<>();
        ArrayList<Thread> toInterrupt;
        synchronized (guard) {
            shutdown = true;
            stopped = true;
            ForkJoinTask<?> t;
            while ((t = submissions.pollFirst()) != null) {
                t.cancel(false);
            }
            toInterrupt = new ArrayList<>(workers);
            if (workers.isEmpty()) terminated = true;
            guard.notifyAll();
        }
        for (Thread th : toInterrupt) th.interrupt();
        return drained;
    }

    @Override
    public boolean isTerminated() {
        synchronized (guard) {
            return terminated;
        }
    }

    public boolean isTerminating() {
        synchronized (guard) {
            return stopped && !terminated;
        }
    }

    @Override
    public boolean isShutdown() {
        synchronized (guard) {
            return shutdown;
        }
    }

    @Override
    public boolean awaitTermination(long timeout, TimeUnit unit) throws InterruptedException {
        Objects.requireNonNull(unit);
        if (isCommon) return false;
        long deadline = System.nanoTime() + unit.toNanos(timeout);
        synchronized (guard) {
            while (!terminated) {
                long left = deadline - System.nanoTime();
                if (left <= 0L) return false;
                long ms = left / 1_000_000L;
                int ns = (int) (left % 1_000_000L);
                guard.wait(ms, ns);
            }
            return true;
        }
    }

    public boolean awaitQuiescence(long timeout, TimeUnit unit) {
        Objects.requireNonNull(unit);
        long deadline = System.nanoTime() + unit.toNanos(timeout);
        synchronized (guard) {
            while (!isQuiescent()) {
                long left = deadline - System.nanoTime();
                if (left <= 0L) return false;
                long ms = left / 1_000_000L;
                int ns = (int) (left % 1_000_000L);
                try {
                    guard.wait(ms, ns);
                } catch (InterruptedException ignored) {
                }
            }
            return true;
        }
    }

    public static void managedBlock(ManagedBlocker blocker) throws InterruptedException {
        Objects.requireNonNull(blocker);
        while (!blocker.isReleasable() && !blocker.block()) {
            // retry until releasable or block reports completion
        }
    }

    @Override
    protected <T> RunnableFuture<T> newTaskFor(Runnable runnable, T value) {
        return new FutureTask<>(runnable, value);
    }

    @Override
    protected <T> RunnableFuture<T> newTaskFor(Callable<T> callable) {
        return new FutureTask<>(callable);
    }

    private static native int jAvailableProcessors();
}
