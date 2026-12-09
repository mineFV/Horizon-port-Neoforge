package it.unimi.dsi.fastutil.objects;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public interface Object2LongMap extends it.unimi.dsi.fastutil.objects.Object2LongFunction, java.util.Map {
    // Both fastutil's Function and Map give these: the map's own, as fastutil's Object2LongMap redeclares them.
    default java.lang.Object put(java.lang.Object p0, java.lang.Object p1) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2LongMap.put");
    }
    default java.lang.Object remove(java.lang.Object p0) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2LongMap.remove");
    }
    default java.lang.Object getOrDefault(java.lang.Object p0, java.lang.Object p1) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2LongMap.getOrDefault");
    }
    default void clear() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2LongMap.clear");
    }
    default long computeIfAbsent(java.lang.Object p0, java.util.function.ToLongFunction p1) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2LongMap.computeIfAbsent");
    }
    boolean containsKey(java.lang.Object p0);
    default long getOrDefault(java.lang.Object p0, long p1) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2LongMap.getOrDefault");
    }
    it.unimi.dsi.fastutil.objects.ObjectSet object2LongEntrySet();
    int size();
    it.unimi.dsi.fastutil.longs.LongCollection values();
}
