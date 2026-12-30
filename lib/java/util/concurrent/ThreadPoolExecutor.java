package java.util.concurrent;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/**
 * The model of java.util.concurrent.ThreadPoolExecutor: manages core and maximum worker threads
 * over a caller-supplied BlockingQueue with keep-alive timeouts, rejection policies, lifecycle
 * hooks, and pool metrics.
 */
public class ThreadPoolExecutor extends AbstractExecutorService {
    private static final int RUNNING = 0;
    private static final int SHUTDOWN = 1;
    private static final int STOP = 2;
    private static final int TERMINATED = 3;

    private static final RejectedExecutionHandler DEFAULT_HANDLER = new AbortPolicy();

    private final Object guard = new Object();
    private int runState = RUNNING;
    private final BlockingQueue<Runnable> workQueue;
    private volatile ThreadFactory threadFactory;
    private volatile RejectedExecutionHandler handler;
    private volatile long keepAliveNanos;
    private volatile boolean allowCoreThreadTimeOut;
    private volatile int corePoolSize;
    private volatile int maximumPoolSize;

    private final HashSet<PoolWorker> workers = new HashSet<>();
    private int activeCount;
    private int largestPoolSize;
    private long completedTaskCount;

    public ThreadPoolExecutor(int corePoolSize, int maximumPoolSize, long keepAliveTime, TimeUnit unit,
                              BlockingQueue<Runnable> workQueue) {
        this(corePoolSize, maximumPoolSize, keepAliveTime, unit, workQueue,
                Executors.defaultThreadFactory(), DEFAULT_HANDLER);
    }

    public ThreadPoolExecutor(int corePoolSize, int maximumPoolSize, long keepAliveTime, TimeUnit unit,
                              BlockingQueue<Runnable> workQueue, ThreadFactory threadFactory) {
        this(corePoolSize, maximumPoolSize, keepAliveTime, unit, workQueue, threadFactory, DEFAULT_HANDLER);
    }

    public ThreadPoolExecutor(int corePoolSize, int maximumPoolSize, long keepAliveTime, TimeUnit unit,
                              BlockingQueue<Runnable> workQueue, RejectedExecutionHandler handler) {
        this(corePoolSize, maximumPoolSize, keepAliveTime, unit, workQueue,
                Executors.defaultThreadFactory(), handler);
    }

    public ThreadPoolExecutor(int corePoolSize, int maximumPoolSize, long keepAliveTime, TimeUnit unit,
                              BlockingQueue<Runnable> workQueue, ThreadFactory threadFactory,
                              RejectedExecutionHandler handler) {
        if (corePoolSize < 0 || maximumPoolSize <= 0 || maximumPoolSize < corePoolSize || keepAliveTime < 0L) {
            throw new IllegalArgumentException();
        }
        Objects.requireNonNull(unit);
        Objects.requireNonNull(workQueue);
        Objects.requireNonNull(threadFactory);
        Objects.requireNonNull(handler);
        this.corePoolSize = corePoolSize;
        this.maximumPoolSize = maximumPoolSize;
        this.workQueue = workQueue;
        this.keepAliveNanos = unit.toNanos(keepAliveTime);
        this.threadFactory = threadFactory;
        this.handler = handler;
    }

    private final class PoolWorker implements Runnable {
        Thread thread;
        Runnable initialTask;
        volatile boolean busy;

        PoolWorker(Runnable initialTask) {
            this.initialTask = initialTask;
        }

        @Override
        public void run() {
            Runnable task = initialTask;
            initialTask = null;
            boolean abrupt = true;
            try {
                while (task != null || (task = nextTask()) != null) {
                    synchronized (guard) {
                        if (runState >= STOP && !Thread.currentThread().isInterrupted()) {
                            Thread.currentThread().interrupt();
                        }
                        busy = true;
                        activeCount++;
                    }
                    Throwable thrown = null;
                    try {
                        beforeExecute(Thread.currentThread(), task);
                        try {
                            task.run();
                        } catch (Throwable ex) {
                            thrown = ex;
                            throw ex;
                        } finally {
                            afterExecute(task, thrown);
                        }
                    } finally {
                        task = null;
                        synchronized (guard) {
                            busy = false;
                            activeCount--;
                            completedTaskCount++;
                        }
                    }
                }
                abrupt = false;
            } finally {
                onWorkerExit(this, abrupt);
            }
        }
    }

    private boolean spawnWorker(Runnable firstTask, boolean core) {
        PoolWorker w;
        synchronized (guard) {
            if (runState >= STOP) return false;
            if (runState == SHUTDOWN && (firstTask != null || workQueue.isEmpty())) return false;
            int limit = core ? corePoolSize : maximumPoolSize;
            if (workers.size() >= limit) return false;
            w = new PoolWorker(firstTask);
            Thread t = threadFactory.newThread(w);
            if (t == null) return false;
            w.thread = t;
            workers.add(w);
            if (workers.size() > largestPoolSize) largestPoolSize = workers.size();
        }
        w.thread.start();
        return true;
    }

    private Runnable nextTask() {
        boolean timedOut = false;
        while (true) {
            int state;
            int size;
            synchronized (guard) {
                state = runState;
                size = workers.size();
                if (state >= STOP || (state == SHUTDOWN && workQueue.isEmpty())) {
                    return null;
                }
            }
            boolean timed = allowCoreThreadTimeOut || size > corePoolSize;
            if ((size > maximumPoolSize || (timed && timedOut)) && (size > 1 || workQueue.isEmpty())) {
                return null;
            }
            try {
                Runnable r = timed
                        ? workQueue.poll(keepAliveNanos, TimeUnit.NANOSECONDS)
                        : workQueue.take();
                if (r != null) return r;
                timedOut = true;
            } catch (InterruptedException retry) {
                timedOut = false;
            }
        }
    }

    private void onWorkerExit(PoolWorker w, boolean abrupt) {
        boolean replace = false;
        synchronized (guard) {
            workers.remove(w);
            if (runState == RUNNING || (runState == SHUTDOWN && !workQueue.isEmpty())) {
                if (abrupt) {
                    replace = true;
                } else {
                    int min = allowCoreThreadTimeOut ? 0 : corePoolSize;
                    if (min == 0 && !workQueue.isEmpty()) min = 1;
                    if (workers.size() < min) replace = true;
                }
            }
        }
        if (replace) spawnWorker(null, false);
        maybeTerminate();
    }

    private void maybeTerminate() {
        boolean callTerminated = false;
        synchronized (guard) {
            if (runState >= SHUTDOWN && runState != TERMINATED
                    && workers.isEmpty()
                    && (runState >= STOP || workQueue.isEmpty())) {
                runState = TERMINATED;
                callTerminated = true;
                guard.notifyAll();
            }
        }
        if (callTerminated) terminated();
    }

    @Override
    public void execute(Runnable command) {
        Objects.requireNonNull(command);
        synchronized (guard) {
            if (runState != RUNNING) {
                reject(command);
                return;
            }
        }
        if (getPoolSize() < corePoolSize && spawnWorker(command, true)) return;
        boolean queued = false;
        synchronized (guard) {
            if (runState == RUNNING && workQueue.offer(command)) {
                queued = true;
            }
        }
        if (queued) {
            boolean recheckStopped;
            boolean needWorker;
            synchronized (guard) {
                recheckStopped = runState != RUNNING;
                needWorker = !recheckStopped && workers.isEmpty();
            }
            if (recheckStopped && workQueue.remove(command)) {
                reject(command);
            } else if (needWorker) {
                spawnWorker(null, false);
            }
            return;
        }
        if (!spawnWorker(command, false)) {
            reject(command);
        }
    }

    private void reject(Runnable command) {
        handler.rejectedExecution(command, this);
    }

    @Override
    public void shutdown() {
        ArrayList<Thread> idle = new ArrayList<>();
        synchronized (guard) {
            if (runState < SHUTDOWN) runState = SHUTDOWN;
            for (PoolWorker w : workers) {
                if (!w.busy && w.thread != null) idle.add(w.thread);
            }
        }
        for (Thread t : idle) t.interrupt();
        maybeTerminate();
    }

    @Override
    public List<Runnable> shutdownNow() {
        ArrayList<Thread> all = new ArrayList<>();
        ArrayList<Runnable> drained = new ArrayList<>();
        synchronized (guard) {
            if (runState < STOP) runState = STOP;
            for (PoolWorker w : workers) {
                if (w.thread != null) all.add(w.thread);
            }
            workQueue.drainTo(drained);
            while (!workQueue.isEmpty()) {
                Runnable r = workQueue.poll();
                if (r != null) drained.add(r);
            }
        }
        for (Thread t : all) t.interrupt();
        maybeTerminate();
        return drained;
    }

    @Override
    public boolean isShutdown() {
        synchronized (guard) {
            return runState != RUNNING;
        }
    }

    public boolean isTerminating() {
        synchronized (guard) {
            return runState == SHUTDOWN || runState == STOP;
        }
    }

    @Override
    public boolean isTerminated() {
        synchronized (guard) {
            return runState == TERMINATED;
        }
    }

    @Override
    public boolean awaitTermination(long timeout, TimeUnit unit) throws InterruptedException {
        Objects.requireNonNull(unit);
        long deadline = System.nanoTime() + unit.toNanos(timeout);
        synchronized (guard) {
            while (runState != TERMINATED) {
                long left = deadline - System.nanoTime();
                if (left <= 0L) return false;
                long ms = left / 1_000_000L;
                int ns = (int) (left % 1_000_000L);
                guard.wait(ms, ns);
            }
            return true;
        }
    }

    public void setThreadFactory(ThreadFactory threadFactory) {
        Objects.requireNonNull(threadFactory);
        this.threadFactory = threadFactory;
    }

    public ThreadFactory getThreadFactory() {
        return threadFactory;
    }

    public void setRejectedExecutionHandler(RejectedExecutionHandler handler) {
        Objects.requireNonNull(handler);
        this.handler = handler;
    }

    public RejectedExecutionHandler getRejectedExecutionHandler() {
        return handler;
    }

    public void setCorePoolSize(int corePoolSize) {
        if (corePoolSize < 0 || maximumPoolSize < corePoolSize) throw new IllegalArgumentException();
        int delta = corePoolSize - this.corePoolSize;
        this.corePoolSize = corePoolSize;
        if (getPoolSize() > corePoolSize) {
            interruptIdleWorkers();
        } else if (delta > 0) {
            int k = Math.min(delta, workQueue.size());
            while (k-- > 0 && spawnWorker(null, true)) {
                if (workQueue.isEmpty()) break;
            }
        }
    }

    public int getCorePoolSize() {
        return corePoolSize;
    }

    public boolean prestartCoreThread() {
        return getPoolSize() < corePoolSize && spawnWorker(null, true);
    }

    public int prestartAllCoreThreads() {
        int n = 0;
        while (spawnWorker(null, true)) n++;
        return n;
    }

    public boolean allowsCoreThreadTimeOut() {
        return allowCoreThreadTimeOut;
    }

    public void allowCoreThreadTimeOut(boolean value) {
        if (value && keepAliveNanos <= 0L) throw new IllegalArgumentException("Core threads must have nonzero keep alive times");
        if (value != allowCoreThreadTimeOut) {
            allowCoreThreadTimeOut = value;
            if (value) interruptIdleWorkers();
        }
    }

    public void setMaximumPoolSize(int maximumPoolSize) {
        if (maximumPoolSize <= 0 || maximumPoolSize < corePoolSize) throw new IllegalArgumentException();
        this.maximumPoolSize = maximumPoolSize;
        if (getPoolSize() > maximumPoolSize) interruptIdleWorkers();
    }

    public int getMaximumPoolSize() {
        return maximumPoolSize;
    }

    public void setKeepAliveTime(long time, TimeUnit unit) {
        if (time < 0L) throw new IllegalArgumentException();
        if (time == 0L && allowsCoreThreadTimeOut()) {
            throw new IllegalArgumentException("Core threads must have nonzero keep alive times");
        }
        long nanos = unit.toNanos(time);
        long delta = nanos - keepAliveNanos;
        keepAliveNanos = nanos;
        if (delta < 0L) interruptIdleWorkers();
    }

    public long getKeepAliveTime(TimeUnit unit) {
        return unit.convert(keepAliveNanos, TimeUnit.NANOSECONDS);
    }

    public BlockingQueue<Runnable> getQueue() {
        return workQueue;
    }

    public boolean remove(Runnable task) {
        boolean removed = workQueue.remove(task);
        maybeTerminate();
        return removed;
    }

    public void purge() {
        Iterator<Runnable> it = workQueue.iterator();
        while (it.hasNext()) {
            Runnable r = it.next();
            if (r instanceof Future<?> f && f.isCancelled()) it.remove();
        }
        maybeTerminate();
    }

    public int getPoolSize() {
        synchronized (guard) {
            return runState == TERMINATED ? 0 : workers.size();
        }
    }

    public int getActiveCount() {
        synchronized (guard) {
            return activeCount;
        }
    }

    public int getLargestPoolSize() {
        synchronized (guard) {
            return largestPoolSize;
        }
    }

    public long getTaskCount() {
        synchronized (guard) {
            return completedTaskCount + activeCount + workQueue.size();
        }
    }

    public long getCompletedTaskCount() {
        synchronized (guard) {
            return completedTaskCount;
        }
    }

    private void interruptIdleWorkers() {
        ArrayList<Thread> idle = new ArrayList<>();
        synchronized (guard) {
            for (PoolWorker w : workers) {
                if (!w.busy && w.thread != null) idle.add(w.thread);
            }
        }
        for (Thread t : idle) t.interrupt();
    }

    protected void beforeExecute(Thread t, Runnable r) {}

    protected void afterExecute(Runnable r, Throwable t) {}

    protected void terminated() {}

    @Override
    public String toString() {
        int state, poolSize, active;
        long completed;
        synchronized (guard) {
            state = runState;
            poolSize = workers.size();
            active = activeCount;
            completed = completedTaskCount;
        }
        String label = state == RUNNING ? "Running"
                : state == TERMINATED ? "Terminated"
                : "Shutting down";
        return super.toString().concat("[").concat(label)
                .concat(", pool size = ").concat(Integer.toString(poolSize))
                .concat(", active threads = ").concat(Integer.toString(active))
                .concat(", queued tasks = ").concat(Integer.toString(workQueue.size()))
                .concat(", completed tasks = ").concat(Long.toString(completed))
                .concat("]");
    }

    public static class CallerRunsPolicy implements RejectedExecutionHandler {
        public CallerRunsPolicy() {}

        @Override
        public void rejectedExecution(Runnable r, ThreadPoolExecutor e) {
            if (!e.isShutdown()) r.run();
        }
    }

    public static class AbortPolicy implements RejectedExecutionHandler {
        public AbortPolicy() {}

        @Override
        public void rejectedExecution(Runnable r, ThreadPoolExecutor e) {
            throw new RejectedExecutionException("Task ".concat(String.valueOf(r)).concat(" rejected from ").concat(String.valueOf(e)));
        }
    }

    public static class DiscardPolicy implements RejectedExecutionHandler {
        public DiscardPolicy() {}

        @Override
        public void rejectedExecution(Runnable r, ThreadPoolExecutor e) {}
    }

    public static class DiscardOldestPolicy implements RejectedExecutionHandler {
        public DiscardOldestPolicy() {}

        @Override
        public void rejectedExecution(Runnable r, ThreadPoolExecutor e) {
            if (!e.isShutdown()) {
                e.getQueue().poll();
                e.execute(r);
            }
        }
    }
}
