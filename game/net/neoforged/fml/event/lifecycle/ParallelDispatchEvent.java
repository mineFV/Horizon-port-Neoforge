package net.neoforged.fml.event.lifecycle;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.neoforged.fml.DeferredWorkQueue;
import net.neoforged.fml.ModContainer;

/**
 * The stand-in for FML's ParallelDispatchEvent: one sent to the mods side by side, whose listeners leave what must run on
 * the main thread, once the event is over, on its queue (DeferredWorkQueue).
 */
public abstract class ParallelDispatchEvent extends ModLifecycleEvent {
    private final DeferredWorkQueue queue;

    public ParallelDispatchEvent(ModContainer container, DeferredWorkQueue queue) {
        super(container);
        this.queue = queue;
    }

    public CompletableFuture<Void> enqueueWork(Runnable work) {
        return queue.enqueueWork(horizonContainer(), work);
    }

    public <T> CompletableFuture<T> enqueueWork(Supplier<T> work) {
        return queue.enqueueWork(horizonContainer(), work);
    }
}
