package net.minecraft.world.level.storage;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * The stand-in for the game's DimensionDataStorage: a level's SavedData, by name, each made the first time it is asked for. What was
 * saved comes from Horizon's world and goes back to it (HorizonBridge.serverStarted and savedData), not to files. Observed
 * (probe/SavedDataProbe.java, essais' explore SavedDatas): one of a name is one object; only those that say they changed are
 * saved, each into an empty compound, and are then unchanged; what can't be read back is as if it had never been saved.
 */
public class DimensionDataStorage {
    private final Map<String, SavedData> cache = new HashMap<>();
    private final HolderLookup.Provider registries;
    /** What the world had saved, by name. */
    private final Map<String, CompoundTag> saved = new HashMap<>();

    public DimensionDataStorage(java.io.File folder, com.mojang.datafixers.DataFixer fixer, HolderLookup.Provider registries) {
        if (folder != null) throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.storage.DimensionDataStorage.<init>");
        this.registries = registries;
    }

    /** Not the game's: what the world had saved (HorizonBridge.serverStarted). */
    public void horizonSaved(String name, CompoundTag tag) {
        saved.put(name, tag);
    }

    public <T extends SavedData> T computeIfAbsent(SavedData.Factory<T> factory, String name) {
        T there = get(factory, name);
        if (there != null) return there;
        T made = factory.constructor().get();
        set(name, made);
        return made;
    }

    @SuppressWarnings("unchecked")
    public <T extends SavedData> T get(SavedData.Factory<T> factory, String name) {
        SavedData there = cache.get(name);
        if (there == null) {
            there = read(factory, name);
            if (there != null) cache.put(name, there);
        }
        return (T) there;
    }

    private <T extends SavedData> T read(SavedData.Factory<T> factory, String name) {
        CompoundTag tag = saved.get(name);
        if (tag == null) return null;
        try {
            return factory.deserializer().apply(tag.copy(), registries);
        } catch (Exception e) {
            com.mojang.logging.LogUtils.getLogger().error("the world's saved data {} couldn't be read", name, e);
            return null;
        }
    }

    public void set(String name, SavedData data) {
        cache.put(name, data);
    }

    /** Not modelled: a file of the level's. */
    public CompoundTag readTagFromDisk(String name, net.minecraft.util.datafix.DataFixTypes type, int version) throws java.io.IOException {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.storage.DimensionDataStorage.readTagFromDisk");
    }

    /** Those that changed saved, as the game does it: kept for whoever takes them (horizonTaken). */
    public void save() {
        for (Map.Entry<String, SavedData> e : cache.entrySet()) {
            SavedData data = e.getValue();
            if (data == null || !data.isDirty()) continue;
            CompoundTag tag;
            try {
                tag = data.save(new CompoundTag(), registries);
            } catch (UnsupportedOperationException x) {
                // What the translation lacks: that one stays as it was saved, the others are.
                if (refused.add(e.getKey())) com.mojang.logging.LogUtils.getLogger().error("the world's data {} isn't saved: {}", e.getKey(), x.getMessage());
                continue;
            }
            data.setDirty(false);
            saved.put(e.getKey(), tag);
            taken.put(e.getKey(), tag);
        }
    }

    private final java.util.Set<String> refused = new java.util.HashSet<>();
    private final Map<String, CompoundTag> taken = new TreeMap<>();

    /** Not the game's: what was saved since this was last asked, by name (HorizonBridge.savedData). */
    public Map<String, CompoundTag> horizonTaken() {
        Map<String, CompoundTag> out = new TreeMap<>(taken);
        taken.clear();
        return out;
    }
}
