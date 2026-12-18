package it.unimi.dsi.fastutil.objects;

/** The stand-in for fastutil's ObjectBooleanPair: a pair whose right is a boolean, read unboxed (`of` isn't here). */
public interface ObjectBooleanPair<K> extends it.unimi.dsi.fastutil.Pair<K, Boolean> {
    boolean rightBoolean();

    @Override
    default Boolean right() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.ObjectBooleanPair.right");
    }
}
