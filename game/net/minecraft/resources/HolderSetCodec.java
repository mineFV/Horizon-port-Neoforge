package net.minecraft.resources;

import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.tags.TagKey;
import net.neoforged.neoforge.registries.holdersets.ICustomHolderSet;

/**
 * The stand-in for the game's HolderSetCodec, as NeoForge has it: a set of a registry's holders, written as a tag's
 * "#id", a list of its elements or (unless only lists are taken) its one element alone; without the ops' registries,
 * the list alone. Observed (RegistryCodecProbe), its errors naming what each way of reading said. NeoForge's own kinds
 * of sets (a map with their type) aren't modelled: reading one refuses.
 */
public class HolderSetCodec<E> implements Codec<HolderSet<E>> {
    private final ResourceKey<? extends net.minecraft.core.Registry<E>> registryKey;
    private final Codec<List<Holder<E>>> list;
    private final Codec<Either<ICustomHolderSet<E>, Either<TagKey<E>, List<Holder<E>>>>> withRegistries;

    private HolderSetCodec(ResourceKey<? extends net.minecraft.core.Registry<E>> registryKey, Codec<Holder<E>> element, boolean onlyLists) {
        this.registryKey = registryKey;
        this.list = element.listOf();
        Codec<List<Holder<E>>> listed = onlyLists ? list : Codec.either(list, element).xmap(
                either -> either.map(several -> several, List::of),
                several -> several.size() == 1 ? Either.right(several.get(0)) : Either.left(several));
        this.withRegistries = Codec.either(HorizonHolderSets.<E>custom(), Codec.either(TagKey.<E>hashedCodec(registryKey), listed));
    }

    public static <E> Codec<HolderSet<E>> create(ResourceKey<? extends net.minecraft.core.Registry<E>> registryKey, Codec<Holder<E>> element, boolean onlyLists) {
        return new HolderSetCodec<>(registryKey, element, onlyLists);
    }

    @Override
    public <T> DataResult<Pair<HolderSet<E>, T>> decode(DynamicOps<T> ops, T input) {
        if (ops instanceof RegistryOps<?> registries) {
            Optional<HolderGetter<E>> getter = registries.getter(registryKey);
            if (getter.isPresent()) {
                return withRegistries.decode(ops, input).flatMap(read -> read.getFirst()
                        .map(custom -> DataResult.success((HolderSet<E>) custom), plain -> plain.map(tag -> tagged(getter.get(), tag), several -> DataResult.success((HolderSet<E>) HolderSet.direct(several))))
                        .map(set -> Pair.of(set, read.getSecond())));
            }
        }
        return list.decode(ops, input).flatMap(read -> DataResult.success(Pair.of((HolderSet<E>) HolderSet.direct(read.getFirst()), read.getSecond())));
    }

    private DataResult<HolderSet<E>> tagged(HolderGetter<E> getter, TagKey<E> tag) {
        Optional<HolderSet.Named<E>> named = getter.get(tag);
        if (named.isPresent()) return DataResult.success(named.get());
        return DataResult.error(() -> "Missing tag: '" + tag.location() + "' in '" + tag.registry().location() + "'");
    }

    @Override
    public <T> DataResult<T> encode(HolderSet<E> set, DynamicOps<T> ops, T prefix) {
        if (ops instanceof RegistryOps<?> registries && registries.owner(registryKey).isPresent()) {
            if (set instanceof ICustomHolderSet<E> custom) return withRegistries.encode(Either.left(custom), ops, prefix);
            return withRegistries.encode(Either.right(set.unwrap()), ops, prefix);
        }
        return list.encode(set.stream().toList(), ops, prefix);
    }
}
