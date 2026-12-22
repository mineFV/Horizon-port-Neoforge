package net.neoforged.fml.event.lifecycle;

import net.neoforged.fml.DeferredWorkQueue;
import net.neoforged.fml.ModContainer;

/** The stand-in for FML's InterModEnqueueEvent: when mods leave one another messages (InterModComms.sendTo). The bridge sends it (HorizonBridge.capabilities). */
public class InterModEnqueueEvent extends ParallelDispatchEvent {
    public InterModEnqueueEvent(ModContainer container, DeferredWorkQueue queue) {
        super(container, queue);
    }
}
