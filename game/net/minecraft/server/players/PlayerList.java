package net.minecraft.server.players;

/**
 * The stand-in for the game's PlayerList: the server's (HorizonPlayerList, the bridge's). Its players are none, players
 * not being modelled (as a level's chunk map's, PlayerMap: what a mod sends them is dropped all the same, the
 * maintainer's decision of 2026-11-19); its view distance is Horizon's. What a mod names of the rest refuses when run.
 */
public abstract class PlayerList {
    /** HorizonPlayerList's: the game's own constructor takes what makes a server, which isn't modelled. */
    protected PlayerList() {}
    public net.minecraft.server.level.ServerPlayer getPlayer(java.util.UUID p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.players.PlayerList.getPlayer");
    }
    /** None: players aren't modelled. */
    public java.util.List getPlayers() {
        return java.util.List.of();
    }
    public net.minecraft.server.MinecraftServer getServer() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.players.PlayerList.getServer");
    }
    /** The server's view distance in chunks, Horizon's (HorizonWorld.viewDistance). */
    public int getViewDistance() {
        return net.minecraft.world.level.HorizonWorld.viewDistance();
    }
    public boolean isOp(com.mojang.authlib.GameProfile p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.players.PlayerList.isOp");
    }
}
