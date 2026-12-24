package mekanism.common.inventory.container.sync;

/** Mekanism's (MIT): a value a menu tells its client. Signatures only (apis/README.md). */
public interface ISyncableData {
    DirtyType isDirty();

    mekanism.common.network.to_client.container.property.PropertyData getPropertyData(net.minecraft.core.RegistryAccess registryAccess, short property, DirtyType dirtyType);

    enum DirtyType { CLEAN, SIZE, DIRTY }
}
