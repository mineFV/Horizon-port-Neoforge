package net.neoforged.neoforge.attachment;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * The stand-in for NeoForge's AttachmentHolder: the data attached to it, by type, one made the first time it is asked for
 * (observed). A level, a chunk, an entity or a block entity saves its own with it, which isn't modelled: nothing can be
 * attached to one (horizonKeeps), so none has any.
 */
public abstract class AttachmentHolder implements IAttachmentHolder {
    private Map<AttachmentType<?>, Object> attachments;

    public AttachmentHolder() {}

    /** Whether data attached here lasts as long as in the game. */
    protected boolean horizonKeeps() {
        return true;
    }

    private Map<AttachmentType<?>, Object> all() {
        if (!horizonKeeps()) throw new UnsupportedOperationException("the data attached to " + getClass().getSimpleName() + " isn't modelled: nothing would save it (horizon-port-neoforge)");
        if (attachments == null) attachments = new IdentityHashMap<>(4);
        return attachments;
    }

    @Override
    public final boolean hasAttachments() {
        return attachments != null && !attachments.isEmpty();
    }

    @Override
    public final boolean hasData(AttachmentType<?> type) {
        Objects.requireNonNull(type);
        return attachments != null && attachments.containsKey(type);
    }

    @Override
    @SuppressWarnings("unchecked")
    public final <T> T getData(AttachmentType<T> type) {
        Objects.requireNonNull(type);
        Map<AttachmentType<?>, Object> all = all();
        T data = (T) all.get(type);
        if (data == null) {
            data = type.defaultValueSupplier.apply(this);
            all.put(type, data);
        }
        return data;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getExistingDataOrNull(AttachmentType<T> type) {
        Objects.requireNonNull(type);
        return attachments == null ? null : (T) attachments.get(type);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T setData(AttachmentType<T> type, T data) {
        Objects.requireNonNull(type);
        Objects.requireNonNull(data);
        return (T) all().put(type, data);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T removeData(AttachmentType<T> type) {
        Objects.requireNonNull(type);
        return attachments == null ? null : (T) attachments.remove(type);
    }
}
