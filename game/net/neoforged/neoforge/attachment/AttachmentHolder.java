package net.neoforged.neoforge.attachment;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * The stand-in for NeoForge's AttachmentHolder: the data attached to it, by type, one made the first time it is asked for
 * (observed). A server's level saves its own with its world, and a player's are kept there too (HorizonBridge.savedData). A chunk,
 * another entity or a block entity saves its own in the game, which isn't modelled: nothing can be attached to one (horizonKeeps), so none has any.
 */
public abstract class AttachmentHolder implements IAttachmentHolder {
    /** The key they are saved under in what a holder saves. */
    public static final String ATTACHMENTS_NBT_KEY = "neoforge:attachments";

    private Map<AttachmentType<?>, Object> attachments;

    public AttachmentHolder() {}

    /** Whether data attached here lasts as long as in the game. */
    protected boolean horizonKeeps() {
        return true;
    }

    /** Not NeoForge's: whose data this one's is: its own, or another's it is the client's side of. */
    protected AttachmentHolder horizonShares() {
        return this;
    }

    /** Not NeoForge's: nothing attached any more, its world gone. */
    protected final void horizonDetached() {
        attachments = null;
    }

    private Map<AttachmentType<?>, Object> all() {
        if (!horizonKeeps()) throw new UnsupportedOperationException("the data attached to " + getClass().getSimpleName() + " isn't modelled: nothing would save it (horizon-port-neoforge)");
        if (attachments == null) attachments = new IdentityHashMap<>(4);
        return attachments;
    }

    @Override
    public final boolean hasAttachments() {
        if (horizonShares() != this) return horizonShares().hasAttachments();
        return attachments != null && !attachments.isEmpty();
    }

    @Override
    public final boolean hasData(AttachmentType<?> type) {
        Objects.requireNonNull(type);
        if (horizonShares() != this) return horizonShares().hasData(type);
        return attachments != null && attachments.containsKey(type);
    }

    @Override
    @SuppressWarnings("unchecked")
    public final <T> T getData(AttachmentType<T> type) {
        Objects.requireNonNull(type);
        if (horizonShares() != this) return horizonShares().getData(type);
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
        if (horizonShares() != this) return horizonShares().getExistingDataOrNull(type);
        return attachments == null ? null : (T) attachments.get(type);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T setData(AttachmentType<T> type, T data) {
        Objects.requireNonNull(type);
        Objects.requireNonNull(data);
        if (horizonShares() != this) return horizonShares().setData(type, data);
        return (T) all().put(type, data);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T removeData(AttachmentType<T> type) {
        Objects.requireNonNull(type);
        if (horizonShares() != this) return horizonShares().removeData(type);
        return attachments == null ? null : (T) attachments.remove(type);
    }

    private static final net.minecraft.resources.ResourceKey<?> TYPES = net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.ATTACHMENT_TYPES;

    /** The name a type is registered under; null when it isn't. */
    private static net.minecraft.resources.ResourceLocation name(AttachmentType<?> type) {
        for (net.minecraft.resources.ResourceKey<?> key : net.neoforged.neoforge.registries.HorizonRegistries.registeredKeys(TYPES)) {
            if (net.neoforged.neoforge.registries.HorizonRegistries.get(key) == type) return key.location();
        }
        return null;
    }

    private static AttachmentType<?> type(String name) {
        net.minecraft.resources.ResourceLocation id = net.minecraft.resources.ResourceLocation.tryParse(name);
        if (id == null) return null;
        for (net.minecraft.resources.ResourceKey<?> key : net.neoforged.neoforge.registries.HorizonRegistries.registeredKeys(TYPES)) {
            if (key.location().equals(id)) return (AttachmentType<?>) net.neoforged.neoforge.registries.HorizonRegistries.get(key);
        }
        return null;
    }

    /**
     * Observed (probe/AttachmentProbe.java): what is attached whose type says how it is saved, each under its type's name; what a type
     * saves nothing of is left out, and null comes back when nothing is saved.
     */
    @SuppressWarnings("unchecked")
    public final net.minecraft.nbt.CompoundTag serializeAttachments(net.minecraft.core.HolderLookup.Provider provider) {
        if (attachments == null) return null;
        net.minecraft.nbt.CompoundTag out = null;
        for (Map.Entry<AttachmentType<?>, Object> e : attachments.entrySet()) {
            IAttachmentSerializer<?, Object> serializer = (IAttachmentSerializer<?, Object>) e.getKey().serializer;
            net.minecraft.nbt.Tag saved = serializer == null ? null : serializer.write(e.getValue(), provider);
            if (saved == null) continue;
            if (out == null) out = new net.minecraft.nbt.CompoundTag();
            out.put(String.valueOf(name(e.getKey())), saved);
        }
        return out;
    }

    /**
     * Not NeoForge's: what is attached to `from` whose type says how it is saved, attached here too, as when a player's new body takes over from the one
     * before (observed: essais' explore PlayerData): all of it when they left the End, those of a type kept through death when they died.
     */
    @SuppressWarnings("unchecked")
    protected final void horizonCopied(AttachmentHolder from, boolean death, net.minecraft.core.HolderLookup.Provider provider) {
        if (from.attachments == null) return;
        for (Map.Entry<AttachmentType<?>, Object> e : from.attachments.entrySet()) {
            AttachmentType<Object> type = (AttachmentType<Object>) e.getKey();
            if (type.serializer == null || death && !type.copyOnDeath) continue;
            Object copy;
            if (type.copyHandler != null) copy = type.copyHandler.copy(e.getValue(), exposed(), provider);
            else {
                IAttachmentSerializer<net.minecraft.nbt.Tag, Object> serializer = (IAttachmentSerializer<net.minecraft.nbt.Tag, Object>) (Object) type.serializer;
                net.minecraft.nbt.Tag saved = serializer.write(e.getValue(), provider);
                copy = saved == null ? null : serializer.read(exposed(), saved, provider);
            }
            if (copy != null) all().put(type, copy);
        }
    }

    /** Whom a type's serializer is told it is attached to. */
    IAttachmentHolder exposed() {
        return this;
    }

    /** Observed: each read back by its type; one of no such type, of one not saved, or that can't be read is passed by, said. */
    @SuppressWarnings("unchecked")
    protected final void deserializeAttachments(net.minecraft.core.HolderLookup.Provider provider, net.minecraft.nbt.CompoundTag tag) {
        for (String name : tag.getAllKeys()) {
            AttachmentType<?> type = type(name);
            IAttachmentSerializer<net.minecraft.nbt.Tag, Object> serializer = type == null ? null : (IAttachmentSerializer<net.minecraft.nbt.Tag, Object>) type.serializer;
            if (serializer == null) {
                com.mojang.logging.LogUtils.getLogger().error("the data attached as {} isn't read: {}", name, type == null ? "no such type" : "its type isn't saved");
                continue;
            }
            try {
                all().put(type, serializer.read(exposed(), tag.get(name), provider));
            } catch (Exception e) {
                com.mojang.logging.LogUtils.getLogger().error("the data attached as {} couldn't be read", name, e);
            }
        }
    }

    /** One a holder keeps in a field, whose types' serializers are told of that holder. */
    public static class AsField extends AttachmentHolder {
        private final IAttachmentHolder exposed;

        public AsField(IAttachmentHolder exposed) {
            this.exposed = exposed;
        }

        @Override
        IAttachmentHolder exposed() {
            return exposed;
        }

        public void deserializeInternal(net.minecraft.core.HolderLookup.Provider provider, net.minecraft.nbt.CompoundTag tag) {
            deserializeAttachments(provider, tag);
        }
    }
}
