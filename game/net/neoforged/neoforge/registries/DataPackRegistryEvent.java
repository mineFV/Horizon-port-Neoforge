package net.neoforged.neoforge.registries;

import com.mojang.serialization.Codec;
import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

/** The stand-in for NeoForge's DataPackRegistryEvent: registries of the mod's own that a world's data packs fill (HorizonDataRegistries). */
public abstract class DataPackRegistryEvent extends Event implements IModBusEvent {
    public DataPackRegistryEvent() {}

    /** The stand-in for DataPackRegistryEvent.NewRegistry. */
    public static final class NewRegistry extends DataPackRegistryEvent {
        public NewRegistry() {}

        /** One its clients aren't told of. */
        public <T> void dataPackRegistry(ResourceKey<Registry<T>> registryKey, Codec<T> codec) {
            dataPackRegistry(registryKey, codec, null);
        }

        public <T> void dataPackRegistry(ResourceKey<Registry<T>> registryKey, Codec<T> codec, Codec<T> networkCodec) {
            dataPackRegistry(registryKey, codec, networkCodec, builder -> {});
        }

        /** What the builder is told (a default, what is done as it fills) isn't modelled. */
        public <T> void dataPackRegistry(ResourceKey<Registry<T>> registryKey, Codec<T> codec, Codec<T> networkCodec, Consumer<RegistryBuilder<T>> consumer) {
            HorizonDataRegistries.declare(registryKey, codec);
        }
    }
}
