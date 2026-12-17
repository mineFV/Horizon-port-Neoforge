package net.neoforged.neoforge.registries;

import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

/**
 * The stand-in for NeoForge's RegisterEvent: the bridge fires one for each registry of the model (HorizonRegistries.
 * registerEvents), on the mod's bus, once NewRegistryEvent is done, as NeoForge fires one for each registry then. Its
 * API, from NeoForge's documentation: what a listener registers goes into the event's registry only when the key it
 * names is the event's, its supplier asked then. The mod's DeferredRegisters don't register through it here: an entry
 * is made when it is first asked (HorizonRegistries.get), where NeoForge makes them all at their registry's event.
 */
public class RegisterEvent extends net.neoforged.bus.api.Event implements net.neoforged.fml.event.IModBusEvent {
    private final ResourceKey<? extends Registry<?>> registryKey;
    private final Registry<?> registry;

    RegisterEvent(ResourceKey<? extends Registry<?>> registryKey, Registry<?> registry) {
        this.registryKey = registryKey;
        this.registry = registry;
    }

    public <T> void register(ResourceKey<? extends Registry<T>> registryKey, ResourceLocation name, Supplier<T> valueSupplier) {
        if (this.registryKey.equals(registryKey)) HorizonRegistries.registerNow(ResourceKey.create(registryKey, name), valueSupplier.get());
    }

    public <T> void register(ResourceKey<? extends Registry<T>> registryKey, Consumer<RegisterHelper<T>> consumer) {
        if (this.registryKey.equals(registryKey)) consumer.accept((name, value) -> HorizonRegistries.registerNow(ResourceKey.create(registryKey, name), value));
    }

    public ResourceKey<? extends Registry<?>> getRegistryKey() {
        return registryKey;
    }

    public Registry<?> getRegistry() {
        return registry;
    }

    @SuppressWarnings("unchecked")
    public <T> Registry<T> getRegistry(ResourceKey<? extends Registry<T>> key) {
        return this.registryKey.equals(key) ? (Registry<T>) registry : null;
    }

    @FunctionalInterface
    public interface RegisterHelper<T> {
        void register(ResourceLocation name, T value);

        default void register(ResourceKey<T> key, T value) {
            register(key.location(), value);
        }
    }
}
