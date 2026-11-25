package net.neoforged.neoforge.server;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class ServerLifecycleHooks {
    public ServerLifecycleHooks() {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.server.ServerLifecycleHooks.<init>");
    }
    public static net.minecraft.server.MinecraftServer getCurrentServer() {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer");
    }
}
