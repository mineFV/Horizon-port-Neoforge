package net.neoforged.neoforge.attachment;

import net.minecraft.core.HolderLookup;

/** The stand-in for NeoForge's IAttachmentCopyHandler: how the data of a type is copied from one holder to another. */
@FunctionalInterface
public interface IAttachmentCopyHandler<T> {
    T copy(T attachment, IAttachmentHolder holder, HolderLookup.Provider provider);
}
