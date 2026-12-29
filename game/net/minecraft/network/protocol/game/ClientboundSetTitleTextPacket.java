package net.minecraft.network.protocol.game;

import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;

/** The stand-in for the game's ClientboundSetTitleTextPacket: the title in the middle of their screen, shown by Horizon (PlayerRef). */
public record ClientboundSetTitleTextPacket(Component text) implements Packet<ClientGamePacketListener> {}
