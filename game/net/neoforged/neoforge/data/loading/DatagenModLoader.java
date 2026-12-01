package net.neoforged.neoforge.data.loading;

/** The stand-in for NeoForge's DatagenModLoader: a server doesn't generate data (observed); the rest refusing. */
public class DatagenModLoader extends net.neoforged.neoforge.internal.CommonModLoader {
    public DatagenModLoader() {
        super();
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.data.loading.DatagenModLoader.<init>");
    }
    public static boolean isRunningDataGen() {
        return false;
    }
}
