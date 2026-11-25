package net.minecraft.server.players;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class PlayerList {
    protected PlayerList() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.players.PlayerList.<init>");
    }
    public net.minecraft.server.level.ServerPlayer getPlayer(java.util.UUID p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.players.PlayerList.getPlayer");
    }
    public java.util.List getPlayers() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.players.PlayerList.getPlayers");
    }
    public net.minecraft.server.MinecraftServer getServer() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.players.PlayerList.getServer");
    }
    public int getViewDistance() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.players.PlayerList.getViewDistance");
    }
    public boolean isOp(com.mojang.authlib.GameProfile p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.players.PlayerList.isOp");
    }
}
