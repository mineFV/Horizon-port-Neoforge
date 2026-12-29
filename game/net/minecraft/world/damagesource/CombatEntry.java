package net.minecraft.world.damagesource;

/** The stand-in for the game's CombatEntry: a harm one took, how far they had fallen, and from what. */
public record CombatEntry(DamageSource source, float damage, FallLocation fallLocation, float fallDistance) {}
