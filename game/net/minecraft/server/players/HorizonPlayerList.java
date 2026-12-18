package net.minecraft.server.players;

/** Not the game's: the player list of the bridge's server (net.minecraft.server.HorizonServer), as PlayerList stands for it. */
public final class HorizonPlayerList extends PlayerList {
    private final net.minecraft.server.MinecraftServer server;

    public HorizonPlayerList(net.minecraft.server.MinecraftServer server) {
        this.server = server;
    }

    /** The server it is the player list of. */
    public net.minecraft.server.MinecraftServer horizonServer() {
        return server;
    }
}
