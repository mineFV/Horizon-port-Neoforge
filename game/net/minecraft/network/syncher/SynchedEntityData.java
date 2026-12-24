package net.minecraft.network.syncher;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * The stand-in for the game's SynchedEntityData: what an entity of the mod's shows its clients, value by value (observed:
 * probe/OwnEntityProbe). The game's own data (its first numbers) are Horizon's: none are here.
 */
public class SynchedEntityData {
    private final SyncedDataHolder entity;
    private final DataItem<?>[] itemsById;
    private boolean isDirty;

    SynchedEntityData(SyncedDataHolder entity, DataItem<?>[] itemsById) {
        this.entity = entity;
        this.itemsById = itemsById;
    }

    /** The class's next number. */
    public static <T> EntityDataAccessor<T> defineId(Class<? extends SyncedDataHolder> clazz, EntityDataSerializer<T> serializer) {
        return serializer.createAccessor(HorizonDataNumbers.next(clazz));
    }

    @SuppressWarnings("unchecked")
    private <T> DataItem<T> getItem(EntityDataAccessor<T> key) {
        DataItem<?> item = itemsById[key.id()];
        if (item == null) throw new UnsupportedOperationException("the game's own entity data " + key.id() + " isn't modelled (horizon-port-neoforge)");
        return (DataItem<T>) item;
    }

    public <T> T get(EntityDataAccessor<T> key) {
        return getItem(key).getValue();
    }

    public <T> void set(EntityDataAccessor<T> key, T value) {
        set(key, value, false);
    }

    /** Observed: the entity is told once its value is the new one, and of none that is the same, but forced. */
    public <T> void set(EntityDataAccessor<T> key, T value, boolean force) {
        DataItem<T> item = getItem(key);
        if (!force && Objects.equals(value, item.getValue())) return;
        item.setValue(value);
        entity.onSyncedDataUpdated(key);
        item.setDirty(true);
        isDirty = true;
    }

    public boolean isDirty() {
        return isDirty;
    }

    /** What changed since it was last asked; null for nothing (observed). */
    public List<DataValue<?>> packDirty() {
        if (!isDirty) return null;
        isDirty = false;
        List<DataValue<?>> changed = new ArrayList<>();
        for (DataItem<?> item : itemsById) {
            if (item == null || !item.isDirty()) continue;
            item.setDirty(false);
            changed.add(item.value());
        }
        return changed;
    }

    /** Those that aren't what they were defined as; null for none (observed). */
    public List<DataValue<?>> getNonDefaultValues() {
        List<DataValue<?>> changed = null;
        for (DataItem<?> item : itemsById) {
            if (item == null || item.isSetToDefault()) continue;
            if (changed == null) changed = new ArrayList<>();
            changed.add(item.value());
        }
        return changed;
    }

    /** The stand-in for SynchedEntityData.Builder: each of the class's own data, given its first value once. */
    public static class Builder {
        private final SyncedDataHolder entity;
        private final DataItem<?>[] itemsById;

        public Builder(SyncedDataHolder entity) {
            this.entity = entity;
            this.itemsById = new DataItem<?>[HorizonDataNumbers.own(entity.getClass()) ? HorizonDataNumbers.count(entity.getClass()) : 0];
        }

        public <T> Builder define(EntityDataAccessor<T> accessor, T value) {
            int id = accessor.id();
            if (id > itemsById.length) throw new IllegalArgumentException("Data value id is too big with " + id + "! (Max is " + itemsById.length + ")");
            if (itemsById[id] != null) throw new IllegalArgumentException("Duplicate id value for " + id + "!");
            itemsById[id] = new DataItem<>(accessor, value);
            return this;
        }

        public SynchedEntityData build() {
            for (int i = itemsById.length == 0 ? 0 : HorizonDataNumbers.game(entity.getClass()); i < itemsById.length; i++) {
                if (itemsById[i] == null) throw new IllegalStateException("Entity " + entity.getClass() + " has not defined synched data value " + i);
            }
            return new SynchedEntityData(entity, itemsById);
        }
    }

    /** The stand-in for SynchedEntityData.DataItem. */
    public static class DataItem<T> {
        final EntityDataAccessor<T> accessor;
        T value;
        private final T initialValue;
        private boolean dirty;

        public DataItem(EntityDataAccessor<T> accessor, T value) {
            this.accessor = accessor;
            this.initialValue = value;
            this.value = value;
        }

        public EntityDataAccessor<T> getAccessor() {
            return accessor;
        }

        public void setValue(T value) {
            this.value = value;
        }

        public T getValue() {
            return value;
        }

        public boolean isDirty() {
            return dirty;
        }

        public void setDirty(boolean dirty) {
            this.dirty = dirty;
        }

        public boolean isSetToDefault() {
            return initialValue.equals(value);
        }

        public DataValue<T> value() {
            return DataValue.create(accessor, value);
        }
    }

    /** The stand-in for SynchedEntityData.DataValue: a value as it goes to the clients, which isn't written. */
    public record DataValue<T>(int id, EntityDataSerializer<T> serializer, T value) {
        public static <T> DataValue<T> create(EntityDataAccessor<T> accessor, T value) {
            return new DataValue<>(accessor.id(), accessor.serializer(), accessor.serializer().copy(value));
        }
    }
}
