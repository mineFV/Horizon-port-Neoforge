package net.minecraft.world;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class TickRateManager {
    public TickRateManager() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.TickRateManager.<init>");
    }
    public boolean isEntityFrozen(net.minecraft.world.entity.Entity p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.TickRateManager.isEntityFrozen");
    }
    public boolean runsNormally() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.TickRateManager.runsNormally");
    }
    public float tickrate() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.TickRateManager.tickrate");
    }
}
