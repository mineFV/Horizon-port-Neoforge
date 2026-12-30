package java.util;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * The model of java.util.Timer: single background worker thread draining a min-heap of
 * TimerTasks ordered by dueTime.
 */
public class Timer {
    private static final AtomicInteger seq = new AtomicInteger();

    private final PriorityQueue<TimerTask> heap = new PriorityQueue<>(
            16, (a, b) -> Long.compare(a.dueTime, b.dueTime));
    private boolean stopped;
    private final Thread worker;

    public Timer() {
        this("Timer-" + seq.getAndIncrement());
    }

    public Timer(boolean isDaemon) {
        this("Timer-" + seq.getAndIncrement(), isDaemon);
    }

    public Timer(String name) {
        this(name, false);
    }

    public Timer(String name, boolean isDaemon) {
        Objects.requireNonNull(name, "name");
        this.worker = new Thread(this::pumpLoop, name);
        this.worker.setDaemon(isDaemon);
        this.worker.start();
    }

    public void schedule(TimerTask task, long delay) {
        if (delay < 0) throw new IllegalArgumentException("Negative delay.");
        enqueue(task, System.currentTimeMillis() + delay, 0L);
    }

    public void schedule(TimerTask task, Date time) {
        enqueue(task, time.getTime(), 0L);
    }

    public void schedule(TimerTask task, long delay, long period) {
        if (delay < 0) throw new IllegalArgumentException("Negative delay.");
        if (period <= 0) throw new IllegalArgumentException("Non-positive period.");
        enqueue(task, System.currentTimeMillis() + delay, -period);
    }

    public void schedule(TimerTask task, Date firstTime, long period) {
        if (period <= 0) throw new IllegalArgumentException("Non-positive period.");
        enqueue(task, firstTime.getTime(), -period);
    }

    public void scheduleAtFixedRate(TimerTask task, long delay, long period) {
        if (delay < 0) throw new IllegalArgumentException("Negative delay.");
        if (period <= 0) throw new IllegalArgumentException("Non-positive period.");
        enqueue(task, System.currentTimeMillis() + delay, period);
    }

    public void scheduleAtFixedRate(TimerTask task, Date firstTime, long period) {
        if (period <= 0) throw new IllegalArgumentException("Non-positive period.");
        enqueue(task, firstTime.getTime(), period);
    }

    private void enqueue(TimerTask task, long when, long interval) {
        if (when < 0) throw new IllegalArgumentException("Illegal execution time.");
        Objects.requireNonNull(task, "task");
        synchronized (heap) {
            if (stopped) throw new IllegalStateException("Timer already cancelled.");
            synchronized (task.gate) {
                if (task.phase != TimerTask.FRESH) {
                    throw new IllegalStateException("Task already scheduled or cancelled");
                }
                task.dueTime = when;
                task.interval = interval;
                task.phase = TimerTask.QUEUED;
            }
            heap.add(task);
            if (heap.peek() == task) {
                heap.notify();
            }
        }
    }

    public void cancel() {
        synchronized (heap) {
            stopped = true;
            heap.clear();
            heap.notify();
        }
    }

    public int purge() {
        int removed = 0;
        synchronized (heap) {
            Iterator<TimerTask> it = heap.iterator();
            while (it.hasNext()) {
                TimerTask t = it.next();
                if (t.phase == TimerTask.ABORTED) {
                    it.remove();
                    removed++;
                }
            }
        }
        return removed;
    }

    private void pumpLoop() {
        try {
            while (true) {
                TimerTask ready = null;
                synchronized (heap) {
                    while (heap.isEmpty() && !stopped) {
                        try {
                            heap.wait();
                        } catch (InterruptedException ignored) {}
                    }
                    if (heap.isEmpty()) break;
                    TimerTask top = heap.peek();
                    long waitMs;
                    synchronized (top.gate) {
                        if (top.phase == TimerTask.ABORTED) {
                            heap.poll();
                            continue;
                        }
                        long now = System.currentTimeMillis();
                        waitMs = top.dueTime - now;
                        if (waitMs <= 0L) {
                            heap.poll();
                            if (top.interval == 0L) {
                                top.phase = TimerTask.DONE;
                            } else {
                                top.dueTime = top.interval < 0L ? now - top.interval : top.dueTime + top.interval;
                                heap.add(top);
                            }
                            ready = top;
                        }
                    }
                    if (ready == null) {
                        try {
                            heap.wait(waitMs);
                        } catch (InterruptedException ignored) {}
                        continue;
                    }
                }
                ready.run();
            }
        } finally {
            synchronized (heap) {
                stopped = true;
                heap.clear();
            }
        }
    }
}
