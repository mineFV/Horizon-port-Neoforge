package net.neoforged.fml.event.lifecycle;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class ParallelDispatchEvent extends net.neoforged.fml.event.lifecycle.ModLifecycleEvent {
    protected ParallelDispatchEvent() {
        super(net.minecraft.HorizonRefused.<net.neoforged.fml.ModContainer>value("net.neoforged.fml.event.lifecycle.ParallelDispatchEvent.<init>"));
        throw net.minecraft.HorizonRefused.of("net.neoforged.fml.event.lifecycle.ParallelDispatchEvent.<init>");
    }
    public java.util.concurrent.CompletableFuture enqueueWork(java.lang.Runnable p0) {
        throw net.minecraft.HorizonRefused.of("net.neoforged.fml.event.lifecycle.ParallelDispatchEvent.enqueueWork");
    }
}
