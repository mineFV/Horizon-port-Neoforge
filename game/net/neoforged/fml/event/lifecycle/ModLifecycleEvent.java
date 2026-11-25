package net.neoforged.fml.event.lifecycle;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class ModLifecycleEvent extends net.neoforged.bus.api.Event implements net.neoforged.fml.event.IModBusEvent {
    public ModLifecycleEvent(net.neoforged.fml.ModContainer p0) {
        super();
        throw net.minecraft.HorizonRefused.of("net.neoforged.fml.event.lifecycle.ModLifecycleEvent.<init>");
    }
    public java.util.stream.Stream getIMCStream(java.util.function.Predicate p0) {
        throw net.minecraft.HorizonRefused.of("net.neoforged.fml.event.lifecycle.ModLifecycleEvent.getIMCStream");
    }
    public java.lang.String toString() {
        throw net.minecraft.HorizonRefused.of("net.neoforged.fml.event.lifecycle.ModLifecycleEvent.toString");
    }
}
