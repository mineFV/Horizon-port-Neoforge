package net.minecraft.network.syncher;

/** The stand-in for the game's SyncedDataHolder: what is told when a value it shows its clients changes. */
public interface SyncedDataHolder {
    void onSyncedDataUpdated(EntityDataAccessor<?> dataAccessor);

    void onSyncedDataUpdated(java.util.List<SynchedEntityData.DataValue<?>> newData);
}
