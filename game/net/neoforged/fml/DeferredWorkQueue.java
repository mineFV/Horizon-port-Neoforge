package net.neoforged.fml;

import java.util.ArrayDeque;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Supplier;

/**
 * The stand-in for FML's DeferredWorkQueue: the work a mod leaves for the main thread during an event sent to the mods
 * side by side (ParallelDispatchEvent.enqueueWork), run once every listener ran (runTasks, the bridge's). Observed
 * (SetupProbe): the work runs in the order it was left, what it leaves in turn after the rest, the mod that left it the
 * active one (HorizonModContainer.horizonActive); each one's future is completed when it ends, on the thread that ran it;
 * one that throws is said, its future fails with what it threw, the others run, then runTasks throws a RuntimeException
 * with each failure suppressed in it.
 */
public class DeferredWorkQueue {
    private final ArrayDeque<HorizonWork> tasks = new ArrayDeque<>();
    private final RuntimeException raised = new RuntimeException();

    /** Its name, for FML's log alone. */
    public DeferredWorkQueue(String name) {}

    public void runTasks() {
        for (HorizonWork work = next(); work != null; work = next()) {
            ModContainer before = HorizonModContainer.horizonActive(work.mod());
            try {
                work.task().run();
            } finally {
                HorizonModContainer.horizonActive(before);
            }
        }
        if (raised.getSuppressed().length > 0) throw raised;
    }

    private synchronized HorizonWork next() {
        return tasks.poll();
    }

    private synchronized void add(ModContainer mod, Runnable task) {
        tasks.add(new HorizonWork(mod, task));
    }

    private Executor queue(ModContainer mod) {
        return task -> add(mod, task);
    }

    private void failed(ModContainer mod, Throwable e) {
        com.mojang.logging.LogUtils.getLogger().error("Mod '{}' encountered an error in a deferred task:", mod.getModId(), e);
        raised.addSuppressed(e);
    }

    public CompletableFuture<Void> enqueueWork(ModContainer mod, Runnable work) {
        Objects.requireNonNull(work);
        return CompletableFuture.runAsync(() -> {
            try {
                work.run();
            } catch (Throwable e) {
                failed(mod, e);
                throw e;
            }
        }, queue(mod));
    }

    public <T> CompletableFuture<T> enqueueWork(ModContainer mod, Supplier<T> work) {
        Objects.requireNonNull(work);
        return CompletableFuture.supplyAsync(() -> {
            try {
                return work.get();
            } catch (Throwable e) {
                failed(mod, e);
                throw e;
            }
        }, queue(mod));
    }
}
