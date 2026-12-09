package it.unimi.dsi.fastutil.shorts;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, but its synchronized view, made (using it refuses). */
public final class Short2ObjectMaps {
    public Short2ObjectMaps() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.shorts.Short2ObjectMaps.<init>");
    }
    public static it.unimi.dsi.fastutil.shorts.Short2ObjectMap synchronize(it.unimi.dsi.fastutil.shorts.Short2ObjectMap p0) {
        return new it.unimi.dsi.fastutil.HorizonFastutil.Short2ObjectView(p0, "Short2ObjectMaps.synchronize");
    }
}
