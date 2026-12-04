package net.minecraft.core.component;

/** Not the game's: a codec of no behaviour, which only says a type of DataComponents is persistent; running it refuses. */
final class HorizonCodec<A> implements com.mojang.serialization.Codec<A> {
    @Override
    public <T> com.mojang.serialization.DataResult<T> encode(A input, com.mojang.serialization.DynamicOps<T> ops, T prefix) {
        throw new UnsupportedOperationException("the codec of a game's component type isn't modelled (horizon-port-neoforge)");
    }

    @Override
    public <T> com.mojang.serialization.DataResult<com.mojang.datafixers.util.Pair<A, T>> decode(com.mojang.serialization.DynamicOps<T> ops, T input) {
        throw new UnsupportedOperationException("the codec of a game's component type isn't modelled (horizon-port-neoforge)");
    }
}
