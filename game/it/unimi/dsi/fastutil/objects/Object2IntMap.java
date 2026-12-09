package it.unimi.dsi.fastutil.objects;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public interface Object2IntMap extends it.unimi.dsi.fastutil.objects.Object2IntFunction, java.util.Map {
    // Both fastutil's Function and Map give these: the map's own, as fastutil's Object2IntMap redeclares them.
    default java.lang.Object put(java.lang.Object p0, java.lang.Object p1) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2IntMap.put");
    }
    default java.lang.Object remove(java.lang.Object p0) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2IntMap.remove");
    }
    default java.lang.Object getOrDefault(java.lang.Object p0, java.lang.Object p1) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2IntMap.getOrDefault");
    }
    default void clear() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2IntMap.clear");
    }
    boolean containsKey(java.lang.Object p0);
    default int getOrDefault(java.lang.Object p0, int p1) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2IntMap.getOrDefault");
    }
    default int mergeInt(java.lang.Object p0, int p1, it.unimi.dsi.fastutil.ints.IntBinaryOperator p2) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2IntMap.mergeInt");
    }
    default int mergeInt(java.lang.Object p0, int p1, java.util.function.IntBinaryOperator p2) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2IntMap.mergeInt");
    }
    int size();
}
