package net.neoforged.fml.event.lifecycle;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class FMLCommonSetupEvent extends net.neoforged.fml.event.lifecycle.ParallelDispatchEvent {
    protected FMLCommonSetupEvent() {
        super();
        throw net.minecraft.HorizonRefused.of("net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent.<init>");
    }
}
