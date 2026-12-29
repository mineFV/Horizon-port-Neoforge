package net.minecraft.server.network;

/** The stand-in for the game's ServerGamePacketListenerImpl: a player's connection, which puts them elsewhere; how long they have been in the air is Horizon's to watch: what the mod sets of it changes nothing there. */
public class ServerGamePacketListenerImpl extends ServerCommonPacketListenerImpl implements net.minecraft.network.protocol.game.ServerGamePacketListener, net.minecraft.server.network.ServerPlayerConnection, net.minecraft.network.TickablePacketListener {
    public net.minecraft.server.level.ServerPlayer player;
    public int aboveGroundTickCount;

    /** Not the game's constructor, which takes what a connection is made of. */
    public ServerGamePacketListenerImpl(net.minecraft.server.level.ServerPlayer player) {
        this.player = player;
    }

    @Override
    public net.minecraft.server.level.ServerPlayer getPlayer() {
        return player;
    }

    /** What Horizon has a way of its own to do; any other it tells its clients by itself. */
    @Override
    public void send(net.minecraft.network.protocol.Packet packet) {
        net.minecraft.network.protocol.HorizonPackets.sent(packet, player);
    }

    public void teleport(double x, double y, double z, float yaw, float pitch) {
        player.moveTo(x, y, z, yaw, pitch);
    }
}
