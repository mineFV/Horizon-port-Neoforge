package java.util.concurrent;

import java.util.ArrayDeque;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * The model of java.util.concurrent.CompletableFuture.
 * Uses a per-future monitor guarding its outcome and LIFO listener chain, and an iterative work deque to run
 * triggered cascades without recursion: a completing future runs its own dependents LIFO, while each newly-completed
 * dependent splices its listeners onto the front of the work deque in FIFO order (matching the JDK's exact single-thread
 * completion order). Async stages run on dedicated threads by default, or on the caller-provided Executor.
 */
public class CompletableFuture<T> implements Future<T>, CompletionStage<T> {
    private static final Object NULL_SENTINEL = new Object();

    private static final class FailureBox {
        final Throwable error;

        FailureBox(Throwable error) {
            this.error = error;
        }
    }

    /** A dependent action waiting on one or two upstream futures. */
    private static final class Listener {
        final Runnable task;
        volatile boolean fired;
        Listener below;

        Listener(Runnable task) {
            this.task = task;
        }
    }

    private static final Executor THREAD_PER_TASK = command -> {
        Objects.requireNonNull(command);
        Thread t = new Thread(command);
        t.start();
    };

    private static ScheduledThreadPoolExecutor timerPool;

    private static synchronized ScheduledThreadPoolExecutor sharedTimer() {
        if (timerPool == null) {
            timerPool = new ScheduledThreadPoolExecutor(1, r -> {
                Thread t = new Thread(r, "CompletableFutureDelayScheduler");
                t.setDaemon(true);
                return t;
            });
        }
        return timerPool;
    }

    /** Thread-local active cascade deque so nested completions splice onto the front instead of recursing. */
    private static final ThreadLocal<ArrayDeque<Listener>> ACTIVE_CASCADE = new ThreadLocal<>();

    private Object outcome;
    private Listener topListener;

    public CompletableFuture() {}

    private CompletableFuture(Object initialOutcome) {
        this.outcome = initialOutcome;
    }

    private static Object packValue(Object val) {
        return val == null ? NULL_SENTINEL : val;
    }

    private static Object packFailure(Throwable ex) {
        return new FailureBox(Objects.requireNonNull(ex));
    }

    private static Object packStageFailure(Throwable ex) {
        return new FailureBox(ex instanceof CompletionException ? ex : new CompletionException(ex));
    }

    @SuppressWarnings("unchecked")
    private static <E> E unpackValue(Object raw) {
        return raw == NULL_SENTINEL ? null : (E) raw;
    }

    private static Throwable unwrapCompletion(Throwable ex) {
        if (ex instanceof CompletionException && ex.getCause() != null) {
            return ex.getCause();
        }
        return ex;
    }

    private boolean finishWith(Object raw) {
        Listener drained;
        synchronized (this) {
            if (outcome != null) return false;
            outcome = raw;
            drained = topListener;
            topListener = null;
            notifyAll();
        }
        if (drained != null) dispatchListeners(drained);
        return true;
    }

    private void dispatchListeners(Listener stackHead) {
        ArrayDeque<Listener> existing = ACTIVE_CASCADE.get();
        if (existing != null) {
            // Splice child's LIFO stack onto the front of the active deque, which reverses it into FIFO order.
            for (Listener cur = stackHead; cur != null; ) {
                Listener next = cur.below;
                cur.below = null;
                existing.addFirst(cur);
                cur = next;
            }
            return;
        }
        ArrayDeque<Listener> queue = new ArrayDeque<>();
        for (Listener cur = stackHead; cur != null; ) {
            Listener next = cur.below;
            cur.below = null;
            queue.addLast(cur);
            cur = next;
        }
        ACTIVE_CASCADE.set(queue);
        try {
            while (!queue.isEmpty()) {
                Listener item = queue.pollFirst();
                item.task.run();
            }
        } finally {
            ACTIVE_CASCADE.remove();
        }
    }

    private void registerListener(Listener listener) {
        boolean ready;
        synchronized (this) {
            ready = (outcome != null);
            if (!ready) {
                listener.below = topListener;
                topListener = listener;
            }
        }
        if (ready) {
            listener.task.run();
        }
    }

    private Object currentOutcome() {
        synchronized (this) {
            return outcome;
        }
    }

    private Object awaitOutcome() throws InterruptedException {
        synchronized (this) {
            while (outcome == null) {
                wait();
            }
            return outcome;
        }
    }

    private Object awaitOutcomeTimed(long nanos) throws InterruptedException, TimeoutException {
        long deadline = System.nanoTime() + nanos;
        synchronized (this) {
            while (outcome == null) {
                long remaining = deadline - System.nanoTime();
                if (remaining <= 0L) throw new TimeoutException();
                long millis = remaining / 1_000_000L;
                int subNanos = (int) (remaining % 1_000_000L);
                if (millis == 0 && subNanos > 0) millis = 1;
                wait(millis);
            }
            return outcome;
        }
    }

    // ---- Factories ----

    public static <U> CompletableFuture<U> supplyAsync(Supplier<U> supplier) {
        return supplyAsync(supplier, THREAD_PER_TASK);
    }

    public static <U> CompletableFuture<U> supplyAsync(Supplier<U> supplier, Executor executor) {
        Objects.requireNonNull(supplier);
        Objects.requireNonNull(executor);
        CompletableFuture<U> target = new CompletableFuture<>();
        executor.execute(() -> {
            try {
                target.finishWith(packValue(supplier.get()));
            } catch (Throwable ex) {
                target.finishWith(packStageFailure(ex));
            }
        });
        return target;
    }

    public static CompletableFuture<Void> runAsync(Runnable runnable) {
        return runAsync(runnable, THREAD_PER_TASK);
    }

    public static CompletableFuture<Void> runAsync(Runnable runnable, Executor executor) {
        Objects.requireNonNull(runnable);
        Objects.requireNonNull(executor);
        CompletableFuture<Void> target = new CompletableFuture<>();
        executor.execute(() -> {
            try {
                runnable.run();
                target.finishWith(NULL_SENTINEL);
            } catch (Throwable ex) {
                target.finishWith(packStageFailure(ex));
            }
        });
        return target;
    }

    public static <U> CompletableFuture<U> completedFuture(U value) {
        return new CompletableFuture<>(packValue(value));
    }

    public static <U> CompletionStage<U> completedStage(U value) {
        return new CompletableFuture<>(packValue(value));
    }

    public static <U> CompletableFuture<U> failedFuture(Throwable ex) {
        Objects.requireNonNull(ex);
        return new CompletableFuture<>(packFailure(ex));
    }

    public static <U> CompletionStage<U> failedStage(Throwable ex) {
        Objects.requireNonNull(ex);
        return new CompletableFuture<>(packFailure(ex));
    }

    // ---- Inspection & Blocking ----

    @Override
    public boolean isDone() {
        return currentOutcome() != null;
    }

    @Override
    public boolean isCancelled() {
        Object raw = currentOutcome();
        return raw instanceof FailureBox fb && fb.error instanceof CancellationException;
    }

    public boolean isCompletedExceptionally() {
        return currentOutcome() instanceof FailureBox;
    }

    @Override
    public State state() {
        Object raw = currentOutcome();
        if (raw == null) return State.RUNNING;
        if (raw instanceof FailureBox fb) {
            return fb.error instanceof CancellationException ? State.CANCELLED : State.FAILED;
        }
        return State.SUCCESS;
    }

    @Override
    public T get() throws InterruptedException, ExecutionException {
        return reportForGet(awaitOutcome());
    }

    @Override
    public T get(long timeout, TimeUnit unit) throws InterruptedException, ExecutionException, TimeoutException {
        Objects.requireNonNull(unit);
        Object raw = currentOutcome();
        if (raw != null) return reportForGet(raw);
        if (timeout <= 0L) throw new TimeoutException();
        return reportForGet(awaitOutcomeTimed(unit.toNanos(timeout)));
    }

    private T reportForGet(Object raw) throws ExecutionException {
        if (raw instanceof FailureBox fb) {
            Throwable ex = fb.error;
            if (ex instanceof CancellationException ce) throw ce;
            throw new ExecutionException(unwrapCompletion(ex));
        }
        return unpackValue(raw);
    }

    public T join() {
        Object raw;
        synchronized (this) {
            while (outcome == null) {
                try {
                    wait();
                } catch (InterruptedException ignored) {
                    // join() does not declare InterruptedException; continue waiting until completed.
                }
            }
            raw = outcome;
        }
        return reportForJoin(raw);
    }

    private T reportForJoin(Object raw) {
        if (raw instanceof FailureBox fb) {
            Throwable ex = fb.error;
            if (ex instanceof CancellationException ce) throw ce;
            if (ex instanceof CompletionException ce) throw ce;
            throw new CompletionException(ex);
        }
        return unpackValue(raw);
    }

    public T getNow(T valueIfAbsent) {
        Object raw = currentOutcome();
        return raw == null ? valueIfAbsent : reportForJoin(raw);
    }

    @Override
    public T resultNow() {
        Object raw = currentOutcome();
        if (raw == null || raw instanceof FailureBox) throw new IllegalStateException();
        return unpackValue(raw);
    }

    @Override
    public Throwable exceptionNow() {
        Object raw = currentOutcome();
        if (!(raw instanceof FailureBox fb) || fb.error instanceof CancellationException) {
            throw new IllegalStateException();
        }
        return unwrapCompletion(fb.error);
    }

    // ---- Completion & Obtrusion ----

    public boolean complete(T value) {
        return finishWith(packValue(value));
    }

    public boolean completeExceptionally(Throwable ex) {
        Objects.requireNonNull(ex);
        return finishWith(packFailure(ex));
    }

    @Override
    public boolean cancel(boolean mayInterruptIfRunning) {
        return finishWith(packFailure(new CancellationException())) || isCancelled();
    }

    public void obtrudeValue(T value) {
        Listener drained;
        synchronized (this) {
            outcome = packValue(value);
            drained = topListener;
            topListener = null;
            notifyAll();
        }
        if (drained != null) dispatchListeners(drained);
    }

    public void obtrudeException(Throwable ex) {
        Objects.requireNonNull(ex);
        Listener drained;
        synchronized (this) {
            outcome = packFailure(ex);
            drained = topListener;
            topListener = null;
            notifyAll();
        }
        if (drained != null) dispatchListeners(drained);
    }

    public int getNumberOfDependents() {
        int count = 0;
        synchronized (this) {
            for (Listener cur = topListener; cur != null; cur = cur.below) {
                if (!cur.fired) count++;
            }
        }
        return count;
    }

    @Override
    public String toString() {
        Object raw = currentOutcome();
        String status;
        if (raw == null) {
            int deps = getNumberOfDependents();
            status = deps == 0
                    ? "[Not completed]"
                    : "[Not completed, ".concat(Integer.toString(deps)).concat(" dependents]");
        } else if (raw instanceof FailureBox fb) {
            status = "[Completed exceptionally: ".concat(String.valueOf(fb.error)).concat("]");
        } else {
            status = "[Completed normally]";
        }
        return super.toString().concat(status);
    }

    public <U> CompletableFuture<U> newIncompleteFuture() {
        return new CompletableFuture<>();
    }

    public Executor defaultExecutor() {
        return THREAD_PER_TASK;
    }

    public CompletableFuture<T> copy() {
        CompletableFuture<T> dst = newIncompleteFuture();
        registerListener(new Listener(() -> {
            Object raw = currentOutcome();
            if (raw instanceof FailureBox fb) dst.finishWith(packStageFailure(fb.error));
            else dst.finishWith(raw);
        }));
        return dst;
    }

    public CompletionStage<T> minimalCompletionStage() {
        CompletableFuture<T> dst = new MinimalStage<>();
        registerListener(new Listener(() -> {
            Object raw = currentOutcome();
            if (raw instanceof FailureBox fb) dst.finishWith(packStageFailure(fb.error));
            else dst.finishWith(raw);
        }));
        return dst;
    }

    private static final class MinimalStage<T> extends CompletableFuture<T> {
        @Override public CompletableFuture<T> toCompletableFuture() { return copy(); }
        @Override public T get() { throw new UnsupportedOperationException(); }
        @Override public T get(long timeout, TimeUnit unit) { throw new UnsupportedOperationException(); }
        @Override public T getNow(T valueIfAbsent) { throw new UnsupportedOperationException(); }
        @Override public T join() { throw new UnsupportedOperationException(); }
        @Override public boolean isDone() { throw new UnsupportedOperationException(); }
        @Override public boolean isCancelled() { throw new UnsupportedOperationException(); }
        @Override public boolean isCompletedExceptionally() { throw new UnsupportedOperationException(); }
        @Override public boolean cancel(boolean mayInterruptIfRunning) { throw new UnsupportedOperationException(); }
        @Override public boolean complete(T value) { throw new UnsupportedOperationException(); }
        @Override public boolean completeExceptionally(Throwable ex) { throw new UnsupportedOperationException(); }
        @Override public void obtrudeValue(T value) { throw new UnsupportedOperationException(); }
        @Override public void obtrudeException(Throwable ex) { throw new UnsupportedOperationException(); }
        @Override public int getNumberOfDependents() { throw new UnsupportedOperationException(); }
        @Override public CompletableFuture<T> completeAsync(Supplier<? extends T> s, Executor e) { throw new UnsupportedOperationException(); }
        @Override public CompletableFuture<T> completeAsync(Supplier<? extends T> s) { throw new UnsupportedOperationException(); }
        @Override public CompletableFuture<T> orTimeout(long t, TimeUnit u) { throw new UnsupportedOperationException(); }
        @Override public CompletableFuture<T> completeOnTimeout(T v, long t, TimeUnit u) { throw new UnsupportedOperationException(); }
        @Override public T resultNow() { throw new UnsupportedOperationException(); }
        @Override public Throwable exceptionNow() { throw new UnsupportedOperationException(); }
        @Override public State state() { throw new UnsupportedOperationException(); }
    }

    public CompletableFuture<T> completeAsync(Supplier<? extends T> supplier, Executor executor) {
        Objects.requireNonNull(supplier);
        Objects.requireNonNull(executor);
        executor.execute(() -> {
            try {
                finishWith(packValue(supplier.get()));
            } catch (Throwable ex) {
                finishWith(packStageFailure(ex));
            }
        });
        return this;
    }

    public CompletableFuture<T> completeAsync(Supplier<? extends T> supplier) {
        return completeAsync(supplier, defaultExecutor());
    }

    public CompletableFuture<T> orTimeout(long timeout, TimeUnit unit) {
        Objects.requireNonNull(unit);
        if (!isDone()) {
            sharedTimer().schedule(() -> {
                if (!isDone()) completeExceptionally(new TimeoutException());
            }, timeout, unit);
        }
        return this;
    }

    public CompletableFuture<T> completeOnTimeout(T value, long timeout, TimeUnit unit) {
        Objects.requireNonNull(unit);
        if (!isDone()) {
            sharedTimer().schedule(() -> {
                if (!isDone()) complete(value);
            }, timeout, unit);
        }
        return this;
    }

    public static Executor delayedExecutor(long delay, TimeUnit unit, Executor executor) {
        Objects.requireNonNull(unit);
        Objects.requireNonNull(executor);
        return command -> {
            Objects.requireNonNull(command);
            sharedTimer().schedule(() -> executor.execute(command), delay, unit);
        };
    }

    public static Executor delayedExecutor(long delay, TimeUnit unit) {
        return delayedExecutor(delay, unit, THREAD_PER_TASK);
    }

    @Override
    public CompletableFuture<T> toCompletableFuture() {
        return this;
    }

    // ---- Helper to dispatch work synchronously or via an executor ----

    private static void runMaybeAsync(Executor exec, Runnable work) {
        if (exec == null) work.run();
        else exec.execute(work);
    }

    // ---- Unary stages ----

    @Override
    public <U> CompletableFuture<U> thenApply(Function<? super T, ? extends U> fn) {
        return stageApply(null, fn);
    }

    @Override
    public <U> CompletableFuture<U> thenApplyAsync(Function<? super T, ? extends U> fn) {
        return stageApply(defaultExecutor(), fn);
    }

    @Override
    public <U> CompletableFuture<U> thenApplyAsync(Function<? super T, ? extends U> fn, Executor executor) {
        return stageApply(Objects.requireNonNull(executor), fn);
    }

    private <U> CompletableFuture<U> stageApply(Executor exec, Function<? super T, ? extends U> fn) {
        Objects.requireNonNull(fn);
        CompletableFuture<U> dst = newIncompleteFuture();
        registerListener(new Listener(() -> {
            if (dst.isDone()) return;
            Object raw = currentOutcome();
            if (raw instanceof FailureBox fb) {
                dst.finishWith(packStageFailure(fb.error));
                return;
            }
            T val = unpackValue(raw);
            runMaybeAsync(exec, () -> {
                if (dst.isDone()) return;
                try {
                    dst.finishWith(packValue(fn.apply(val)));
                } catch (Throwable ex) {
                    dst.finishWith(packStageFailure(ex));
                }
            });
        }));
        return dst;
    }

    @Override
    public CompletableFuture<Void> thenAccept(Consumer<? super T> action) {
        return stageAccept(null, action);
    }

    @Override
    public CompletableFuture<Void> thenAcceptAsync(Consumer<? super T> action) {
        return stageAccept(defaultExecutor(), action);
    }

    @Override
    public CompletableFuture<Void> thenAcceptAsync(Consumer<? super T> action, Executor executor) {
        return stageAccept(Objects.requireNonNull(executor), action);
    }

    private CompletableFuture<Void> stageAccept(Executor exec, Consumer<? super T> action) {
        Objects.requireNonNull(action);
        CompletableFuture<Void> dst = newIncompleteFuture();
        registerListener(new Listener(() -> {
            if (dst.isDone()) return;
            Object raw = currentOutcome();
            if (raw instanceof FailureBox fb) {
                dst.finishWith(packStageFailure(fb.error));
                return;
            }
            T val = unpackValue(raw);
            runMaybeAsync(exec, () -> {
                if (dst.isDone()) return;
                try {
                    action.accept(val);
                    dst.finishWith(NULL_SENTINEL);
                } catch (Throwable ex) {
                    dst.finishWith(packStageFailure(ex));
                }
            });
        }));
        return dst;
    }

    @Override
    public CompletableFuture<Void> thenRun(Runnable action) {
        return stageRun(null, action);
    }

    @Override
    public CompletableFuture<Void> thenRunAsync(Runnable action) {
        return stageRun(defaultExecutor(), action);
    }

    @Override
    public CompletableFuture<Void> thenRunAsync(Runnable action, Executor executor) {
        return stageRun(Objects.requireNonNull(executor), action);
    }

    private CompletableFuture<Void> stageRun(Executor exec, Runnable action) {
        Objects.requireNonNull(action);
        CompletableFuture<Void> dst = newIncompleteFuture();
        registerListener(new Listener(() -> {
            if (dst.isDone()) return;
            Object raw = currentOutcome();
            if (raw instanceof FailureBox fb) {
                dst.finishWith(packStageFailure(fb.error));
                return;
            }
            runMaybeAsync(exec, () -> {
                if (dst.isDone()) return;
                try {
                    action.run();
                    dst.finishWith(NULL_SENTINEL);
                } catch (Throwable ex) {
                    dst.finishWith(packStageFailure(ex));
                }
            });
        }));
        return dst;
    }

    @Override
    public <U> CompletableFuture<U> thenCompose(Function<? super T, ? extends CompletionStage<U>> fn) {
        return stageCompose(null, fn);
    }

    @Override
    public <U> CompletableFuture<U> thenComposeAsync(Function<? super T, ? extends CompletionStage<U>> fn) {
        return stageCompose(defaultExecutor(), fn);
    }

    @Override
    public <U> CompletableFuture<U> thenComposeAsync(Function<? super T, ? extends CompletionStage<U>> fn, Executor executor) {
        return stageCompose(Objects.requireNonNull(executor), fn);
    }

    private <U> CompletableFuture<U> stageCompose(Executor exec, Function<? super T, ? extends CompletionStage<U>> fn) {
        Objects.requireNonNull(fn);
        CompletableFuture<U> dst = newIncompleteFuture();
        registerListener(new Listener(() -> {
            if (dst.isDone()) return;
            Object raw = currentOutcome();
            if (raw instanceof FailureBox fb) {
                dst.finishWith(packStageFailure(fb.error));
                return;
            }
            T val = unpackValue(raw);
            runMaybeAsync(exec, () -> {
                if (dst.isDone()) return;
                try {
                    CompletionStage<U> nextStage = fn.apply(val);
                    if (nextStage == null) {
                        dst.finishWith(packStageFailure(new NullPointerException()));
                        return;
                    }
                    CompletableFuture<U> nextFuture = nextStage.toCompletableFuture();
                    nextFuture.registerListener(new Listener(() -> {
                        if (dst.isDone()) return;
                        Object innerRaw = nextFuture.currentOutcome();
                        if (innerRaw instanceof FailureBox fb) dst.finishWith(packStageFailure(fb.error));
                        else dst.finishWith(innerRaw);
                    }));
                } catch (Throwable ex) {
                    dst.finishWith(packStageFailure(ex));
                }
            });
        }));
        return dst;
    }

    @Override
    public CompletableFuture<T> whenComplete(BiConsumer<? super T, ? super Throwable> action) {
        return stageWhenComplete(null, action);
    }

    @Override
    public CompletableFuture<T> whenCompleteAsync(BiConsumer<? super T, ? super Throwable> action) {
        return stageWhenComplete(defaultExecutor(), action);
    }

    @Override
    public CompletableFuture<T> whenCompleteAsync(BiConsumer<? super T, ? super Throwable> action, Executor executor) {
        return stageWhenComplete(Objects.requireNonNull(executor), action);
    }

    private CompletableFuture<T> stageWhenComplete(Executor exec, BiConsumer<? super T, ? super Throwable> action) {
        Objects.requireNonNull(action);
        CompletableFuture<T> dst = newIncompleteFuture();
        registerListener(new Listener(() -> {
            if (dst.isDone()) return;
            Object raw = currentOutcome();
            T val = (raw instanceof FailureBox) ? null : unpackValue(raw);
            Throwable err = (raw instanceof FailureBox fb) ? fb.error : null;
            Object propagated = (err != null) ? packStageFailure(err) : raw;
            runMaybeAsync(exec, () -> {
                if (dst.isDone()) return;
                try {
                    action.accept(val, err);
                    dst.finishWith(propagated);
                } catch (Throwable ex) {
                    // When the upstream already failed, keep the upstream failure (matching JDK behavior).
                    dst.finishWith(err != null ? propagated : packStageFailure(ex));
                }
            });
        }));
        return dst;
    }

    @Override
    public <U> CompletableFuture<U> handle(BiFunction<? super T, Throwable, ? extends U> fn) {
        return stageHandle(null, fn);
    }

    @Override
    public <U> CompletableFuture<U> handleAsync(BiFunction<? super T, Throwable, ? extends U> fn) {
        return stageHandle(defaultExecutor(), fn);
    }

    @Override
    public <U> CompletableFuture<U> handleAsync(BiFunction<? super T, Throwable, ? extends U> fn, Executor executor) {
        return stageHandle(Objects.requireNonNull(executor), fn);
    }

    private <U> CompletableFuture<U> stageHandle(Executor exec, BiFunction<? super T, Throwable, ? extends U> fn) {
        Objects.requireNonNull(fn);
        CompletableFuture<U> dst = newIncompleteFuture();
        registerListener(new Listener(() -> {
            if (dst.isDone()) return;
            Object raw = currentOutcome();
            T val = (raw instanceof FailureBox) ? null : unpackValue(raw);
            Throwable err = (raw instanceof FailureBox fb) ? fb.error : null;
            runMaybeAsync(exec, () -> {
                if (dst.isDone()) return;
                try {
                    dst.finishWith(packValue(fn.apply(val, err)));
                } catch (Throwable ex) {
                    dst.finishWith(packStageFailure(ex));
                }
            });
        }));
        return dst;
    }

    @Override
    public CompletableFuture<T> exceptionally(Function<Throwable, ? extends T> fn) {
        return stageExceptionally(null, fn);
    }

    @Override
    public CompletableFuture<T> exceptionallyAsync(Function<Throwable, ? extends T> fn) {
        return stageExceptionally(defaultExecutor(), fn);
    }

    @Override
    public CompletableFuture<T> exceptionallyAsync(Function<Throwable, ? extends T> fn, Executor executor) {
        return stageExceptionally(Objects.requireNonNull(executor), fn);
    }

    private CompletableFuture<T> stageExceptionally(Executor exec, Function<Throwable, ? extends T> fn) {
        Objects.requireNonNull(fn);
        CompletableFuture<T> dst = newIncompleteFuture();
        registerListener(new Listener(() -> {
            if (dst.isDone()) return;
            Object raw = currentOutcome();
            if (!(raw instanceof FailureBox fb)) {
                dst.finishWith(raw);
                return;
            }
            Throwable err = fb.error;
            runMaybeAsync(exec, () -> {
                if (dst.isDone()) return;
                try {
                    dst.finishWith(packValue(fn.apply(err)));
                } catch (Throwable ex) {
                    dst.finishWith(packStageFailure(ex));
                }
            });
        }));
        return dst;
    }

    @Override
    public CompletableFuture<T> exceptionallyCompose(Function<Throwable, ? extends CompletionStage<T>> fn) {
        return stageExceptionallyCompose(null, fn);
    }

    @Override
    public CompletableFuture<T> exceptionallyComposeAsync(Function<Throwable, ? extends CompletionStage<T>> fn) {
        return stageExceptionallyCompose(defaultExecutor(), fn);
    }

    @Override
    public CompletableFuture<T> exceptionallyComposeAsync(Function<Throwable, ? extends CompletionStage<T>> fn, Executor executor) {
        return stageExceptionallyCompose(Objects.requireNonNull(executor), fn);
    }

    private CompletableFuture<T> stageExceptionallyCompose(Executor exec, Function<Throwable, ? extends CompletionStage<T>> fn) {
        Objects.requireNonNull(fn);
        CompletableFuture<T> dst = newIncompleteFuture();
        registerListener(new Listener(() -> {
            if (dst.isDone()) return;
            Object raw = currentOutcome();
            if (!(raw instanceof FailureBox fb)) {
                dst.finishWith(raw);
                return;
            }
            Throwable err = fb.error;
            runMaybeAsync(exec, () -> {
                if (dst.isDone()) return;
                try {
                    CompletionStage<T> recovery = fn.apply(err);
                    if (recovery == null) {
                        dst.finishWith(packStageFailure(new NullPointerException()));
                        return;
                    }
                    CompletableFuture<T> rf = recovery.toCompletableFuture();
                    rf.registerListener(new Listener(() -> {
                        if (dst.isDone()) return;
                        Object innerRaw = rf.currentOutcome();
                        if (innerRaw instanceof FailureBox rfb) dst.finishWith(packStageFailure(rfb.error));
                        else dst.finishWith(innerRaw);
                    }));
                } catch (Throwable ex) {
                    dst.finishWith(packStageFailure(ex));
                }
            });
        }));
        return dst;
    }

    // ---- Binary "both" stages ----

    private <U> void wireBoth(CompletableFuture<? extends U> other, BiConsumer<Object, Object> onBothReady) {
        Object gate = new Object();
        boolean[] done = {false};
        Runnable check = () -> {
            Object r1 = this.currentOutcome();
            Object r2 = other.currentOutcome();
            if (r1 == null || r2 == null) return;
            synchronized (gate) {
                if (done[0]) return;
                done[0] = true;
            }
            onBothReady.accept(r1, r2);
        };
        if (this.currentOutcome() != null && other.currentOutcome() != null) {
            check.run();
            return;
        }
        this.registerListener(new Listener(check));
        other.registerListener(new Listener(check));
    }

    @Override
    public <U, V> CompletableFuture<V> thenCombine(CompletionStage<? extends U> other, BiFunction<? super T, ? super U, ? extends V> fn) {
        return stageCombine(null, other, fn);
    }

    @Override
    public <U, V> CompletableFuture<V> thenCombineAsync(CompletionStage<? extends U> other, BiFunction<? super T, ? super U, ? extends V> fn) {
        return stageCombine(defaultExecutor(), other, fn);
    }

    @Override
    public <U, V> CompletableFuture<V> thenCombineAsync(CompletionStage<? extends U> other, BiFunction<? super T, ? super U, ? extends V> fn, Executor executor) {
        return stageCombine(Objects.requireNonNull(executor), other, fn);
    }

    private <U, V> CompletableFuture<V> stageCombine(Executor exec, CompletionStage<? extends U> other, BiFunction<? super T, ? super U, ? extends V> fn) {
        Objects.requireNonNull(other);
        Objects.requireNonNull(fn);
        CompletableFuture<? extends U> b = other.toCompletableFuture();
        CompletableFuture<V> dst = newIncompleteFuture();
        wireBoth(b, (r1, r2) -> {
            if (dst.isDone()) return;
            if (r1 instanceof FailureBox fb) { dst.finishWith(packStageFailure(fb.error)); return; }
            if (r2 instanceof FailureBox fb) { dst.finishWith(packStageFailure(fb.error)); return; }
            T v1 = unpackValue(r1);
            U v2 = unpackValue(r2);
            runMaybeAsync(exec, () -> {
                if (dst.isDone()) return;
                try {
                    dst.finishWith(packValue(fn.apply(v1, v2)));
                } catch (Throwable ex) {
                    dst.finishWith(packStageFailure(ex));
                }
            });
        });
        return dst;
    }

    @Override
    public <U> CompletableFuture<Void> thenAcceptBoth(CompletionStage<? extends U> other, BiConsumer<? super T, ? super U> action) {
        return stageAcceptBoth(null, other, action);
    }

    @Override
    public <U> CompletableFuture<Void> thenAcceptBothAsync(CompletionStage<? extends U> other, BiConsumer<? super T, ? super U> action) {
        return stageAcceptBoth(defaultExecutor(), other, action);
    }

    @Override
    public <U> CompletableFuture<Void> thenAcceptBothAsync(CompletionStage<? extends U> other, BiConsumer<? super T, ? super U> action, Executor executor) {
        return stageAcceptBoth(Objects.requireNonNull(executor), other, action);
    }

    private <U> CompletableFuture<Void> stageAcceptBoth(Executor exec, CompletionStage<? extends U> other, BiConsumer<? super T, ? super U> action) {
        Objects.requireNonNull(other);
        Objects.requireNonNull(action);
        CompletableFuture<? extends U> b = other.toCompletableFuture();
        CompletableFuture<Void> dst = newIncompleteFuture();
        wireBoth(b, (r1, r2) -> {
            if (dst.isDone()) return;
            if (r1 instanceof FailureBox fb) { dst.finishWith(packStageFailure(fb.error)); return; }
            if (r2 instanceof FailureBox fb) { dst.finishWith(packStageFailure(fb.error)); return; }
            T v1 = unpackValue(r1);
            U v2 = unpackValue(r2);
            runMaybeAsync(exec, () -> {
                if (dst.isDone()) return;
                try {
                    action.accept(v1, v2);
                    dst.finishWith(NULL_SENTINEL);
                } catch (Throwable ex) {
                    dst.finishWith(packStageFailure(ex));
                }
            });
        });
        return dst;
    }

    @Override
    public CompletableFuture<Void> runAfterBoth(CompletionStage<?> other, Runnable action) {
        return stageRunAfterBoth(null, other, action);
    }

    @Override
    public CompletableFuture<Void> runAfterBothAsync(CompletionStage<?> other, Runnable action) {
        return stageRunAfterBoth(defaultExecutor(), other, action);
    }

    @Override
    public CompletableFuture<Void> runAfterBothAsync(CompletionStage<?> other, Runnable action, Executor executor) {
        return stageRunAfterBoth(Objects.requireNonNull(executor), other, action);
    }

    private CompletableFuture<Void> stageRunAfterBoth(Executor exec, CompletionStage<?> other, Runnable action) {
        Objects.requireNonNull(other);
        Objects.requireNonNull(action);
        CompletableFuture<?> b = other.toCompletableFuture();
        CompletableFuture<Void> dst = newIncompleteFuture();
        wireBoth(b, (r1, r2) -> {
            if (dst.isDone()) return;
            if (r1 instanceof FailureBox fb) { dst.finishWith(packStageFailure(fb.error)); return; }
            if (r2 instanceof FailureBox fb) { dst.finishWith(packStageFailure(fb.error)); return; }
            runMaybeAsync(exec, () -> {
                if (dst.isDone()) return;
                try {
                    action.run();
                    dst.finishWith(NULL_SENTINEL);
                } catch (Throwable ex) {
                    dst.finishWith(packStageFailure(ex));
                }
            });
        });
        return dst;
    }

    // ---- Binary "either" stages ----

    private void wireEither(CompletableFuture<? extends T> other, Consumer<Object> onFirstReady) {
        Object gate = new Object();
        boolean[] done = {false};
        Listener[] pair = new Listener[2];
        Runnable fromThis = () -> {
            Object r = this.currentOutcome();
            if (r == null) return;
            synchronized (gate) {
                if (done[0]) return;
                done[0] = true;
            }
            if (pair[0] != null) pair[0].fired = true;
            if (pair[1] != null) pair[1].fired = true;
            onFirstReady.accept(r);
        };
        Runnable fromOther = () -> {
            Object r = other.currentOutcome();
            if (r == null) return;
            synchronized (gate) {
                if (done[0]) return;
                done[0] = true;
            }
            if (pair[0] != null) pair[0].fired = true;
            if (pair[1] != null) pair[1].fired = true;
            onFirstReady.accept(r);
        };
        if (this.currentOutcome() != null) {
            fromThis.run();
            return;
        }
        if (other.currentOutcome() != null) {
            fromOther.run();
            return;
        }
        pair[0] = new Listener(fromThis);
        pair[1] = new Listener(fromOther);
        this.registerListener(pair[0]);
        other.registerListener(pair[1]);
    }

    @Override
    public <U> CompletableFuture<U> applyToEither(CompletionStage<? extends T> other, Function<? super T, U> fn) {
        return stageApplyEither(null, other, fn);
    }

    @Override
    public <U> CompletableFuture<U> applyToEitherAsync(CompletionStage<? extends T> other, Function<? super T, U> fn) {
        return stageApplyEither(defaultExecutor(), other, fn);
    }

    @Override
    public <U> CompletableFuture<U> applyToEitherAsync(CompletionStage<? extends T> other, Function<? super T, U> fn, Executor executor) {
        return stageApplyEither(Objects.requireNonNull(executor), other, fn);
    }

    private <U> CompletableFuture<U> stageApplyEither(Executor exec, CompletionStage<? extends T> other, Function<? super T, U> fn) {
        Objects.requireNonNull(other);
        Objects.requireNonNull(fn);
        CompletableFuture<? extends T> b = other.toCompletableFuture();
        CompletableFuture<U> dst = newIncompleteFuture();
        wireEither(b, raw -> {
            if (dst.isDone()) return;
            if (raw instanceof FailureBox fb) { dst.finishWith(packStageFailure(fb.error)); return; }
            T val = unpackValue(raw);
            runMaybeAsync(exec, () -> {
                if (dst.isDone()) return;
                try {
                    dst.finishWith(packValue(fn.apply(val)));
                } catch (Throwable ex) {
                    dst.finishWith(packStageFailure(ex));
                }
            });
        });
        return dst;
    }

    @Override
    public CompletableFuture<Void> acceptEither(CompletionStage<? extends T> other, Consumer<? super T> action) {
        return stageAcceptEither(null, other, action);
    }

    @Override
    public CompletableFuture<Void> acceptEitherAsync(CompletionStage<? extends T> other, Consumer<? super T> action) {
        return stageAcceptEither(defaultExecutor(), other, action);
    }

    @Override
    public CompletableFuture<Void> acceptEitherAsync(CompletionStage<? extends T> other, Consumer<? super T> action, Executor executor) {
        return stageAcceptEither(Objects.requireNonNull(executor), other, action);
    }

    private CompletableFuture<Void> stageAcceptEither(Executor exec, CompletionStage<? extends T> other, Consumer<? super T> action) {
        Objects.requireNonNull(other);
        Objects.requireNonNull(action);
        CompletableFuture<? extends T> b = other.toCompletableFuture();
        CompletableFuture<Void> dst = newIncompleteFuture();
        wireEither(b, raw -> {
            if (dst.isDone()) return;
            if (raw instanceof FailureBox fb) { dst.finishWith(packStageFailure(fb.error)); return; }
            T val = unpackValue(raw);
            runMaybeAsync(exec, () -> {
                if (dst.isDone()) return;
                try {
                    action.accept(val);
                    dst.finishWith(NULL_SENTINEL);
                } catch (Throwable ex) {
                    dst.finishWith(packStageFailure(ex));
                }
            });
        });
        return dst;
    }

    @Override
    public CompletableFuture<Void> runAfterEither(CompletionStage<?> other, Runnable action) {
        return stageRunAfterEither(null, other, action);
    }

    @Override
    public CompletableFuture<Void> runAfterEitherAsync(CompletionStage<?> other, Runnable action) {
        return stageRunAfterEither(defaultExecutor(), other, action);
    }

    @Override
    public CompletableFuture<Void> runAfterEitherAsync(CompletionStage<?> other, Runnable action, Executor executor) {
        return stageRunAfterEither(Objects.requireNonNull(executor), other, action);
    }

    @SuppressWarnings("unchecked")
    private CompletableFuture<Void> stageRunAfterEither(Executor exec, CompletionStage<?> other, Runnable action) {
        Objects.requireNonNull(other);
        Objects.requireNonNull(action);
        CompletableFuture<T> b = (CompletableFuture<T>) other.toCompletableFuture();
        CompletableFuture<Void> dst = newIncompleteFuture();
        wireEither(b, raw -> {
            if (dst.isDone()) return;
            if (raw instanceof FailureBox fb) { dst.finishWith(packStageFailure(fb.error)); return; }
            runMaybeAsync(exec, () -> {
                if (dst.isDone()) return;
                try {
                    action.run();
                    dst.finishWith(NULL_SENTINEL);
                } catch (Throwable ex) {
                    dst.finishWith(packStageFailure(ex));
                }
            });
        });
        return dst;
    }

    // ---- allOf / anyOf ----

    public static CompletableFuture<Void> allOf(CompletableFuture<?>... cfs) {
        Objects.requireNonNull(cfs);
        if (cfs.length == 0) return completedFuture(null);
        for (CompletableFuture<?> f : cfs) Objects.requireNonNull(f);
        return combineRange(cfs, 0, cfs.length - 1);
    }

    private static CompletableFuture<Void> combineRange(CompletableFuture<?>[] cfs, int lo, int hi) {
        if (lo == hi) {
            CompletableFuture<?> leaf = cfs[lo];
            CompletableFuture<Void> dst = new CompletableFuture<>();
            leaf.registerListener(new Listener(() -> {
                Object raw = leaf.currentOutcome();
                if (raw instanceof FailureBox fb) dst.finishWith(packStageFailure(fb.error));
                else dst.finishWith(NULL_SENTINEL);
            }));
            return dst;
        }
        int mid = (lo + hi) >>> 1;
        CompletableFuture<Void> left = combineRange(cfs, lo, mid);
        CompletableFuture<Void> right = combineRange(cfs, mid + 1, hi);
        CompletableFuture<Void> merged = new CompletableFuture<>();
        left.wireBoth(right, (r1, r2) -> {
            if (r1 instanceof FailureBox fb) merged.finishWith(packStageFailure(fb.error));
            else if (r2 instanceof FailureBox fb) merged.finishWith(packStageFailure(fb.error));
            else merged.finishWith(NULL_SENTINEL);
        });
        return merged;
    }

    public static CompletableFuture<Object> anyOf(CompletableFuture<?>... cfs) {
        Objects.requireNonNull(cfs);
        if (cfs.length == 0) return new CompletableFuture<>();
        for (CompletableFuture<?> f : cfs) Objects.requireNonNull(f);
        CompletableFuture<Object> winner = new CompletableFuture<>();
        for (CompletableFuture<?> f : cfs) {
            Object raw = f.currentOutcome();
            if (raw != null) {
                if (raw instanceof FailureBox fb) winner.finishWith(packStageFailure(fb.error));
                else winner.finishWith(raw);
                return winner;
            }
        }
        Listener[] allListeners = new Listener[cfs.length];
        for (int i = 0; i < cfs.length; i++) {
            CompletableFuture<?> f = cfs[i];
            allListeners[i] = new Listener(() -> {
                Object raw = f.currentOutcome();
                boolean won = (raw instanceof FailureBox fb)
                        ? winner.finishWith(packStageFailure(fb.error))
                        : winner.finishWith(raw);
                if (won) {
                    for (Listener l : allListeners) {
                        if (l != null) l.fired = true;
                    }
                }
            });
        }
        for (int i = 0; i < cfs.length; i++) {
            cfs[i].registerListener(allListeners[i]);
        }
        return winner;
    }
}
