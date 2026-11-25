package it.unimi.dsi.fastutil.objects;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class AbstractObjectSortedSet extends it.unimi.dsi.fastutil.objects.AbstractObjectSet implements it.unimi.dsi.fastutil.objects.ObjectSortedSet {
    protected AbstractObjectSortedSet() {
        super();
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.AbstractObjectSortedSet.<init>");
    }
}
