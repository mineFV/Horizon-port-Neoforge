package net.minecraft.server;

/**
 * The stand-in for the game's MinecraftServer: Horizon's server as the bridge stands for it (HorizonServer, the one there
 * is), with its tick rate manager (whose runsNormally is Horizon's, set at each tick), its player list (players not
 * modelled: PlayerList) and its recipe manager. What a mod names of the rest refuses when run.
 */
public abstract class MinecraftServer extends net.minecraft.util.thread.ReentrantBlockableEventLoop implements net.minecraft.server.ServerInfo, net.minecraft.world.level.chunk.storage.ChunkIOErrorReporter, net.minecraft.commands.CommandSource, java.lang.AutoCloseable {
    private final ServerTickRateManager tickRateManager;
    private final net.minecraft.server.players.PlayerList playerList;

    /** HorizonServer's: the game's own constructor takes what makes a server, which isn't modelled. */
    protected MinecraftServer() {
        super(null);
        tickRateManager = new ServerTickRateManager(this);
        playerList = new net.minecraft.server.players.HorizonPlayerList(this);
    }
    public net.minecraft.server.ServerAdvancementManager getAdvancements() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.MinecraftServer.getAdvancements");
    }
    public java.lang.Iterable<net.minecraft.server.level.ServerLevel> getAllLevels() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.MinecraftServer.getAllLevels");
    }
    public net.minecraft.world.level.GameRules getGameRules() {
        return net.minecraft.world.level.GameRules.horizonWorld();
    }
    public net.minecraft.server.level.ServerLevel getLevel(net.minecraft.resources.ResourceKey p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.MinecraftServer.getLevel");
    }
    public net.minecraft.server.players.PlayerList getPlayerList() {
        return playerList;
    }
    private final net.minecraft.server.players.GameProfileCache profileCache = net.minecraft.server.players.GameProfileCache.horizon();

    public net.minecraft.server.players.GameProfileCache getProfileCache() {
        return profileCache;
    }

    /** Its recipe manager, another each time its data was read (HorizonServer.recipes). */
    public net.minecraft.world.item.crafting.RecipeManager getRecipeManager() {
        return HorizonServer.recipes();
    }
    public boolean isHardcore() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.MinecraftServer.isHardcore");
    }
    public boolean isLevelEnabled(net.minecraft.world.level.Level p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.MinecraftServer.isLevelEnabled");
    }
    /**
     * The one level the Java has (HorizonBridge.level), which stands for the one Horizon ticks the mod's block entities in: what a mod
     * keeps for the whole server is kept there (getDataStorage), whichever that is.
     */
    public final net.minecraft.server.level.ServerLevel overworld() {
        return net.minecraft.world.level.block.entity.HorizonBridge.serverLevel();
    }
    /** Observed: one object, its levels' too (HorizonAccess). */
    public net.minecraft.core.RegistryAccess.Frozen registryAccess() {
        return net.minecraft.core.HorizonAccess.INSTANCE;
    }
    public net.minecraft.server.ServerTickRateManager tickRateManager() {
        return tickRateManager;
    }
}
