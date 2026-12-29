package net.minecraft.network.protocol.game;

import net.minecraft.network.protocol.Packet;

/** The stand-in for the game's ClientboundClearTitlesPacket: their titles taken off. */
public class ClientboundClearTitlesPacket implements Packet<ClientGamePacketListener> {
    private final boolean resetTimes;

    public ClientboundClearTitlesPacket(boolean resetTimes) {
        this.resetTimes = resetTimes;
    }

    public boolean shouldResetTimes() {
        return resetTimes;
    }
}
