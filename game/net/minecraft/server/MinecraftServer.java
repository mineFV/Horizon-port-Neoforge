package net.minecraft.server;

/**
 * The stand-in for the game's MinecraftServer: Horizon's server as the bridge stands for it (HorizonServer, the one there
 * is), with its tick rate manager (whose runsNormally is Horizon's, set at each tick), its player list (players not
 * modelled: PlayerList) and its recipe manager. What a mod names of the rest refuses when run.
 */
public abstract class MinecraftServer extends net.minecraft.util.thread.ReentrantBlockableEventLoop implements net.minecraft.server.ServerInfo, net.minecraft.world.level.chunk.storage.ChunkIOErrorReporter, net.minecraft.commands.CommandSource, java.lang.AutoCloseable {
    private final ServerTickRateManager tickRateManager;
    private final net.minecraft.server.players.PlayerList playerList;
    private final ServerAdvancementManager advancements = new ServerAdvancementManager();

    /** HorizonServer's: the game's own constructor takes what makes a server, which isn't modelled. */
    protected MinecraftServer() {
        super(null);
        tickRateManager = new ServerTickRateManager(this);
        playerList = new net.minecraft.server.players.HorizonPlayerList(this);
    }
    public net.minecraft.server.ServerAdvancementManager getAdvancements() {
        return advancements;
    }
    public java.lang.Iterable<net.minecraft.server.level.ServerLevel> getAllLevels() {
        return net.minecraft.world.level.block.entity.HorizonBridge.levels();
    }
    public net.minecraft.world.level.GameRules getGameRules() {
        return net.minecraft.world.level.GameRules.horizonWorld();
    }
    /** That one; null for one Horizon's world hasn't. */
    public net.minecraft.server.level.ServerLevel getLevel(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension) {
        return net.minecraft.world.level.block.entity.HorizonBridge.level(dimension.location().toString());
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
    private Boolean horizonHardcore;

    /** As the world was made ("hardcore": its level.dat's), which nothing changes since. */
    public boolean isHardcore() {
        if (horizonHardcore == null) {
            String answer = net.minecraft.world.level.HorizonAsk.ask("hardcore");
            if (answer == null) throw new IllegalStateException("no world says whether it is hardcore (horizon-port-neoforge)");
            horizonHardcore = answer.equals("true");
        }
        return horizonHardcore;
    }
    public boolean isLevelEnabled(net.minecraft.world.level.Level p0) {
        return true;
    }
    /** What a mod keeps for the whole server is kept there (getDataStorage). */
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

    private final ReloadableServerRegistries.Holder loot = new ReloadableServerRegistries.Holder(this);

    public ReloadableServerRegistries.Holder reloadableRegistries() {
        return loot;
    }

    public net.minecraft.world.scores.Scoreboard getScoreboard() {
        return overworld().getScoreboard();
    }

    /** Whether players may hurt each other here: the settings of a server's own (server.properties), which a world opened from one's client leaves as they are: yes. */
    public boolean isPvpAllowed() {
        return true;
    }
}
