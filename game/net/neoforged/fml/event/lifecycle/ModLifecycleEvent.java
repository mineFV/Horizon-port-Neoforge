package net.neoforged.fml.event.lifecycle;

import java.util.function.Predicate;
import java.util.stream.Stream;
import net.neoforged.fml.InterModComms;
import net.neoforged.fml.ModContainer;

/**
 * The stand-in for FML's ModLifecycleEvent: a step of the mods' loading, sent on each mod's own bus with its container.
 * Observed (SetupProbe): its text and description are its class's simple name; the messages it gives are those left for
 * its mod (InterModComms.getMessages).
 */
public abstract class ModLifecycleEvent extends net.neoforged.bus.api.Event implements net.neoforged.fml.event.IModBusEvent {
    private final ModContainer container;

    public ModLifecycleEvent(ModContainer container) {
        this.container = container;
    }

    public final String description() {
        return getClass().getSimpleName();
    }

    public Stream<InterModComms.IMCMessage> getIMCStream() {
        return InterModComms.getMessages(container.getModId());
    }

    public Stream<InterModComms.IMCMessage> getIMCStream(Predicate<String> methods) {
        return InterModComms.getMessages(container.getModId(), methods);
    }

    /** Its mod. Not FML's API. */
    final ModContainer horizonContainer() {
        return container;
    }

    @Override
    public String toString() {
        return description();
    }
}
