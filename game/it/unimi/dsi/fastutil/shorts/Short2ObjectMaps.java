package it.unimi.dsi.fastutil.shorts;

/** The stand-in for fastutil's Short2ObjectMaps: a map that one thread at a time uses. */
public final class Short2ObjectMaps {
    private Short2ObjectMaps() {}

    public static <V> Short2ObjectMap<V> synchronize(Short2ObjectMap<V> m) {
        return new it.unimi.dsi.fastutil.HorizonFastutil.Short2ObjectView<>(m);
    }
}
