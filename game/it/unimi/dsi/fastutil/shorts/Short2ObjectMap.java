package it.unimi.dsi.fastutil.shorts;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public interface Short2ObjectMap extends it.unimi.dsi.fastutil.shorts.Short2ObjectFunction, java.util.Map {
    // Both fastutil's Function and Map give these: the map's own, as fastutil's Short2ObjectMap redeclares them.
    default java.lang.Object put(java.lang.Object p0, java.lang.Object p1) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.shorts.Short2ObjectMap.put");
    }
    default java.lang.Object remove(java.lang.Object p0) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.shorts.Short2ObjectMap.remove");
    }
    default java.lang.Object getOrDefault(java.lang.Object p0, java.lang.Object p1) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.shorts.Short2ObjectMap.getOrDefault");
    }
    default void clear() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.shorts.Short2ObjectMap.clear");
    }
    boolean containsKey(java.lang.Object p0);
    int size();
}
