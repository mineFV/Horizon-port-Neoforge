package net.minecraft.world.phys;

/** The stand-in for the game's HitResult: its type alone (what a player aims at isn't modelled). */
public abstract class HitResult {
    protected HitResult() {}

    /** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
    public static enum Type {
        MISS, BLOCK, ENTITY;

    }
}
