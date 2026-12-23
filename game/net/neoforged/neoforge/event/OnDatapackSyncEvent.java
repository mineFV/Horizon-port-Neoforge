package net.neoforged.neoforge.event;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;

/** The stand-in for NeoForge's OnDatapackSyncEvent: what the data say goes to a player who comes, or to all once it was read again. */
public class OnDatapackSyncEvent extends net.neoforged.bus.api.Event {
    private final PlayerList playerList;
    private final ServerPlayer player;

    public OnDatapackSyncEvent(PlayerList playerList, ServerPlayer player) {
        this.playerList = playerList;
        this.player = player;
    }

    public PlayerList getPlayerList() {
        return playerList;
    }

    /** Null: all. */
    public ServerPlayer getPlayer() {
        return player;
    }
}
