package net.minecraft.util.thread;

/**
 * Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. Its
 * constructor doesn't refuse: the bridge's server (net.minecraft.server.HorizonServer) is one; its name isn't kept.
 */
public abstract class BlockableEventLoop implements net.minecraft.util.profiling.metrics.ProfilerMeasured, net.minecraft.util.thread.ProcessorHandle, java.util.concurrent.Executor {
    protected BlockableEventLoop(java.lang.String p0) {}
    public boolean isSameThread() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.util.thread.BlockableEventLoop.isSameThread");
    }
}
