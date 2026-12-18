package net.minecraft.util.thread;

/**
 * Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. Its
 * constructor doesn't refuse: the bridge's server (net.minecraft.server.HorizonServer) is one.
 */
public abstract class ReentrantBlockableEventLoop extends net.minecraft.util.thread.BlockableEventLoop {
    public ReentrantBlockableEventLoop(java.lang.String p0) {
        super(p0);
    }
}
