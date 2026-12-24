package io.netty.buffer;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public final class Unpooled {
    public Unpooled() {
        throw net.minecraft.HorizonRefused.of("io.netty.buffer.Unpooled.<init>");
    }
    public static io.netty.buffer.ByteBuf buffer() {
        return new net.minecraft.network.FriendlyByteBuf(null);
    }

    public static io.netty.buffer.ByteBuf wrappedBuffer(byte[] p0) {
        net.minecraft.network.FriendlyByteBuf buffer = new net.minecraft.network.FriendlyByteBuf(null);
        buffer.horizonValues = HorizonValues.of(p0);
        return buffer;
    }
}
