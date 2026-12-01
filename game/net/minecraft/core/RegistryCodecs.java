package net.minecraft.core;

/** The stand-in for the game's RegistryCodecs: its codecs made, as the game's codecs are here (HorizonCodecs); running them refuses. */
public class RegistryCodecs {
    public RegistryCodecs() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.core.RegistryCodecs.<init>");
    }
    public static com.mojang.serialization.Codec homogeneousList(net.minecraft.resources.ResourceKey registryKey, com.mojang.serialization.Codec elementCodec) {
        return com.mojang.serialization.HorizonCodecs.game("RegistryCodecs.homogeneousList[" + registryKey + "]");
    }
}
