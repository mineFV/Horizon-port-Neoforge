package net.neoforged.fml.event.lifecycle;

import net.neoforged.fml.DeferredWorkQueue;
import net.neoforged.fml.ModContainer;

/** The stand-in for FML's FMLCommonSetupEvent: sent once the registries are filled and the configs loaded: the mod's own set-up. The bridge sends it (HorizonBridge.capabilities). */
public class FMLCommonSetupEvent extends ParallelDispatchEvent {
    public FMLCommonSetupEvent(ModContainer container, DeferredWorkQueue queue) {
        super(container, queue);
    }
}
