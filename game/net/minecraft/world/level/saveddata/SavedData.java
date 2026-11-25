package net.minecraft.world.level.saveddata;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class SavedData {
    public SavedData() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.saveddata.SavedData.<init>");
    }
    public boolean isDirty() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.saveddata.SavedData.isDirty");
    }
    public void save(java.io.File p0, net.minecraft.core.HolderLookup.Provider p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.saveddata.SavedData.save");
    }
    public void setDirty() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.saveddata.SavedData.setDirty");
    }

    /** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
    public static record Factory(java.util.function.Supplier constructor, java.util.function.BiFunction deserializer, net.minecraft.util.datafix.DataFixTypes type) {
        public Factory {
            if (true) throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.saveddata.SavedData$Factory.<init>");
        }
        public Factory(java.util.function.Supplier p0, java.util.function.BiFunction p1) {
            this(net.minecraft.HorizonRefused.<java.util.function.Supplier>value("net.minecraft.world.level.saveddata.SavedData$Factory.<init>"), (java.util.function.BiFunction) null, (net.minecraft.util.datafix.DataFixTypes) null);
        }
    }
}
