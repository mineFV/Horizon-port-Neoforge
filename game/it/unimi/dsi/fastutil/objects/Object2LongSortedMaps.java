package it.unimi.dsi.fastutil.objects;

/**
 * Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run, but its
 * empty map and its unmodifiable view, made (Mekanism's DriveContents's empty value, made when its items are): using them
 * refuses (HorizonFastutil).
 */
public final class Object2LongSortedMaps {
    public Object2LongSortedMaps() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2LongSortedMaps.<init>");
    }
    public static it.unimi.dsi.fastutil.objects.Object2LongSortedMap emptyMap() {
        return it.unimi.dsi.fastutil.HorizonFastutil.EMPTY_OBJECT2LONG;
    }
    public static it.unimi.dsi.fastutil.objects.Object2LongSortedMap unmodifiable(it.unimi.dsi.fastutil.objects.Object2LongSortedMap p0) {
        return new it.unimi.dsi.fastutil.HorizonFastutil.Object2LongView(p0, "Object2LongSortedMaps.unmodifiable");
    }
}
