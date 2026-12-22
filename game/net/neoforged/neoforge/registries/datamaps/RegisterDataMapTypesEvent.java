package net.neoforged.neoforge.registries.datamaps;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

/**
 * The stand-in for NeoForge's RegisterDataMapTypesEvent, on the mod's bus as it loads (HorizonBridge): the types whose
 * files HorizonDataMaps reads. Observed (DataMapProbe): two of one id for one registry are refused, whatever the
 * registry, there or not; so is one sent to the clients for a data packs' registry they aren't sent.
 */
public class RegisterDataMapTypesEvent extends net.neoforged.bus.api.Event implements net.neoforged.fml.event.IModBusEvent {
    private final Map<ResourceKey<Registry<?>>, Map<ResourceLocation, DataMapType<?, ?>>> attachments;

    public RegisterDataMapTypesEvent(Map<ResourceKey<Registry<?>>, Map<ResourceLocation, DataMapType<?, ?>>> attachments) {
        this.attachments = attachments;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public <T, R> void register(DataMapType<R, T> type) {
        ResourceKey<Registry<R>> registry = type.registryKey();
        if (type.networkCodec() != null && HorizonDataMaps.unsynced(registry.location())) {
            throw new UnsupportedOperationException("Cannot register synced data map " + type.id() + " for datapack registry " + registry.location() + " that is not synced!");
        }
        Map<ResourceLocation, DataMapType<?, ?>> types = attachments.computeIfAbsent((ResourceKey) registry, k -> new LinkedHashMap<>());
        if (types.containsKey(type.id())) {
            throw new IllegalArgumentException("Tried to register data map type with ID " + type.id() + " to registry " + registry.location() + " twice");
        }
        types.put(type.id(), type);
    }
}
