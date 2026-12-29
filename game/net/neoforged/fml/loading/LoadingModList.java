package net.neoforged.fml.loading;

import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.moddiscovery.ModFileInfo;

/** The stand-in for FML's LoadingModList: whether a mod's file is there, asked before the mods are made: this mod's, the game's and NeoForge's alone (ModList). */
public class LoadingModList {
    private static final LoadingModList LIST = new LoadingModList();

    private LoadingModList() {}

    public static LoadingModList get() {
        return LIST;
    }

    /** Null for a mod that isn't here. */
    public ModFileInfo getModFileById(String modId) {
        return ModList.get().isLoaded(modId) ? ModFileInfo.horizonOf(modId) : null;
    }

    public boolean hasErrors() {
        return false;
    }
}
