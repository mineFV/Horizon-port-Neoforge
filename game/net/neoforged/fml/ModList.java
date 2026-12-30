package net.neoforged.fml;

import java.util.Optional;
import java.util.Set;

/**
 * The stand-in for NeoForge's ModList: the mods loaded beside this one. In its translation, those of its jar (one, or several put in one: the tool's `join`), the game and
 * NeoForge: another mod ported to Horizon runs in a translation of its own, which this one doesn't see.
 */
public class ModList {
    private static final ModList LIST = new ModList();
    private final java.util.List<HorizonModContainer> mods = new java.util.ArrayList<>();

    private ModList() {}

    public static ModList get() {
        return LIST;
    }

    void horizonAdd(HorizonModContainer container) {
        mods.add(container);
    }

    /** The first mod's own container, the bridge's. Not the game's API. */
    public ModContainer horizonOwn() {
        return mods.isEmpty() ? null : mods.get(0);
    }

    /** Each of the package's mods, in the order they are loaded, the bridge's. Not the game's API. */
    public java.util.List<HorizonModContainer> horizonMods() {
        return mods;
    }

    private HorizonModContainer named(String modId) {
        for (HorizonModContainer mod : mods) if (mod.getModId().equals(modId)) return mod;
        return null;
    }

    /** What FML's scan of the mods' jars found: the package's mods' alone, no other being here (observed: the game's and NeoForge's have none of a mod's annotations). */
    public java.util.List<net.neoforged.neoforgespi.language.ModFileScanData> getAllScanData() {
        return java.util.List.of(net.neoforged.neoforgespi.language.HorizonScan.own());
    }

    public boolean isLoaded(String modId) {
        return Set.of("minecraft", "neoforge").contains(modId) || named(modId) != null;
    }

    public Optional<? extends ModContainer> getModContainerById(String modId) {
        return Optional.ofNullable(named(modId));
    }
}
