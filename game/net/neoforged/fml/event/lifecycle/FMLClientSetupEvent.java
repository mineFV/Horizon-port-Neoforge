package net.neoforged.fml.event.lifecycle;

import net.neoforged.fml.DeferredWorkQueue;
import net.neoforged.fml.ModContainer;

/** The stand-in for FML's FMLClientSetupEvent: the mod's own set-up of its client side (HorizonBridge.clientLoad). */
public class FMLClientSetupEvent extends ParallelDispatchEvent {
    public FMLClientSetupEvent(ModContainer container, DeferredWorkQueue queue) {
        super(container, queue);
    }
}
