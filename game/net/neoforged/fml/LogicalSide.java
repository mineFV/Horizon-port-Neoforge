package net.neoforged.fml;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public enum LogicalSide {
    CLIENT, SERVER;

    public boolean isClient() {
        throw net.minecraft.HorizonRefused.of("net.neoforged.fml.LogicalSide.isClient");
    }
    public boolean isServer() {
        throw net.minecraft.HorizonRefused.of("net.neoforged.fml.LogicalSide.isServer");
    }
}
