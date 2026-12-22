package net.neoforged.neoforge.registries.datamaps;

import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;

/**
 * The stand-in for NeoForge's DataMapsUpdatedEvent, on NeoForge.EVENT_BUS each time a server's data was read, once for
 * each registry that has a type, that registry's maps just filled (HorizonBridge.dataLoaded, HorizonDataMaps).
 */
public class DataMapsUpdatedEvent extends net.neoforged.bus.api.Event {
    public enum UpdateCause {
        CLIENT_SYNC,
        SERVER_RELOAD
    }

    private final RegistryAccess registryAccess;
    private final Registry<?> registry;
    private final UpdateCause cause;

    public DataMapsUpdatedEvent(RegistryAccess registryAccess, Registry<?> registry, UpdateCause cause) {
        this.registryAccess = registryAccess;
        this.registry = registry;
        this.cause = cause;
    }

    public RegistryAccess getRegistries() {
        return registryAccess;
    }

    public Registry<?> getRegistry() {
        return registry;
    }

    public ResourceKey<? extends Registry<?>> getRegistryKey() {
        return registry.key();
    }

    @SuppressWarnings("unchecked")
    public <T> void ifRegistry(ResourceKey<Registry<T>> type, Consumer<Registry<T>> consumer) {
        if ((Object) getRegistryKey() == type) consumer.accept((Registry<T>) registry);
    }

    public UpdateCause getCause() {
        return cause;
    }
}
