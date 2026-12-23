package net.neoforged.neoforge.attachment;

import com.mojang.serialization.Codec;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.nbt.Tag;
import net.neoforged.neoforge.common.util.INBTSerializable;

/**
 * The stand-in for NeoForge's AttachmentType: a kind of data a mod attaches to a level, a chunk, an entity or a block
 * entity, with what makes one for a holder that has none, and how it is saved (AttachmentHolder.serializeAttachments; observed:
 * probe/AttachmentProbe.java). How it is copied is kept, not run.
 */
public final class AttachmentType<T> {
    final Function<IAttachmentHolder, T> defaultValueSupplier;
    /** How it is saved; null when it isn't. */
    final IAttachmentSerializer<?, T> serializer;
    final boolean copyOnDeath;
    final IAttachmentCopyHandler<T> copyHandler;

    private AttachmentType(Builder<T> builder) {
        defaultValueSupplier = builder.defaultValueSupplier;
        serializer = builder.serializer;
        copyOnDeath = builder.copyOnDeath;
        copyHandler = builder.copyHandler;
    }

    public static <T> Builder<T> builder(Supplier<T> defaultValueSupplier) {
        return builder(holder -> defaultValueSupplier.get());
    }

    public static <T> Builder<T> builder(Function<IAttachmentHolder, T> defaultValueConstructor) {
        return new Builder<>(defaultValueConstructor);
    }

    public static <S extends Tag, T extends INBTSerializable<S>> Builder<T> serializable(Supplier<T> defaultValueSupplier) {
        return serializable(holder -> defaultValueSupplier.get());
    }

    public static <S extends Tag, T extends INBTSerializable<S>> Builder<T> serializable(Function<IAttachmentHolder, T> defaultValueConstructor) {
        return builder(defaultValueConstructor).serialize(new IAttachmentSerializer<S, T>() {
            @Override
            public T read(IAttachmentHolder holder, S tag, net.minecraft.core.HolderLookup.Provider provider) {
                T made = defaultValueConstructor.apply(holder);
                made.deserializeNBT(provider, tag);
                return made;
            }

            @Override
            public S write(T attachment, net.minecraft.core.HolderLookup.Provider provider) {
                return attachment.serializeNBT(provider);
            }
        });
    }

    /** The stand-in for AttachmentType.Builder. */
    public static class Builder<T> {
        private final Function<IAttachmentHolder, T> defaultValueSupplier;
        private IAttachmentSerializer<?, T> serializer;
        private boolean copyOnDeath;
        private IAttachmentCopyHandler<T> copyHandler;

        private Builder(Function<IAttachmentHolder, T> defaultValueSupplier) {
            this.defaultValueSupplier = defaultValueSupplier;
        }

        public Builder<T> serialize(IAttachmentSerializer<?, T> serializer) {
            Objects.requireNonNull(serializer);
            if (this.serializer != null) throw new IllegalStateException("Serializer already set");
            this.serializer = serializer;
            return this;
        }

        public Builder<T> serialize(Codec<T> codec) {
            return serialize(codec, value -> true);
        }

        public Builder<T> serialize(Codec<T> codec, Predicate<? super T> shouldSerialize) {
            Objects.requireNonNull(codec);
            return serialize(new IAttachmentSerializer<Tag, T>() {
                @Override
                public T read(IAttachmentHolder holder, Tag tag, net.minecraft.core.HolderLookup.Provider provider) {
                    return codec.parse(provider.createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), tag).getOrThrow();
                }

                @Override
                public Tag write(T attachment, net.minecraft.core.HolderLookup.Provider provider) {
                    if (!shouldSerialize.test(attachment)) return null;
                    return codec.encodeStart(provider.createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), attachment).getOrThrow();
                }
            });
        }

        public Builder<T> copyOnDeath() {
            if (serializer == null) throw new IllegalStateException("copyOnDeath requires a serializer");
            copyOnDeath = true;
            return this;
        }

        public Builder<T> copyHandler(IAttachmentCopyHandler<T> cloner) {
            Objects.requireNonNull(cloner);
            if (serializer == null) throw new IllegalStateException("copyHandler requires a serializer");
            copyHandler = cloner;
            return this;
        }

        public AttachmentType<T> build() {
            return new AttachmentType<>(this);
        }
    }
}
