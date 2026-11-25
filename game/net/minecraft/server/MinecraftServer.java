package net.minecraft.server;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class MinecraftServer extends net.minecraft.util.thread.ReentrantBlockableEventLoop implements net.minecraft.server.ServerInfo, net.minecraft.world.level.chunk.storage.ChunkIOErrorReporter, net.minecraft.commands.CommandSource, java.lang.AutoCloseable {
    protected MinecraftServer() {
        super(net.minecraft.HorizonRefused.<java.lang.String>value("net.minecraft.server.MinecraftServer.<init>"));
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.MinecraftServer.<init>");
    }
    public net.minecraft.server.ServerAdvancementManager getAdvancements() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.MinecraftServer.getAdvancements");
    }
    public java.lang.Iterable getAllLevels() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.MinecraftServer.getAllLevels");
    }
    public net.minecraft.world.level.GameRules getGameRules() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.MinecraftServer.getGameRules");
    }
    public net.minecraft.server.level.ServerLevel getLevel(net.minecraft.resources.ResourceKey p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.MinecraftServer.getLevel");
    }
    public net.minecraft.server.players.PlayerList getPlayerList() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.MinecraftServer.getPlayerList");
    }
    public net.minecraft.server.players.GameProfileCache getProfileCache() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.MinecraftServer.getProfileCache");
    }
    public net.minecraft.world.item.crafting.RecipeManager getRecipeManager() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.MinecraftServer.getRecipeManager");
    }
    public boolean isHardcore() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.MinecraftServer.isHardcore");
    }
    public boolean isLevelEnabled(net.minecraft.world.level.Level p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.MinecraftServer.isLevelEnabled");
    }
    public net.minecraft.server.level.ServerLevel overworld() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.MinecraftServer.overworld");
    }
    public net.minecraft.core.RegistryAccess.Frozen registryAccess() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.MinecraftServer.registryAccess");
    }
    public net.minecraft.server.ServerTickRateManager tickRateManager() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.MinecraftServer.tickRateManager");
    }
}
