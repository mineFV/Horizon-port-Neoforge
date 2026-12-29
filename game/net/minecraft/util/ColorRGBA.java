package net.minecraft.util;

/** The stand-in for the game's ColorRGBA, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py). */
public record ColorRGBA(int rgba) {
    @Override
    public String toString() {
        return String.format("#%08X", rgba);
    }
}
