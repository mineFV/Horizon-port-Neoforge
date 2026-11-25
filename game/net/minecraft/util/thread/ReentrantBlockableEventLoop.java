package net.minecraft.util.thread;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class ReentrantBlockableEventLoop extends net.minecraft.util.thread.BlockableEventLoop {
    public ReentrantBlockableEventLoop(java.lang.String p0) {
        super(net.minecraft.HorizonRefused.<java.lang.String>value("net.minecraft.util.thread.ReentrantBlockableEventLoop.<init>"));
        throw net.minecraft.HorizonRefused.of("net.minecraft.util.thread.ReentrantBlockableEventLoop.<init>");
    }
}
