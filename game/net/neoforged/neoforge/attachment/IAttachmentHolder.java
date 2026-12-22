package net.neoforged.neoforge.attachment;

import java.util.Optional;
import java.util.function.Supplier;

/** The stand-in for NeoForge's IAttachmentHolder: what data can be attached to; by a type, or by what gives it. */
public interface IAttachmentHolder {
    boolean hasAttachments();

    boolean hasData(AttachmentType<?> type);

    default <T> boolean hasData(Supplier<AttachmentType<T>> type) {
        return hasData(type.get());
    }

    <T> T getData(AttachmentType<T> type);

    default <T> T getData(Supplier<AttachmentType<T>> type) {
        return getData(type.get());
    }

    default <T> Optional<T> getExistingData(AttachmentType<T> type) {
        return hasData(type) ? Optional.of(getData(type)) : Optional.empty();
    }

    default <T> Optional<T> getExistingData(Supplier<AttachmentType<T>> type) {
        return getExistingData(type.get());
    }

    default <T> T getExistingDataOrNull(AttachmentType<T> type) {
        return hasData(type) ? getData(type) : null;
    }

    default <T> T getExistingDataOrNull(Supplier<AttachmentType<T>> type) {
        return getExistingDataOrNull(type.get());
    }

    <T> T setData(AttachmentType<T> type, T data);

    default <T> T setData(Supplier<AttachmentType<T>> type, T data) {
        return setData(type.get(), data);
    }

    <T> T removeData(AttachmentType<T> type);

    default <T> T removeData(Supplier<AttachmentType<T>> type) {
        return removeData(type.get());
    }
}
