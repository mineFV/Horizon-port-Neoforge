package net.minecraft.core;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.HorizonCodecs;
import com.mojang.serialization.Lifecycle;
import net.minecraft.resources.ResourceLocation;

/**
 * Not the game's: a registry's codecs of its values by their ids (Registry.byNameCodec, holderByNameCodec), observed
 * (RegistryCodecProbe): an id (ResourceLocation.CODEC), read as what the registry holds under it, stable, or "Unknown
 * registry key in " its key and the id; written as the id of a value it holds, "Unregistered holder in " its key and the
 * value's holder otherwise. A new codec each time, as the game's.
 */
final class HorizonRegistryCodecs {
    private HorizonRegistryCodecs() {}

    static <T> Codec<T> byName(Registry<T> registry) {
        return references(registry).flatComapMap(Holder.Reference::value, value -> reference(registry, registry.wrapAsHolder(value)));
    }

    static <T> Codec<Holder<T>> holderByName(Registry<T> registry) {
        return references(registry).flatComapMap(holder -> (Holder<T>) holder, holder -> reference(registry, holder));
    }

    private static <T> Codec<Holder.Reference<T>> references(Registry<T> registry) {
        Codec<Holder.Reference<T>> byId = ResourceLocation.CODEC.comapFlatMap(id -> registry.getHolder(id).map(DataResult::success)
                .orElseGet(() -> DataResult.error(() -> "Unknown registry key in " + registry.key() + ": " + id)), holder -> holder.key().location());
        return HorizonCodecs.withLifecycle(byId, holder -> Lifecycle.stable(), holder -> Lifecycle.stable());
    }

    private static <T> DataResult<Holder.Reference<T>> reference(Registry<T> registry, Holder<T> holder) {
        if (holder instanceof Holder.Reference<T> reference) return DataResult.success(reference);
        if (holder instanceof net.neoforged.neoforge.registries.DeferredHolder<?, ?> deferred) {
            java.util.Optional<Holder.Reference<T>> own = registry.getHolder(deferred.getId());
            if (own.isPresent()) return DataResult.success(own.get());
        }
        return DataResult.error(() -> "Unregistered holder in " + registry.key() + ": " + holder);
    }
}
