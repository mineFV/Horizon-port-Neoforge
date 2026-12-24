package net.minecraft.network.syncher;

import java.util.function.UnaryOperator;
import net.minecraft.network.codec.StreamCodec;

/** Not the game's: how data that change in place are shown the clients: a copy of them. */
record HorizonCopied<T>(StreamCodec<Object, T> codec, UnaryOperator<T> copier) implements EntityDataSerializer<T> {
    @Override
    public T copy(T value) {
        return copier.apply(value);
    }
}
