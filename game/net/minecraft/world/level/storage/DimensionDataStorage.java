package net.minecraft.world.level.storage;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class DimensionDataStorage {
    protected DimensionDataStorage() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.storage.DimensionDataStorage.<init>");
    }
    public net.minecraft.world.level.saveddata.SavedData computeIfAbsent(net.minecraft.world.level.saveddata.SavedData.Factory p0, java.lang.String p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.storage.DimensionDataStorage.computeIfAbsent");
    }
}
