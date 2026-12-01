package it.unimi.dsi.fastutil.objects;

/**
 * The stand-in for fastutil's Object2BooleanOpenHashMap: made (an empty map), as Mekanism's construction makes one
 * (TransmitterNetworkRegistry's initializer); its other members, made from its signatures, refusing.
 */
public class Object2BooleanOpenHashMap extends it.unimi.dsi.fastutil.objects.AbstractObject2BooleanMap implements java.io.Serializable, java.lang.Cloneable, it.unimi.dsi.fastutil.Hash {
    public Object2BooleanOpenHashMap() {
        super();
    }
    public int hashCode() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap.hashCode");
    }
    public java.lang.Object apply(java.lang.Object p0) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap.apply");
    }
    public void clear() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap.clear");
    }
    public boolean containsKey(java.lang.Object p0) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap.containsKey");
    }
    public boolean containsValue(java.lang.Object p0) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap.containsValue");
    }
    public java.util.Set entrySet() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap.entrySet");
    }
    public java.lang.Object get(java.lang.Object p0) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap.get");
    }
    public boolean isEmpty() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap.isEmpty");
    }
    public java.util.Set keySet() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap.keySet");
    }
    public java.lang.Object put(java.lang.Object p0, java.lang.Object p1) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap.put");
    }
    public void putAll(java.util.Map p0) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap.putAll");
    }
    public java.lang.Object remove(java.lang.Object p0) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap.remove");
    }
    public int size() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap.size");
    }
    public boolean test(java.lang.Object p0) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap.test");
    }
    public java.util.Collection values() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap.values");
    }
}
