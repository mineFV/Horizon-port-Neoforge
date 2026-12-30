package java.util.concurrent;

import java.util.Objects;

/**
 * The model of java.util.concurrent.ExecutorCompletionService: wraps submitted tasks so that each
 * completed future is placed onto a BlockingQueue as it finishes.
 */
public class ExecutorCompletionService<V> implements CompletionService<V> {
    private final Executor executor;
    private final AbstractExecutorService aes;
    private final BlockingQueue<Future<V>> completed;

    private final class QueuedFuture extends FutureTask<Void> {
        private final Future<V> task;

        QueuedFuture(RunnableFuture<V> task) {
            super(task, null);
            this.task = task;
        }

        @Override
        protected void done() {
            completed.add(task);
        }
    }

    public ExecutorCompletionService(Executor executor) {
        this(executor, new LinkedBlockingQueue<>());
    }

    public ExecutorCompletionService(Executor executor, BlockingQueue<Future<V>> completionQueue) {
        Objects.requireNonNull(executor);
        Objects.requireNonNull(completionQueue);
        this.executor = executor;
        this.aes = (executor instanceof AbstractExecutorService a) ? a : null;
        this.completed = completionQueue;
    }

    private RunnableFuture<V> makeTask(Callable<V> task) {
        return aes == null ? new FutureTask<>(task) : aes.newTaskFor(task);
    }

    private RunnableFuture<V> makeTask(Runnable task, V result) {
        return aes == null ? new FutureTask<>(task, result) : aes.newTaskFor(task, result);
    }

    @Override
    public Future<V> submit(Callable<V> task) {
        Objects.requireNonNull(task);
        RunnableFuture<V> f = makeTask(task);
        executor.execute(new QueuedFuture(f));
        return f;
    }

    @Override
    public Future<V> submit(Runnable task, V result) {
        Objects.requireNonNull(task);
        RunnableFuture<V> f = makeTask(task, result);
        executor.execute(new QueuedFuture(f));
        return f;
    }

    @Override
    public Future<V> take() throws InterruptedException {
        return completed.take();
    }

    @Override
    public Future<V> poll() {
        return completed.poll();
    }

    @Override
    public Future<V> poll(long timeout, TimeUnit unit) throws InterruptedException {
        return completed.poll(timeout, unit);
    }
}
