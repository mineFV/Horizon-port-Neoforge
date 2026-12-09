package it.unimi.dsi.fastutil.objects;

/**
 * Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run, but its
 * empty map and its unmodifiable view, made (Mekanism's OverflowAware's empty value, made when its items are): using them
 * refuses (HorizonFastutil).
 */
public final class Object2IntSortedMaps {
    public Object2IntSortedMaps() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2IntSortedMaps.<init>");
    }
    public static it.unimi.dsi.fastutil.objects.Object2IntSortedMap emptyMap() {
        return it.unimi.dsi.fastutil.HorizonFastutil.EMPTY_OBJECT2INT;
    }
    public static it.unimi.dsi.fastutil.objects.Object2IntSortedMap unmodifiable(it.unimi.dsi.fastutil.objects.Object2IntSortedMap p0) {
        return new it.unimi.dsi.fastutil.HorizonFastutil.Object2IntView(p0, "Object2IntSortedMaps.unmodifiable");
    }
}
