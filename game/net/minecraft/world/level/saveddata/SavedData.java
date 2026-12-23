package net.minecraft.world.level.saveddata;

import java.util.function.BiFunction;
import java.util.function.Supplier;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.datafix.DataFixTypes;

/**
 * The stand-in for the game's SavedData: what a level keeps for a mod beside its chunks, saved once it says it changed. Observed
 * (probe/SavedDataProbe.java): not changed when made; setDirty says it is, setDirty(false) that it isn't. Its level's
 * DimensionDataStorage asks it for its compound.
 */
public abstract class SavedData {
    private boolean dirty;

    public SavedData() {}

    /** What it keeps, written into the compound it is given. */
    public abstract CompoundTag save(CompoundTag tag, HolderLookup.Provider registries);

    public void setDirty() {
        setDirty(true);
    }

    public void setDirty(boolean dirty) {
        this.dirty = dirty;
    }

    public boolean isDirty() {
        return dirty;
    }

    /** Not modelled: into a file of its own; Horizon keeps it with the world (HorizonBridge.savedData). */
    public void save(java.io.File file, HolderLookup.Provider registries) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.saveddata.SavedData.save");
    }

    /** How one is made: new, or from what was saved. NeoForge's, without the game's fixer for older saves. */
    public static record Factory<T extends SavedData>(Supplier<T> constructor, BiFunction<CompoundTag, HolderLookup.Provider, T> deserializer, DataFixTypes type) {
        public Factory(Supplier<T> constructor, BiFunction<CompoundTag, HolderLookup.Provider, T> deserializer) {
            this(constructor, deserializer, null);
        }
    }
}
