package net.minecraft.network.protocol.game;

import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;

/** The stand-in for the game's ClientboundSetSubtitleTextPacket: the line under the next title, shown by Horizon (PlayerRef). */
public record ClientboundSetSubtitleTextPacket(Component text) implements Packet<ClientGamePacketListener> {}
