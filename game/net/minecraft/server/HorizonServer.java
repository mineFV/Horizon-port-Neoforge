package net.minecraft.server;

import net.minecraft.world.item.crafting.RecipeManager;

/**
 * Not the game's: Horizon's server as a mod sees it (MinecraftServer), the one there is, made by the bridge at its
 * first server tick (HorizonBridge.serverTick), or when a level is first asked for its server (ServerLevel.getServer: a
 * block entity loaded before that tick): from then on NeoForge's ServerLifecycleHooks.getCurrentServer gives it,
 * as NeoForge's gives the server once it is about to start, after every mod is loaded (null before). Running a task on
 * its thread and closing it aren't modelled.
 */
public final class HorizonServer extends MinecraftServer {
    private static HorizonServer current;

    private HorizonServer() {}

    /** The server, made at the first call. */
    public static synchronized HorizonServer start() {
        if (current == null) current = new HorizonServer();
        return current;
    }

    /** The server stopped: there is none, until the next starts (observed: essais' explore Lifecycles). */
    public static synchronized void stopped() {
        current = null;
    }

    /** The server once started (start), else null. */
    public static synchronized HorizonServer current() {
        return current;
    }

    /** The recipe manager its data was last read into; one without recipes before any. */
    private static RecipeManager recipes = RecipeManager.horizonMade();

    static synchronized RecipeManager recipes() {
        return recipes;
    }

    /** The bridge's: the data was read into this one, which the server has from now on (HorizonBridge.dataLoaded). */
    public static synchronized void recipes(RecipeManager now) {
        recipes = now;
    }

    @Override
    public void execute(Runnable task) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.util.thread.BlockableEventLoop.execute");
    }

    @Override
    public void close() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.MinecraftServer.close");
    }

    /** What it is told goes to its log. */
    @Override
    public void sendSystemMessage(net.minecraft.network.chat.Component component) {
        com.mojang.logging.LogUtils.getLogger().info(component.getString());
    }
}
