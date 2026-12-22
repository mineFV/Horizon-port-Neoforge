package net.minecraft.resources;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;

/**
 * The stand-in for the game's RegistryFixedCodec: a registry's holders by their ids, looked up in the ops' registries
 * (RegistryOps), without which it can't be. Observed (RegistryCodecProbe).
 */
public final class RegistryFixedCodec<E> implements Codec<Holder<E>> {
    private final ResourceKey<? extends net.minecraft.core.Registry<E>> registryKey;

    private RegistryFixedCodec(ResourceKey<? extends net.minecraft.core.Registry<E>> registryKey) {
        this.registryKey = registryKey;
    }

    public static <E> RegistryFixedCodec<E> create(ResourceKey<? extends net.minecraft.core.Registry<E>> registryKey) {
        return new RegistryFixedCodec<>(registryKey);
    }

    @Override
    public <T> DataResult<T> encode(Holder<E> holder, DynamicOps<T> ops, T prefix) {
        if (ops instanceof RegistryOps<?> registries && registries.<E>owner(registryKey).isPresent()) {
            Optional<ResourceKey<E>> key = holder.unwrapKey();
            if (key.isPresent()) return ResourceLocation.CODEC.encode(key.get().location(), ops, prefix);
            return DataResult.error(() -> "Elements from registry " + registryKey + " can't be serialized to a value");
        }
        return DataResult.error(() -> "Can't access registry " + registryKey);
    }

    @Override
    public <T> DataResult<Pair<Holder<E>, T>> decode(DynamicOps<T> ops, T input) {
        if (ops instanceof RegistryOps<?> registries) {
            Optional<HolderGetter<E>> getter = registries.getter(registryKey);
            if (getter.isPresent()) {
                return ResourceLocation.CODEC.decode(ops, input).flatMap(read -> {
                    ResourceLocation id = read.getFirst();
                    Optional<Holder.Reference<E>> found = getter.get().get(ResourceKey.<E>create(registryKey, id));
                    if (found.isEmpty()) return DataResult.error(() -> "Failed to get element " + id);
                    return DataResult.success(Pair.of((Holder<E>) found.get(), read.getSecond()));
                });
            }
        }
        return DataResult.error(() -> "Can't access registry " + registryKey);
    }

    @Override
    public String toString() {
        return "RegistryFixedCodec[" + registryKey + "]";
    }
}
