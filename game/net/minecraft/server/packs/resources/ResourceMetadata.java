package net.minecraft.server.packs.resources;

/** The stand-in for the game's ResourceMetadata: what is said beside a file: here nothing but that there is none (SpriteContents reads its own). */
public interface ResourceMetadata {
    ResourceMetadata EMPTY = new HorizonNoMetadata();
}
