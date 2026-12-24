package net.neoforged.neoforge.registries;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class DataPackRegistryEvent extends net.neoforged.bus.api.Event implements net.neoforged.fml.event.IModBusEvent {
    public DataPackRegistryEvent() {
        super();
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.registries.DataPackRegistryEvent.<init>");
    }

    /** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
    public static final class NewRegistry extends net.neoforged.neoforge.registries.DataPackRegistryEvent {
        public NewRegistry() {
            super();
            throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.registries.DataPackRegistryEvent$NewRegistry.<init>");
        }
        public void dataPackRegistry(net.minecraft.resources.ResourceKey p0, com.mojang.serialization.Codec p1, com.mojang.serialization.Codec p2) {
            throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.registries.DataPackRegistryEvent$NewRegistry.dataPackRegistry");
        }
        public void dataPackRegistry(net.minecraft.resources.ResourceKey p0, com.mojang.serialization.Codec p1, com.mojang.serialization.Codec p2, java.util.function.Consumer p3) {
            throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.registries.DataPackRegistryEvent$NewRegistry.dataPackRegistry");
        }
    }
}
