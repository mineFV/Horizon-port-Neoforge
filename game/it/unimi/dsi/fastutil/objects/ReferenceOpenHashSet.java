package it.unimi.dsi.fastutil.objects;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run, but its constructor (an empty set: Mekanism's ModuleHelper makes one). */
public class ReferenceOpenHashSet extends it.unimi.dsi.fastutil.objects.AbstractReferenceSet implements java.io.Serializable, java.lang.Cloneable, it.unimi.dsi.fastutil.Hash {
    public ReferenceOpenHashSet() {
        super();
    }
    public boolean add(java.lang.Object p0) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet.add");
    }
    public boolean addAll(java.util.Collection p0) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet.addAll");
    }
    public void clear() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet.clear");
    }
    public boolean contains(java.lang.Object p0) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet.contains");
    }
    public int hashCode() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet.hashCode");
    }
    public boolean isEmpty() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet.isEmpty");
    }
    public it.unimi.dsi.fastutil.objects.ObjectIterator iterator() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet.iterator");
    }
    public boolean remove(java.lang.Object p0) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet.remove");
    }
    public int size() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet.size");
    }
}
