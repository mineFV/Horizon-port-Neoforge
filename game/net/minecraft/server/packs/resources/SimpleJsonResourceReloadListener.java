package net.minecraft.server.packs.resources;

/**
 * The stand-in for the game's SimpleJsonResourceReloadListener: its supertypes. The bridge's recipe manager is one; the
 * game's own constructor takes how to read the files (a Gson, a folder) and isn't here.
 */
public abstract class SimpleJsonResourceReloadListener extends net.minecraft.server.packs.resources.SimplePreparableReloadListener {
    /** Not the game's (above). */
    protected SimpleJsonResourceReloadListener() {
        super();
    }
}
