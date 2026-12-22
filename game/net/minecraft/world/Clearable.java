package net.minecraft.world;

/** The stand-in for the game's Clearable: what can be emptied. */
public interface Clearable {
    void clearContent();

    static void tryClear(Object object) {
        if (object instanceof Clearable clearable) clearable.clearContent();
    }
}
