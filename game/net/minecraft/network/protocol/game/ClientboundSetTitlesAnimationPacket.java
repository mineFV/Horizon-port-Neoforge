package net.minecraft.network.protocol.game;

import net.minecraft.network.protocol.Packet;

/** The stand-in for the game's ClientboundSetTitlesAnimationPacket: how long their titles come, stay and go. */
public class ClientboundSetTitlesAnimationPacket implements Packet<ClientGamePacketListener> {
    private final int fadeIn, stay, fadeOut;

    public ClientboundSetTitlesAnimationPacket(int fadeIn, int stay, int fadeOut) {
        this.fadeIn = fadeIn;
        this.stay = stay;
        this.fadeOut = fadeOut;
    }

    public int getFadeIn() {
        return fadeIn;
    }

    public int getStay() {
        return stay;
    }

    public int getFadeOut() {
        return fadeOut;
    }
}
