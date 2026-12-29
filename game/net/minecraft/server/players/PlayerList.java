package net.minecraft.server.players;

/**
 * The stand-in for the game's PlayerList: the server's (HorizonPlayerList, the bridge's): its players, its view distance and who is an operator
 * are Horizon's. What a mod names of the rest refuses when run.
 */
public abstract class PlayerList {
    /** HorizonPlayerList's: the game's own constructor takes what makes a server, which isn't modelled. */
    protected PlayerList() {}
    public net.minecraft.server.level.ServerPlayer getPlayer(java.util.UUID p0) {
        for (net.minecraft.server.level.ServerPlayer player : getPlayers()) if (player.getUUID().equals(p0)) return player;
        return null;
    }
    /** Those on the server, whatever level they are in. */
    public java.util.List<net.minecraft.server.level.ServerPlayer> getPlayers() {
        return net.minecraft.world.entity.HorizonEntities.online();
    }
    public net.minecraft.server.MinecraftServer getServer() {
        return ((HorizonPlayerList) this).horizonServer();
    }
    /** The server's view distance in chunks, Horizon's (HorizonWorld.viewDistance). */
    public int getViewDistance() {
        return net.minecraft.world.level.HorizonWorld.viewDistance();
    }
    public boolean isOp(com.mojang.authlib.GameProfile p0) {
        String level = net.minecraft.world.level.HorizonAsk.ask("permission p" + p0.getId());
        return level != null && Integer.parseInt(level) > 0;
    }

    /** By their name, whatever its case. */
    public net.minecraft.server.level.ServerPlayer getPlayerByName(String username) {
        for (net.minecraft.server.level.ServerPlayer player : getPlayers()) if (player.getGameProfile().getName().equalsIgnoreCase(username)) return player;
        return null;
    }

    public String[] getPlayerNamesArray() {
        java.util.List<net.minecraft.server.level.ServerPlayer> all = getPlayers();
        String[] names = new String[all.size()];
        for (int i = 0; i < names.length; i++) names[i] = all.get(i).getGameProfile().getName();
        return names;
    }

    public int getPlayerCount() {
        return getPlayers().size();
    }

    /** Told to each. */
    public void broadcastSystemMessage(net.minecraft.network.chat.Component message, boolean bypassHiddenChat) {
        for (net.minecraft.server.level.ServerPlayer player : getPlayers()) player.sendSystemMessage(message, bypassHiddenChat);
    }
}
