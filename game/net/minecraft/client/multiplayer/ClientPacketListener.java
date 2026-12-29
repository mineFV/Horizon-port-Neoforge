package net.minecraft.client.multiplayer;

/** The stand-in for the game's ClientPacketListener: the connection of a client's own player (ClientCommonPacketListenerImpl). */
public class ClientPacketListener extends ClientCommonPacketListenerImpl implements net.minecraft.network.protocol.game.ClientGamePacketListener,
        net.minecraft.network.TickablePacketListener {
    /** Not the game's constructor: a client's own player's. */
    public ClientPacketListener() {
        super(true);
    }

    /** The registries its server told it of: the same as the server's own. */
    public net.minecraft.core.RegistryAccess.Frozen registryAccess() {
        return net.minecraft.core.HorizonAccess.INSTANCE;
    }

    public net.minecraft.client.multiplayer.ClientLevel getLevel() {
        return net.minecraft.client.multiplayer.ClientLevel.HORIZON;
    }

    public net.minecraft.world.scores.Scoreboard scoreboard() {
        return net.minecraft.client.multiplayer.ClientLevel.HORIZON.getScoreboard();
    }
}
