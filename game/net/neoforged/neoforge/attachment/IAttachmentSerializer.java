package net.neoforged.neoforge.attachment;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.Tag;

/** The stand-in for NeoForge's IAttachmentSerializer: how the data of a type is saved and read back. */
public interface IAttachmentSerializer<S extends Tag, T> {
    T read(IAttachmentHolder holder, S tag, HolderLookup.Provider provider);

    S write(T attachment, HolderLookup.Provider provider);
}
