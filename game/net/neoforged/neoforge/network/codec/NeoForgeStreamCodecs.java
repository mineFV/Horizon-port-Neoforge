package net.neoforged.neoforge.network.codec;

import java.util.function.Function;
import net.minecraft.network.codec.HorizonStreamCodecs;
import net.minecraft.network.codec.StreamCodec;

/** The stand-in for NeoForge's NeoForgeStreamCodecs: codecs of the network, made as NeoForge makes them (HorizonStreamCodecs). */
public final class NeoForgeStreamCodecs {
    private NeoForgeStreamCodecs() {}

    public static <B, V> StreamCodec<B, V> lazy(java.util.function.Supplier<StreamCodec<B, V>> codec) {
        return new HorizonStreamCodecs.Made<>((buffer, value) -> codec.get().encode(buffer, value), buffer -> codec.get().decode(buffer));
    }

    public static <B extends net.minecraft.network.FriendlyByteBuf, V extends Enum<V>> StreamCodec<B, V> enumCodec(Class<V> type) {
        return new HorizonStreamCodecs.Made<>((buffer, value) -> buffer.writeEnum(value), buffer -> buffer.readEnum(type));
    }

    public static <B, C, T1, T2, T3, T4, T5, T6, T7> StreamCodec<B, C> composite(StreamCodec<? super B, T1> c1, Function<C, T1> g1, StreamCodec<? super B, T2> c2, Function<C, T2> g2,
            StreamCodec<? super B, T3> c3, Function<C, T3> g3, StreamCodec<? super B, T4> c4, Function<C, T4> g4, StreamCodec<? super B, T5> c5, Function<C, T5> g5,
            StreamCodec<? super B, T6> c6, Function<C, T6> g6, StreamCodec<? super B, T7> c7, Function<C, T7> g7, com.mojang.datafixers.util.Function7<T1, T2, T3, T4, T5, T6, T7, C> make) {
        return new HorizonStreamCodecs.Made<>((buffer, value) -> {
            c1.encode(buffer, g1.apply(value));
            c2.encode(buffer, g2.apply(value));
            c3.encode(buffer, g3.apply(value));
            c4.encode(buffer, g4.apply(value));
            c5.encode(buffer, g5.apply(value));
            c6.encode(buffer, g6.apply(value));
            c7.encode(buffer, g7.apply(value));
        }, buffer -> {
            T1 v1 = c1.decode(buffer);
            T2 v2 = c2.decode(buffer);
            T3 v3 = c3.decode(buffer);
            T4 v4 = c4.decode(buffer);
            T5 v5 = c5.decode(buffer);
            T6 v6 = c6.decode(buffer);
            T7 v7 = c7.decode(buffer);
            return make.apply(v1, v2, v3, v4, v5, v6, v7);
        });
    }
}
