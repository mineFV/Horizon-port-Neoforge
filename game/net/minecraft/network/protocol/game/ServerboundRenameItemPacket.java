package net.minecraft.network.protocol.game;

/** The stand-in for the game's ServerboundRenameItemPacket: the name a player gave the item on an anvil, or in a mod's own such menu. */
public class ServerboundRenameItemPacket implements net.minecraft.network.protocol.Packet<ServerGamePacketListener> {
    private final String name;

    public ServerboundRenameItemPacket(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
