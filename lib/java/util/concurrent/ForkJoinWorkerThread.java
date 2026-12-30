package java.util.concurrent;

import java.util.ArrayDeque;

/**
 * The model of java.util.concurrent.ForkJoinWorkerThread: a worker thread owned by a ForkJoinPool
 * with a local work deque supporting LIFO/FIFO local popping and work stealing from the other end.
 */
public class ForkJoinWorkerThread extends Thread {
    private final ForkJoinPool pool;
    private final int index;
    private final Object dequeLock = new Object();
    private final ArrayDeque<ForkJoinTask<?>> localDeque = new ArrayDeque<>();

    protected ForkJoinWorkerThread(ForkJoinPool pool) {
        super("ForkJoinPool-worker");
        if (pool == null) throw new NullPointerException();
        this.pool = pool;
        this.index = pool.registerWorker(this);
        setName(pool.workerName(this.index));
        setDaemon(true);
    }

    public ForkJoinPool getPool() {
        return pool;
    }

    public int getPoolIndex() {
        return index;
    }

    protected void onStart() {}

    protected void onTermination(Throwable exception) {}

    final void pushLocal(ForkJoinTask<?> task) {
        synchronized (dequeLock) {
            localDeque.addLast(task);
        }
        pool.signalWork();
    }

    final boolean unpushLocal(ForkJoinTask<?> task) {
        synchronized (dequeLock) {
            if (!localDeque.isEmpty() && localDeque.peekLast() == task) {
                localDeque.pollLast();
                return true;
            }
            return false;
        }
    }

    final ForkJoinTask<?> peekLocal() {
        synchronized (dequeLock) {
            return pool.getAsyncMode() ? localDeque.peekFirst() : localDeque.peekLast();
        }
    }

    final ForkJoinTask<?> pollLocal() {
        synchronized (dequeLock) {
            return pool.getAsyncMode() ? localDeque.pollFirst() : localDeque.pollLast();
        }
    }

    final ForkJoinTask<?> stealTask() {
        synchronized (dequeLock) {
            return localDeque.pollFirst();
        }
    }

    final int localSize() {
        synchronized (dequeLock) {
            return localDeque.size();
        }
    }

    final ForkJoinTask<?> pollAnyTask() {
        ForkJoinTask<?> t = pollLocal();
        if (t != null) return t;
        return pool.stealOrSubmit(this);
    }

    final boolean helpOneTask() {
        ForkJoinTask<?> t = pollAnyTask();
        if (t == null) return false;
        t.runOnce();
        return true;
    }

    @Override
    public void run() {
        Throwable exception = null;
        try {
            onStart();
            pool.runWorkerLoop(this);
        } catch (Throwable ex) {
            exception = ex;
        } finally {
            try {
                onTermination(exception);
            } catch (Throwable ex) {
                if (exception == null) exception = ex;
            } finally {
                pool.deregisterWorker(this, exception);
            }
        }
    }
}
