package net.neoforged.neoforge.registries;

import net.minecraft.core.Registry;

/**
 * The stand-in for NeoForge's NewRegistryEvent: the bridge fires it once the mod is loaded; a registry given here gets
 * its RegisterEvent after the game's (HorizonRegistries.registerEvents).
 */
public class NewRegistryEvent extends net.neoforged.bus.api.Event implements net.neoforged.fml.event.IModBusEvent {
    NewRegistryEvent() {}

    public <T> Registry<T> create(RegistryBuilder<T> builder) {
        Registry<T> registry = builder.create();
        register(registry);
        return registry;
    }

    public <T> void register(Registry<T> registry) {
        HorizonRegistries.newRegistry(registry);
    }
}
