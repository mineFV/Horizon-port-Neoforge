package java.util.concurrent;

import java.util.ArrayList;
import java.util.List;

/**
 * The model of java.util.concurrent.ScheduledThreadPoolExecutor: tasks run once they are due, by the time they are due
 * at, then in the order they were given; again and again for a periodic one, until it fails or is cancelled. A thread
 * starts for each task given while there are fewer than the pool's size. Once shut down, the delayed tasks still run
 * and the periodic ones are cancelled (the JDK's policies unless changed, which isn't modelled). Not modelled: what its
 * superclass ThreadPoolExecutor adds, interrupts (shutdownNow's among them).
 */
public class ScheduledThreadPoolExecutor implements ScheduledExecutorService {
    private final int size;
    private final ThreadFactory factory;
    /** The tasks that wait, the first due first. */
    private final ArrayList<ScheduledFutureTask<?>> queue = new ArrayList<>();
    private long sequencer;
    private int workers;
    private boolean shutdown;
    private boolean stopped;

    public ScheduledThreadPoolExecutor(int corePoolSize) {
        this(corePoolSize, Executors.defaultThreadFactory());
    }

    public ScheduledThreadPoolExecutor(int corePoolSize, ThreadFactory threadFactory) {
        if (corePoolSize < 0) throw new IllegalArgumentException();
        if (threadFactory == null) throw new NullPointerException();
        this.size = corePoolSize == 0 ? 1 : corePoolSize;
        this.factory = threadFactory;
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

        public long getDelay(TimeUnit unit) {
            return unit.convert(time - System.nanoTime(), TimeUnit.NANOSECONDS);
        }

        public int compareTo(Delayed other) {
            if (other == this) return 0;
            if (other instanceof ScheduledFutureTask<?> task) {
                long diff = time - task.time;
                return diff < 0 ? -1 : diff > 0 ? 1 : sequence < task.sequence ? -1 : 1;
            }
            return Long.compare(getDelay(TimeUnit.NANOSECONDS), other.getDelay(TimeUnit.NANOSECONDS));
        }

        public boolean isPeriodic() {
            return period != 0;
        }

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

    /** Whether a task that is due isn't to be run: a periodic one once shut down, any once shut down at once. */
    private synchronized boolean refused(ScheduledFutureTask<?> task) {
        return stopped || shutdown && task.isPeriodic();
    }

    private synchronized long nextSequence() {
        return sequencer++;
    }

    /** When a delay in nanoseconds ends, no further than half of what a long holds, so that two can be compared. */
    private static long due(long delay) {
        return System.nanoTime() + (delay < 0 ? 0 : Math.min(delay, Long.MAX_VALUE >> 1));
    }

    private <T extends ScheduledFutureTask<?>> T give(T task) {
        synchronized (this) {
            if (shutdown) throw new RejectedExecutionException("Task ".concat(String.valueOf(task)).concat(" rejected from ").concat(String.valueOf(this)));
            put(task);
            if (workers < size) {
                workers++;
                Thread thread = factory.newThread(this::work);
                if (thread == null) throw new UnsupportedOperationException("a thread factory that makes no thread isn't modelled (horizon-port-neoforge)");
                thread.start();
            }
        }
        return task;
    }

    /** A periodic task that ran waits again, unless the pool was shut down meanwhile. */
    private void again(ScheduledFutureTask<?> task) {
        synchronized (this) {
            if (!shutdown) {
                put(task);
                return;
            }
        }
        task.cancel(false);
    }

    private void put(ScheduledFutureTask<?> task) {
        int at = queue.size();
        while (at > 0 && task.compareTo(queue.get(at - 1)) < 0) at--;
        queue.add(at, task);
        notifyAll();
    }

    private void work() {
        ScheduledFutureTask<?> task;
        while ((task = take()) != null) task.run();
        synchronized (this) {
            workers--;
            notifyAll();
        }
    }

    /** The next task, once it is due; null once shut down with none left. */
    private synchronized ScheduledFutureTask<?> take() {
        while (true) {
            try {
                if (queue.isEmpty()) {
                    if (shutdown) return null;
                    wait();
                } else {
                    long left = queue.get(0).time - System.nanoTime();
                    if (left <= 0) return queue.remove(0);
                    wait((left + 999_999L) / 1_000_000L);
                }
            } catch (InterruptedException e) {
                throw new UnsupportedOperationException("interrupts aren't modelled (horizon-port-neoforge)");
            }
        }
    }

    public ScheduledFuture<?> schedule(Runnable command, long delay, TimeUnit unit) {
        if (command == null || unit == null) throw new NullPointerException();
        return give(new ScheduledFutureTask<Object>(Executors.callable(command, null), due(unit.toNanos(delay)), 0));
    }

    public <V> ScheduledFuture<V> schedule(Callable<V> callable, long delay, TimeUnit unit) {
        if (callable == null || unit == null) throw new NullPointerException();
        return give(new ScheduledFutureTask<V>(callable, due(unit.toNanos(delay)), 0));
    }

    public ScheduledFuture<?> scheduleAtFixedRate(Runnable command, long initialDelay, long period, TimeUnit unit) {
        if (command == null || unit == null) throw new NullPointerException();
        if (period <= 0) throw new IllegalArgumentException();
        return give(new ScheduledFutureTask<Object>(Executors.callable(command, null), due(unit.toNanos(initialDelay)), unit.toNanos(period)));
    }

    public ScheduledFuture<?> scheduleWithFixedDelay(Runnable command, long initialDelay, long delay, TimeUnit unit) {
        if (command == null || unit == null) throw new NullPointerException();
        if (delay <= 0) throw new IllegalArgumentException();
        return give(new ScheduledFutureTask<Object>(Executors.callable(command, null), due(unit.toNanos(initialDelay)), -unit.toNanos(delay)));
    }

    public void execute(Runnable command) {
        schedule(command, 0, TimeUnit.NANOSECONDS);
    }

    public <T> Future<T> submit(Callable<T> task) {
        return schedule(task, 0, TimeUnit.NANOSECONDS);
    }

    public <T> Future<T> submit(Runnable task, T result) {
        return schedule(Executors.callable(task, result), 0, TimeUnit.NANOSECONDS);
    }

    public Future<?> submit(Runnable task) {
        return schedule(task, 0, TimeUnit.NANOSECONDS);
    }

    /** The delayed tasks that aren't cancelled stay to be run; the others go, the periodic ones cancelled. */
    public void shutdown() {
        List<ScheduledFutureTask<?>> gone = new ArrayList<>();
        synchronized (this) {
            shutdown = true;
            for (ScheduledFutureTask<?> task : List.copyOf(queue)) {
                if (!task.isPeriodic() && !task.isCancelled()) continue;
                queue.remove(task);
                gone.add(task);
            }
            notifyAll();
        }
        for (ScheduledFutureTask<?> task : gone) task.cancel(false);
    }

    /** The tasks that never ran, let go, not cancelled; one that runs goes on (interrupts aren't modelled). */
    public synchronized List<Runnable> shutdownNow() {
        shutdown = true;
        stopped = true;
        List<Runnable> left = new ArrayList<>(queue);
        queue.clear();
        notifyAll();
        return left;
    }

    public synchronized boolean isShutdown() {
        return shutdown;
    }

    public synchronized boolean isTerminated() {
        return shutdown && workers == 0;
    }

    public synchronized boolean awaitTermination(long timeout, TimeUnit unit) throws InterruptedException {
        long end = System.nanoTime() + unit.toNanos(timeout);
        while (!(shutdown && workers == 0)) {
            long left = end - System.nanoTime();
            if (left <= 0) return false;
            wait((left + 999_999L) / 1_000_000L);
        }
        return true;
    }
}
