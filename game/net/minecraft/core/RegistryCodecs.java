package net.minecraft.core;

import com.mojang.serialization.Codec;
import net.minecraft.resources.HolderSetCodec;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.resources.ResourceKey;

/** The stand-in for the game's RegistryCodecs: a registry's sets of holders by their ids; those with a codec of the values are made, and refuse when run. */
public class RegistryCodecs {
    public RegistryCodecs() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.core.RegistryCodecs.<init>");
    }

    /** Observed (RegistryCodecProbe): a list, one element alone, or a tag. */
    public static <E> Codec<HolderSet<E>> homogeneousList(ResourceKey<? extends net.minecraft.core.Registry<E>> registryKey) {
        return homogeneousList(registryKey, false);
    }

    public static <E> Codec<HolderSet<E>> homogeneousList(ResourceKey<? extends net.minecraft.core.Registry<E>> registryKey, boolean onlyLists) {
        return HolderSetCodec.create(registryKey, RegistryFixedCodec.create(registryKey), onlyLists);
    }

    public static <E> Codec<HolderSet<E>> homogeneousList(ResourceKey<? extends net.minecraft.core.Registry<E>> registryKey, Codec<E> elementCodec) {
        return com.mojang.serialization.HorizonCodecs.game("RegistryCodecs.homogeneousList[" + registryKey + "]");
    }
}
