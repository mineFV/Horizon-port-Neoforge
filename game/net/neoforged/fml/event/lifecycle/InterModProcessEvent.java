package net.neoforged.fml.event.lifecycle;

import net.neoforged.fml.DeferredWorkQueue;
import net.neoforged.fml.ModContainer;

/** The stand-in for FML's InterModProcessEvent: when mods read the messages left for them (getIMCStream), after InterModEnqueueEvent. The bridge sends it (HorizonBridge.capabilities). */
public class InterModProcessEvent extends ParallelDispatchEvent {
    public InterModProcessEvent(ModContainer container, DeferredWorkQueue queue) {
        super(container, queue);
    }
}
