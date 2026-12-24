package net.minecraft.network.syncher;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/** The stand-in for the game's EntityDataSerializer: how a kind of entity data goes to the clients (its codec, which doesn't run) and is copied. */
public interface EntityDataSerializer<T> {
    StreamCodec<? super RegistryFriendlyByteBuf, T> codec();

    default EntityDataAccessor<T> createAccessor(int id) {
        return new EntityDataAccessor<>(id, this);
    }

    T copy(T value);

    static <T> EntityDataSerializer<T> forValueType(StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
        return (ForValueType<T>) () -> codec;
    }

    /** The stand-in for EntityDataSerializer.ForValueType: of values that never change, given as they are. */
    interface ForValueType<T> extends EntityDataSerializer<T> {
        @Override
        default T copy(T value) {
            return value;
        }
    }
}
