package net.minecraft.world.entity;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class SpawnPlacements {
    public SpawnPlacements() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.SpawnPlacements.<init>");
    }

    /** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
    public static interface SpawnPredicate {
    }
}
