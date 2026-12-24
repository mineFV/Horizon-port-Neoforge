package net.neoforged.neoforge.common.util;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class FriendlyByteBufUtil {
    public FriendlyByteBufUtil() {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.common.util.FriendlyByteBufUtil.<init>");
    }
    public static byte[] writeCustomData(java.util.function.Consumer<net.minecraft.network.RegistryFriendlyByteBuf> p0, net.minecraft.core.RegistryAccess p1) {
        net.minecraft.network.RegistryFriendlyByteBuf buffer = new net.minecraft.network.RegistryFriendlyByteBuf(new net.minecraft.network.FriendlyByteBuf(null), p1);
        p0.accept(buffer);
        return buffer.horizonValues.bytes();
    }
}
