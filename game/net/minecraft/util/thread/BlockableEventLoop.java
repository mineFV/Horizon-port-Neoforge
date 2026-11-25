package net.minecraft.util.thread;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class BlockableEventLoop implements net.minecraft.util.profiling.metrics.ProfilerMeasured, net.minecraft.util.thread.ProcessorHandle, java.util.concurrent.Executor {
    protected BlockableEventLoop(java.lang.String p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.util.thread.BlockableEventLoop.<init>");
    }
    public boolean isSameThread() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.util.thread.BlockableEventLoop.isSameThread");
    }
}
