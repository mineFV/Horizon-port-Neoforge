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
 * entity, with what makes one for a holder that has none. How it is saved and copied is kept, not run (AttachmentHolder).
 */
public final class AttachmentType<T> {
    final Function<IAttachmentHolder, T> defaultValueSupplier;
    final Object saved;
    final boolean copyOnDeath;
    final IAttachmentCopyHandler<T> copyHandler;

    private AttachmentType(Builder<T> builder) {
        defaultValueSupplier = builder.defaultValueSupplier;
        saved = builder.saved;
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
        Builder<T> builder = builder(defaultValueConstructor);
        builder.saved = "its own NBT";
        return builder;
    }

    /** The stand-in for AttachmentType.Builder. */
    public static class Builder<T> {
        private final Function<IAttachmentHolder, T> defaultValueSupplier;
        private Object saved;
        private boolean copyOnDeath;
        private IAttachmentCopyHandler<T> copyHandler;

        private Builder(Function<IAttachmentHolder, T> defaultValueSupplier) {
            this.defaultValueSupplier = defaultValueSupplier;
        }

        public Builder<T> serialize(IAttachmentSerializer<?, T> serializer) {
            Objects.requireNonNull(serializer);
            if (saved != null) throw new IllegalStateException("Serializer already set");
            saved = serializer;
            return this;
        }

        public Builder<T> serialize(Codec<T> codec) {
            return serialize(codec, value -> true);
        }

        public Builder<T> serialize(Codec<T> codec, Predicate<? super T> shouldSerialize) {
            Objects.requireNonNull(codec);
            if (saved != null) throw new IllegalStateException("Serializer already set");
            saved = codec;
            return this;
        }

        public Builder<T> copyOnDeath() {
            if (saved == null) throw new IllegalStateException("copyOnDeath requires a serializer");
            copyOnDeath = true;
            return this;
        }

        public Builder<T> copyHandler(IAttachmentCopyHandler<T> cloner) {
            Objects.requireNonNull(cloner);
            if (saved == null) throw new IllegalStateException("copyHandler requires a serializer");
            copyHandler = cloner;
            return this;
        }

        public AttachmentType<T> build() {
            return new AttachmentType<>(this);
        }
    }
}
