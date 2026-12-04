package net.minecraft.resources;

/**
 * The stand-in for the game's RegistryFileCodec: made by create as the game makes it (inline elements allowed); what it
 * encodes and decodes refuses, as every game codec's does here (HorizonCodecs).
 */
public final class RegistryFileCodec implements com.mojang.serialization.Codec {
    private final net.minecraft.resources.ResourceKey registryKey;
    private final com.mojang.serialization.Codec elementCodec;
    private final boolean allowInline;

    private RegistryFileCodec(net.minecraft.resources.ResourceKey registryKey, com.mojang.serialization.Codec elementCodec, boolean allowInline) {
        this.registryKey = registryKey;
        this.elementCodec = elementCodec;
        this.allowInline = allowInline;
    }
    public static net.minecraft.resources.RegistryFileCodec create(net.minecraft.resources.ResourceKey registryKey, com.mojang.serialization.Codec elementCodec) {
        return new RegistryFileCodec(registryKey, elementCodec, true);
    }
    public java.lang.String toString() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.resources.RegistryFileCodec.toString");
    }

    public com.mojang.serialization.DataResult encode(Object input, com.mojang.serialization.DynamicOps ops, Object prefix) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.resources.RegistryFileCodec.encode");
    }

    public com.mojang.serialization.DataResult decode(com.mojang.serialization.DynamicOps ops, Object input) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.resources.RegistryFileCodec.decode");
    }
}
