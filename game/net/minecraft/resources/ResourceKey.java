package net.minecraft.resources;

import java.util.HashMap;
import java.util.Map;

/** The stand-in for the game's ResourceKey: an id in a registry, one object for each pair (the game interns them). */
public class ResourceKey<T> implements Comparable<ResourceKey<?>> {
    private static final Map<String, ResourceKey<?>> KEYS = new HashMap<>();

    private final ResourceLocation registryName;
    private final ResourceLocation location;

    private ResourceKey(ResourceLocation registryName, ResourceLocation location) {
        this.registryName = registryName;
        this.location = location;
    }

    public static <T> ResourceKey<T> create(ResourceKey<?> registryKey, ResourceLocation location) {
        return create(registryKey.location, location);
    }

    /** Observed (RegistryCodecProbe): a registry's keys by their ids (ResourceLocation.CODEC), whether it holds them or not. */
    public static <T> com.mojang.serialization.Codec<ResourceKey<T>> codec(ResourceKey<? extends net.minecraft.core.Registry<T>> registryKey) {
        return ResourceLocation.CODEC.xmap(id -> ResourceKey.create(registryKey, id), ResourceKey::location);
    }

    /** The network's: made, not run (HorizonStreamCodecs). */
    public static <T> net.minecraft.network.codec.StreamCodec<Object, ResourceKey<T>> streamCodec(ResourceKey<? extends net.minecraft.core.Registry<T>> registryKey) {
        return new net.minecraft.network.codec.HorizonStreamCodecs.Opaque<>("ResourceKey.streamCodec");
    }

    public static <T> ResourceKey<net.minecraft.core.Registry<T>> createRegistryKey(ResourceLocation registryName) {
        return create(net.minecraft.core.registries.Registries.ROOT_REGISTRY_NAME, registryName);
    }

    @SuppressWarnings("unchecked")
    private static synchronized <T> ResourceKey<T> create(ResourceLocation registryName, ResourceLocation location) {
        String key = registryName + " " + location;
        ResourceKey<?> found = KEYS.get(key);
        if (found == null) {
            found = new ResourceKey<>(registryName, location);
            KEYS.put(key, found);
        }
        return (ResourceKey<T>) found;
    }

    @Override
    public String toString() {
        return "ResourceKey[" + registryName + " / " + location + "]";
    }

    public boolean isFor(ResourceKey<?> registryKey) {
        return registryName.equals(registryKey.location());
    }

    public ResourceLocation location() {
        return location;
    }

    /** The key of its registry. */
    public ResourceKey<net.minecraft.core.Registry<T>> registryKey() {
        return createRegistryKey(registryName);
    }

    public ResourceLocation registry() {
        return registryName;
    }

    @Override
    public int compareTo(ResourceKey<?> other) {
        int c = registryName.compareTo(other.registryName);
        return c != 0 ? c : location.compareTo(other.location);
    }
}
