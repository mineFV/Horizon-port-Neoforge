package it.unimi.dsi.fastutil.objects;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public interface Object2BooleanMap extends it.unimi.dsi.fastutil.objects.Object2BooleanFunction, java.util.Map {
    // Both fastutil's Function and Map give these: the map's own, as fastutil's Object2BooleanMap redeclares them.
    default java.lang.Object put(java.lang.Object p0, java.lang.Object p1) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2BooleanMap.put");
    }
    default java.lang.Object remove(java.lang.Object p0) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2BooleanMap.remove");
    }
    default java.lang.Object getOrDefault(java.lang.Object p0, java.lang.Object p1) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2BooleanMap.getOrDefault");
    }
    default void clear() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2BooleanMap.clear");
    }
    default boolean computeIfAbsent(java.lang.Object p0, java.util.function.Predicate p1) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2BooleanMap.computeIfAbsent");
    }
    boolean containsKey(java.lang.Object p0);
    default boolean getOrDefault(java.lang.Object p0, boolean p1) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2BooleanMap.getOrDefault");
    }
    int size();
}
