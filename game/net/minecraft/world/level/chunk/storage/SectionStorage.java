package net.minecraft.world.level.chunk.storage;

/** The stand-in for the game's SectionStorage: what is kept of a level's sections in files of its own. Horizon keeps those. */
public class SectionStorage<R> implements AutoCloseable {
    /** Not the game's constructor, which opens its files. */
    protected SectionStorage() {}

    public boolean hasWork() {
        return false;
    }

    @Override
    public void close() throws java.io.IOException {}
}
