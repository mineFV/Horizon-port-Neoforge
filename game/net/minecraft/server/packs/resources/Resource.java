package net.minecraft.server.packs.resources;

import java.io.IOException;
import java.io.InputStream;

/** The stand-in for the game's Resource: a file of a pack's. Which pack, and its .mcmeta, aren't modelled. */
public class Resource {
    private final byte[] bytes;

    /** Not the game's: a file as Horizon has it. */
    public Resource(byte[] bytes) {
        this.bytes = bytes;
    }

    public InputStream open() throws IOException {
        return new java.io.ByteArrayInputStream(bytes);
    }
}
