package java.util.concurrent;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * The model of java.util.concurrent.ScheduledThreadPoolExecutor: extends ThreadPoolExecutor and
 * schedules delayed and periodic tasks by due time then FIFO submission order.
 */
public class ScheduledThreadPoolExecutor extends ThreadPoolExecutor implements ScheduledExecutorService {
    private final int size;
    private final ThreadFactory schedFactory;
    /** The tasks that wait, the first due first. */
    private final ArrayList<ScheduledFutureTask<?>> schedQueue = new ArrayList<>();
    private final ArrayList<Thread> schedThreads = new ArrayList<>();
    private long sequencer;
    private int workers;
    private boolean shutdown;
    private boolean stopped;
    private volatile boolean continueExistingPeriodicTasksAfterShutdown;
    private volatile boolean executeExistingDelayedTasksAfterShutdown = true;
    private volatile boolean removeOnCancel;

    public ScheduledThreadPoolExecutor(int corePoolSize) {
        this(corePoolSize, Executors.defaultThreadFactory(), new AbortPolicy());
    }

    public ScheduledThreadPoolExecutor(int corePoolSize, ThreadFactory threadFactory) {
        this(corePoolSize, threadFactory, new AbortPolicy());
    }

    public ScheduledThreadPoolExecutor(int corePoolSize, RejectedExecutionHandler handler) {
        this(corePoolSize, Executors.defaultThreadFactory(), handler);
    }

    public ScheduledThreadPoolExecutor(int corePoolSize, ThreadFactory threadFactory, RejectedExecutionHandler handler) {
        super(corePoolSize, Integer.MAX_VALUE, 10L, TimeUnit.MILLISECONDS,
                new LinkedBlockingQueue<>(), threadFactory, handler);
        this.size = corePoolSize == 0 ? 1 : corePoolSize;
        this.schedFactory = threadFactory;
    }

    /** A task given to it: due at a time of System.nanoTime's, and again after its period. */
    private class ScheduledFutureTask<V> extends FutureTask<V> implements RunnableScheduledFuture<V> {
        private final long sequence = nextSequence();
        private long time;
        /** None (0), from one start to the next, or, below 0, from an end to the next start. */
        private final long period;

        ScheduledFutureTask(Callable<V> callable, long time, long period) {
            super(callable);
            this.time = time;
            this.period = period;
        }

        @Override
        public long getDelay(TimeUnit unit) {
            return unit.convert(time - System.nanoTime(), TimeUnit.NANOSECONDS);
        }

        @Override
        public int compareTo(Delayed other) {
            if (other == this) return 0;
            if (other instanceof ScheduledFutureTask<?> task) {
                long diff = time - task.time;
                return diff < 0 ? -1 : diff > 0 ? 1 : sequence < task.sequence ? -1 : 1;
            }
            return Long.compare(getDelay(TimeUnit.NANOSECONDS), other.getDelay(TimeUnit.NANOSECONDS));
        }

        @Override
        public boolean isPeriodic() {
            return period != 0;
        }

        @Override
        public boolean cancel(boolean mayInterruptIfRunning) {
            boolean cancelled = super.cancel(mayInterruptIfRunning);
            if (cancelled && removeOnCancel) {
                synchronized (ScheduledThreadPoolExecutor.this) {
                    schedQueue.remove(this);
                }
            }
            return cancelled;
        }

        @Override
        public void run() {
            if (refused(this)) {
                cancel(false);
            } else if (period == 0) {
                super.run();
            } else if (runAndReset()) {
                time = period > 0 ? time + period : due(-period);
                again(this);
            }
        }
    }

    private synchronized boolean refused(ScheduledFutureTask<?> task) {
        if (stopped) return true;
        if (!shutdown) return false;
        return task.isPeriodic() ? !continueExistingPeriodicTasksAfterShutdown : !executeExistingDelayedTasksAfterShutdown;
    }

    private synchronized long nextSequence() {
        return sequencer++;
    }

    private static long due(long delay) {
        return System.nanoTime() + (delay < 0 ? 0 : Math.min(delay, Long.MAX_VALUE >> 1));
    }

    private <T extends ScheduledFutureTask<?>> T give(T task) {
        synchronized (this) {
            if (shutdown) {
                getRejectedExecutionHandler().rejectedExecution(task, this);
                return task;
            }
            put(task);
            if (workers < size) {
                workers++;
                Thread thread = schedFactory.newThread(this::work);
                if (thread == null) throw new UnsupportedOperationException("a thread factory that makes no thread isn't modelled (horizon-port-neoforge)");
                schedThreads.add(thread);
                thread.start();
            }
        }
        return task;
    }

    private void again(ScheduledFutureTask<?> task) {
        synchronized (this) {
            if (!stopped && (!shutdown || continueExistingPeriodicTasksAfterShutdown)) {
                put(task);
                return;
            }
        }
        task.cancel(false);
    }

    private void put(ScheduledFutureTask<?> task) {
        int at = schedQueue.size();
        while (at > 0 && task.compareTo(schedQueue.get(at - 1)) < 0) at--;
        schedQueue.add(at, task);
        notifyAll();
    }

    private void work() {
        try {
            ScheduledFutureTask<?> task;
            while ((task = take()) != null) task.run();
        } finally {
            synchronized (this) {
                schedThreads.remove(Thread.currentThread());
                workers--;
                notifyAll();
            }
        }
    }

    private synchronized ScheduledFutureTask<?> take() {
        while (true) {
            if (stopped) return null;
            if (schedQueue.isEmpty()) {
                if (shutdown) return null;
                try {
                    wait();
                } catch (InterruptedException e) {
                    if (stopped) return null;
                }
            } else {
                long left = schedQueue.get(0).time - System.nanoTime();
                if (left <= 0L) return schedQueue.remove(0);
                try {
                    long ms = left / 1_000_000L;
                    int ns = (int) (left % 1_000_000L);
                    wait(ms, ns);
                } catch (InterruptedException e) {
                    if (stopped) return null;
                }
            }
        }
    }

    @Override
    public ScheduledFuture<?> schedule(Runnable command, long delay, TimeUnit unit) {
        Objects.requireNonNull(command);
        Objects.requireNonNull(unit);
        return give(new ScheduledFutureTask<Object>(Executors.callable(command, null), due(unit.toNanos(delay)), 0));
    }

    @Override
    public <V> ScheduledFuture<V> schedule(Callable<V> callable, long delay, TimeUnit unit) {
        Objects.requireNonNull(callable);
        Objects.requireNonNull(unit);
        return give(new ScheduledFutureTask<V>(callable, due(unit.toNanos(delay)), 0));
    }

    @Override
    public ScheduledFuture<?> scheduleAtFixedRate(Runnable command, long initialDelay, long period, TimeUnit unit) {
        Objects.requireNonNull(command);
        Objects.requireNonNull(unit);
        if (period <= 0L) throw new IllegalArgumentException();
        return give(new ScheduledFutureTask<Object>(Executors.callable(command, null), due(unit.toNanos(initialDelay)), unit.toNanos(period)));
    }

    @Override
    public ScheduledFuture<?> scheduleWithFixedDelay(Runnable command, long initialDelay, long delay, TimeUnit unit) {
        Objects.requireNonNull(command);
        Objects.requireNonNull(unit);
        if (delay <= 0L) throw new IllegalArgumentException();
        return give(new ScheduledFutureTask<Object>(Executors.callable(command, null), due(unit.toNanos(initialDelay)), -unit.toNanos(delay)));
    }

    @Override
    public void execute(Runnable command) {
        schedule(command, 0L, TimeUnit.NANOSECONDS);
    }

    @Override
    public <T> Future<T> submit(Callable<T> task) {
        return schedule(task, 0L, TimeUnit.NANOSECONDS);
    }

    @Override
    public <T> Future<T> submit(Runnable task, T result) {
        return schedule(Executors.callable(task, result), 0L, TimeUnit.NANOSECONDS);
    }

    @Override
    public Future<?> submit(Runnable task) {
        return schedule(task, 0L, TimeUnit.NANOSECONDS);
    }

    public void setContinueExistingPeriodicTasksAfterShutdownPolicy(boolean value) {
        continueExistingPeriodicTasksAfterShutdown = value;
    }

    public boolean getContinueExistingPeriodicTasksAfterShutdownPolicy() {
        return continueExistingPeriodicTasksAfterShutdown;
    }

    public void setExecuteExistingDelayedTasksAfterShutdownPolicy(boolean value) {
        executeExistingDelayedTasksAfterShutdown = value;
    }

    public boolean getExecuteExistingDelayedTasksAfterShutdownPolicy() {
        return executeExistingDelayedTasksAfterShutdown;
    }

    public void setRemoveOnCancelPolicy(boolean value) {
        removeOnCancel = value;
    }

    public boolean getRemoveOnCancelPolicy() {
        return removeOnCancel;
    }

    @Override
    public void shutdown() {
        List<ScheduledFutureTask<?>> gone = new ArrayList<>();
        synchronized (this) {
            shutdown = true;
            for (ScheduledFutureTask<?> task : List.copyOf(schedQueue)) {
                boolean keep = task.isPeriodic()
                        ? continueExistingPeriodicTasksAfterShutdown
                        : executeExistingDelayedTasksAfterShutdown;
                if (keep && !task.isCancelled()) continue;
                schedQueue.remove(task);
                gone.add(task);
            }
            notifyAll();
        }
        for (ScheduledFutureTask<?> task : gone) task.cancel(false);
    }

    @Override
    public List<Runnable> shutdownNow() {
        List<Runnable> left;
        List<Thread> toInterrupt;
        synchronized (this) {
            shutdown = true;
            stopped = true;
            left = new ArrayList<>(schedQueue);
            schedQueue.clear();
            toInterrupt = new ArrayList<>(schedThreads);
            notifyAll();
        }
        for (Thread t : toInterrupt) t.interrupt();
        return left;
    }

    @Override
    public synchronized boolean isShutdown() {
        return shutdown;
    }

    @Override
    public synchronized boolean isTerminated() {
        return shutdown && workers == 0;
    }

    @Override
    public synchronized boolean awaitTermination(long timeout, TimeUnit unit) throws InterruptedException {
        Objects.requireNonNull(unit);
        long end = System.nanoTime() + unit.toNanos(timeout);
        while (!(shutdown && workers == 0)) {
            long left = end - System.nanoTime();
            if (left <= 0L) return false;
            long ms = left / 1_000_000L;
            int ns = (int) (left % 1_000_000L);
            wait(ms, ns);
        }
        return true;
    }
}
