package it.unimi.dsi.fastutil.objects;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class AbstractReferenceSortedSet extends it.unimi.dsi.fastutil.objects.AbstractReferenceSet implements it.unimi.dsi.fastutil.objects.ReferenceSortedSet {
    protected AbstractReferenceSortedSet() {
        super();
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.AbstractReferenceSortedSet.<init>");
    }
}
